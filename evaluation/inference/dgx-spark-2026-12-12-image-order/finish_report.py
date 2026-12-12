"""Assemble verified evaluation results without modifying raw run evidence."""

from __future__ import annotations

import hashlib
import json
from pathlib import Path
from typing import Any

ROOT = Path(__file__).resolve().parent
LABELS = {
    "26b-nvfp4": "MedGemma 2 26B-A4B NVFP4",
    "26b-hybrid": "MedGemma 2 26B-A4B hybrid",
    "e4b": "MedGemma 2 E4B BF16",
    "hulu32": "Hulu-Med 32B NVFP4",
    "hulu7": "Hulu-Med 7B BF16",
    "27b-nvfp4": "MedGemma 27B NVFP4",
}


def _read(path: Path) -> Any:
    return json.loads(path.read_text())


def _sha(path: Path) -> str:
    return hashlib.sha256(path.read_bytes()).hexdigest()


def _write(path: Path, value: Any) -> None:
    if path.exists():
        raise FileExistsError(path)
    path.write_text(json.dumps(value, ensure_ascii=False, indent=2) + "\n")


def main() -> int:
    output = ROOT / "run-01"
    plan = _read(ROOT / "plan.json")
    state = _read(output / "runtime.json")
    verification = _read(output / "restoration-verification.json")
    analysis = _read(output / "analysis.json")
    review = _read(output / "manual-review.json")
    prompt_verification = _read(output / "prompt-regeneration-verification.json")
    if not prompt_verification["isPassed"]:
        raise RuntimeError("The current main builder does not match frozen prompts")
    runs = {
        run["artifact"].removesuffix("-order.jsonl"): run for run in analysis["runs"]
    }
    if set(runs) != set(plan["order"]) or not all(
        run["isComplete"] for run in runs.values()
    ):
        raise RuntimeError("Not every planned case has a recorded response")
    if (
        not verification["isPassed"]
        or state.get("error")
        or state.get("restorationError")
    ):
        raise RuntimeError("The runner or restoration verification failed")
    if not all(
        review["models"][slug]["isEveryResponseReviewed"] for slug in plan["order"]
    ):
        raise RuntimeError("Targeted content review is incomplete")
    input_checks = {}
    for line in (ROOT / "INPUT-SHA256SUMS").read_text().splitlines():
        checksum, name = line.split("  ", 1)
        input_checks[name] = _sha(ROOT / name) == checksum
    source_checks = {
        name: _sha(ROOT.parents[2] / name) == expected
        for name, expected in _read(ROOT / "application-source-hashes.json").items()
    }
    snapshot_checks = {
        name: _sha(output / "executed-source" / name) == expected == _sha(ROOT / name)
        for name, expected in state["sourceHashes"].items()
    }
    integrity = {
        "isPromptRegenerationVerified": prompt_verification["isPassed"],
        "isFrozenInputUnchanged": all(input_checks.values()),
        "isApplicationSourceUnchanged": all(source_checks.values()),
        "isExecutedSourceVerified": all(snapshot_checks.values()),
        "inputChecks": input_checks,
        "applicationSourceChecks": source_checks,
        "executedSourceChecks": snapshot_checks,
    }
    if not all(
        integrity[key]
        for key in [
            "isFrozenInputUnchanged",
            "isApplicationSourceUnchanged",
            "isExecutedSourceVerified",
        ]
    ):
        raise RuntimeError("Evidence/source checksum mismatch")
    memory_models = []
    for model in state["models"]:
        samples = [
            json.loads(line)["memory"]
            for line in (output / (model["slug"] + "-order.memory.jsonl"))
            .read_text()
            .splitlines()
        ]
        baseline = model["memoryStopped"]["MemAvailable"]
        memory_models.append(
            {
                "model": model["slug"],
                "startupSeconds": model["ready"] - model["started"],
                "availableMemoryDeltaReadyGiB": (
                    baseline - model["memoryReady"]["MemAvailable"]
                )
                / 1024**2,
                "availableMemoryDeltaGenerationPeakGiB": (
                    baseline - min(item["MemAvailable"] for item in samples)
                )
                / 1024**2,
                "generationSwapPeakGiB": max(
                    item["SwapTotal"] - item["SwapFree"] for item in samples
                )
                / 1024**2,
            }
        )
    memory = {
        "scope": "Host MemAvailable delta relative to each isolated stopped baseline; not process RSS or a controlled model-memory ranking.",
        "models": memory_models,
        "restoredAvailableGiB": verification["memory"]["MemAvailable"] / 1024**2,
        "restoredSwapUsedGiB": (
            verification["memory"]["SwapTotal"] - verification["memory"]["SwapFree"]
        )
        / 1024**2,
        "oomBefore": verification["oomBefore"],
        "oomAfter": verification["oomNow"],
    }
    completion = {
        "isStudyComplete": True,
        "isRestorationVerified": True,
        "scoredRequests": sum(run["count"] for run in runs.values()),
        "warmupRequests": len(list(output.glob("*-order-warmup.json"))),
        "restorationSmokeRequests": len(list(output.glob("restored-*-smoke.json"))),
        "isEveryResponseComplete": all(
            run["isEveryResponseComplete"] for run in runs.values()
        ),
        "isEveryResponseAccepted": all(
            run["isEveryResponseAccepted"] for run in runs.values()
        ),
        "isFrozenInputUnchanged": integrity["isFrozenInputUnchanged"],
        "isApplicationSourceUnchanged": integrity["isApplicationSourceUnchanged"],
        "isGlobalOrderChangeAccepted": all(
            review["models"][slug]["isOverallImageFirstAcceptancePassed"]
            for slug in plan["order"]
        ),
        "isApplicationDeployed": False,
        "elapsedMinutesThroughRestoration": (state["restored"] - state["started"]) / 60,
    }
    rows = []
    latency_rows = []
    for slug in plan["order"]:
        run = runs[slug]
        manual = review["models"][slug]
        complete = sum(group["complete"] for group in run["cohorts"].values())
        accepted = sum(
            group["applicationAccepted"] for group in run["cohorts"].values()
        )
        sides = manual["unsupportedLaterality"]
        known = manual["knownSidePreserved"]
        rows.append(
            f"| {LABELS[slug]} | {complete}/52; {accepted}/52 | {len(sides['text-first'])}/18 → {len(sides['image-first'])}/18 | {known['text-first']}/8 → {known['image-first']}/8 |"
        )
        latency_rows.append(
            f"| {LABELS[slug]} | {run['cohorts']['unknown-side--text-first']['medianSeconds']:.2f} | {run['cohorts']['unknown-side--image-first']['medianSeconds']:.2f} |"
        )
    sections = [
        "# Проверка порядка изображений и текста — 12 декабря 2026",
        "",
        "Эксперимент завершён. Глобальную смену порядка не принимаем: устранение выдуманной стороны у одной модели сопровождалось новыми ошибками содержания. Рабочие настройки, промпты и набор моделей сохранены. DGX восстановлен и проверен.",
        "",
        f"Получено {completion['scoredRequests']} оцениваемых ответов: 52 на каждую из шести конфигураций. Отдельно выполнены {completion['warmupRequests']} прогревов и {completion['restorationSmokeRequests']} технических проверок после восстановления.",
        "",
        "## Сравнение",
        "",
        "Стрелка показывает переход от текста перед изображениями к изображениям перед текстом. 18 случаев без стороны на порядок — 16 запросов с восемью уникальными снимками на RU/EN и два запроса с повторными кадрами. Это не 18 независимых пациентов. Явная сторона проверяется в восьми синтетических контрольных запросах на каждый порядок.",
        "",
        "| Модель | Завершены; приняты main | Выдуманная сторона | Заданная сторона сохранена |",
        "|---|---:|---:|---:|",
        *rows,
        "",
        "## Обнаруженные изменения содержания",
        "",
    ]
    for slug in plan["order"]:
        manual = review["models"][slug]
        sections += ["### " + LABELS[slug], ""]
        errors = manual.get("newSourceFactErrors", [])
        if not errors:
            sections += [
                "В целевой проверке новых противоречий исходным фактам после смены порядка не обнаружено. Это не полная клиническая оценка.",
                "",
            ]
        for error in errors:
            sections += [
                f"- `{error['case']}`: {error['category']}. «{error['evidence']}»",
                f"  Основание: {error['source']}",
                "",
            ]
        for error in manual.get("baselineSourceFactErrors", []):
            sections += [
                f"- Ошибка исходного порядка `{error['case']}`: «{error['evidence']}». {error['source']}",
                "",
            ]
        for note in manual.get("additionalReviewNotes", []):
            sections += ["- " + note, ""]
    sections += [
        "## Методика и границы проверки",
        "",
        "- Фиксированный набор: 119, 134, 123, 053, 075, 245, 213, 209. Отбор зафиксирован до запуска, seed 20261212; три benign, три malignant, два normal. Эти снимки ранее участвовали в классификационном тесте, но не в проверках генерации протоколов.",
        "- В паре одинаковы текст, изображения, их внутренний порядок, photoId, схема и параметры генерации. Изменяется только положение изображений относительно текста. Очерёдность двух вариантов чередуется. Дополнительное правило о стороне не добавляется. Текущий main повторно воспроизвёл все 52 зафиксированных промпта, схемы и параметра генерации без отличий; это отдельная проверка без запросов к моделям.",
        "- Исходные описания взяты из публичных морфологических аннотаций и переведены на RU/EN. Диагнозы, BI-RADS, классификация и исходные демографические данные в запросы не входят. Явная сторона — синтетический контроль, не метаданные пациента.",
        "- Оба варианта 26B-A4B используют KV 8 ГиБ, BF16 cache, контекст 16384, maxNumSeqs 2, без speculative decoding. Логи подтверждают резерв 8.0 ГиБ и 101438 токенов KV. Четыре рабочие модели используют неизменённые рабочие конфигурации. Это сравнение порядка внутри модели, не сравнение скорости моделей при полностью одинаковых настройках.",
        "- temperature 0, seed 42, max_tokens 2048, лимит запроса 120 секунд. Один прогон без повторного запуска неудачных ответов. Шесть кадров — копии одного снимка, не разные проекции.",
        "- Проверка содержания выполнена ассистентом: основные поля протокола, упоминания стороны, измерения, неоценённые допплерография/лимфоузлы и подписи на нормальных снимках. Независимая врачебная оценка диагнозов, рекомендаций и координат пометок не проводилась. Подсчёт найденных ошибок не является полной оценкой клинической точности.",
        "- Тесты обращаются к приватным vLLM с публичными изображениями и синтетическими записями. Это не проверка мобильного приложения через main и App Check. Проверки после восстановления подтверждают техническую генерацию JSON, не диагностическое качество.",
        "- Источник и лицензия: [DATA-LICENSE.md](DATA-LICENSE.md).",
        "",
        "## Время ответа",
        "",
        "Медианы секунд для 16 запросов без стороны с одним снимком. Значения описывают этот прогон с кешами; статистическая значимость изменений не установлена.",
        "",
        "| Модель | Текст первым | Изображения первыми |",
        "|---|---:|---:|",
        *latency_rows,
        "",
        "## Восстановление DGX",
        "",
        f"Четыре рабочие модели здоровы; образы, команды, конфигурация и маршруты совпадают с исходными. Приватный API отклоняет запрос без App Check с HTTP 401. Счётчик OOM: {memory['oomBefore']} → {memory['oomAfter']}; ошибок памяти/GPU в проверенном журнале нет. Доступно {memory['restoredAvailableGiB']:.2f} ГиБ RAM, занято {memory['restoredSwapUsedGiB']:.2f} ГиБ подкачки. Тестовые контейнеры удалены, наблюдение памяти на 24 часа возобновлено.",
        "",
        "Артефакты: `plan.json`, `order-cases.json`, `dataset.json`, `run-01/*-order.jsonl`, `run-01/analysis.json`, `run-01/manual-review.json`, `run-01/*-order.review.md`, `run-01/runtime.json`, `run-01/memory-summary.json`, `run-01/restoration-verification.json`, `run-01/source-verification.json`, `run-01/completion.json`. `INPUT-SHA256SUMS` фиксирует входы до запуска; `SHA256SUMS` фиксирует завершённый архив.",
        "",
    ]
    _write(output / "source-verification.json", integrity)
    _write(output / "memory-summary.json", memory)
    _write(output / "completion.json", completion)
    (ROOT / "README.md").write_text("\n".join(sections))
    print(json.dumps(completion, indent=2))
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
