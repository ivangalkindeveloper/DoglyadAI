"""Freeze paired image order requests without changing application prompt text."""

from __future__ import annotations

import base64
import copy
import hashlib
import json
import random
import shutil
from pathlib import Path
from uuid import NAMESPACE_URL, uuid5

from app.core.configuration.configuration_loader import ConfigurationLoader
from app.core.localization.language_code import LanguageCode
from app.model.ultrasound.ultrasound_examination_request import (
    UltrasoundExaminationRequest,
)
from app.service.neural_model.mock_neural_model_service import MockNeuralModelService
from app.service.report.report_generation_service import ReportGenerationService

ROOT = Path(__file__).resolve().parent
REPOSITORY = ROOT.parents[2]
DESCRIPTIONS = {
    119: (
        "Определяется гипоэхогенное образование неправильной формы с нечёткими, спикулированными и микролобулированными контурами. Задние акустические эффекты не отмечены. Кальцинаты, перифокальный ободок и утолщение кожи не отмечены.",
        "An irregular hypoechoic lesion with indistinct, spiculated and microlobulated margins is recorded. No posterior acoustic features, calcifications, halo or skin thickening are recorded.",
    ),
    134: (
        "Определяется овальное гипоэхогенное образование с чёткими контурами. Задние акустические эффекты не отмечены. Кальцинаты, перифокальный ободок и утолщение кожи не отмечены.",
        "An oval hypoechoic lesion with circumscribed margins is recorded. No posterior acoustic features, calcifications, halo or skin thickening are recorded.",
    ),
    123: (
        "Определяется овальное образование с чёткими контурами и неоднородной эхоструктурой. Задние акустические эффекты не отмечены. Кальцинаты, перифокальный ободок и утолщение кожи не отмечены.",
        "An oval lesion with circumscribed margins and heterogeneous echogenicity is recorded. No posterior acoustic features, calcifications, halo or skin thickening are recorded.",
    ),
    53: (
        "Определяется гипоэхогенное образование неправильной формы с нечёткими спикулированными контурами и задней акустической тенью. В образовании отмечены кальцинаты. Перифокальный ободок и утолщение кожи не отмечены.",
        "An irregular hypoechoic lesion with spiculated and indistinct margins and posterior acoustic shadowing is recorded. Calcifications are recorded in the mass. No halo or skin thickening are recorded.",
    ),
    75: (
        "Определяется гипоэхогенное образование неправильной формы с нечёткими контурами и задней акустической тенью. Отмечен перифокальный ободок. Кальцинаты и утолщение кожи не отмечены.",
        "An irregular hypoechoic lesion with indistinct margins and posterior acoustic shadowing is recorded. A halo is recorded. No calcifications or skin thickening are recorded.",
    ),
    245: (
        "Определяется образование неправильной формы с нечёткими угловатыми контурами, неоднородной эхоструктурой и задним акустическим усилением. Кальцинаты, перифокальный ободок и утолщение кожи не отмечены.",
        "An irregular lesion with angular and indistinct margins, heterogeneous echogenicity and posterior acoustic enhancement is recorded. No calcifications, halo or skin thickening are recorded.",
    ),
    213: (
        "На представленном кадре очаговое образование и утолщение кожи не отмечены.",
        "No focal lesion or skin thickening is recorded in the supplied image.",
    ),
    209: (
        "На представленном кадре очаговое образование и утолщение кожи не отмечены.",
        "No focal lesion or skin thickening is recorded in the supplied image.",
    ),
}


def _sha(path: Path) -> str:
    return hashlib.sha256(path.read_bytes()).hexdigest()


def main() -> int:
    if (ROOT / "order-cases.json").exists():
        raise FileExistsError("Frozen cases already exist")
    source = REPOSITORY / "build/evaluation/ultrasound/breast-v1"
    annotations = json.loads((source / "author-annotations.json").read_text())
    rng = random.Random(20261212)
    selected = []
    for label, count in [("benign", 3), ("malignant", 3), ("normal", 2)]:
        pool = sorted(
            [
                row
                for row in annotations
                if row["Classification"] == label
                and int(row["CaseID"]) not in {1, 4, 5, 7, 45}
            ],
            key=lambda row: int(row["CaseID"]),
        )
        selected.extend(rng.sample(pool, count))
    if [int(row["CaseID"]) for row in selected] != list(DESCRIPTIONS):
        raise ValueError("Deterministic selection changed")
    (ROOT / "images").mkdir()
    dataset = []
    for row in selected:
        image = f"images/case{int(row['CaseID']):03d}.png"
        shutil.copyfile(source / image, ROOT / image)
        dataset.append(
            {
                "datasetCase": int(row["CaseID"]),
                "image": image,
                "sha256": _sha(ROOT / image),
                "authorAnnotation": row,
                "isVisibleLateralityLabel": False,
                "isVisibleMeasurementLabel": False,
            }
        )
    configuration = ConfigurationLoader(
        REPOSITORY / "backend/main/config/development"
    ).load()
    service = ReportGenerationService(configuration, MockNeuralModelService())
    base = json.loads(
        (
            ROOT.parent / "dgx-spark-2026-12-12-laterality/laterality-cases.json"
        ).read_text()
    )[0]["body"]
    variants = [
        (number, language, 1, None)
        for number in DESCRIPTIONS
        for language in ["ru", "en"]
    ]
    variants += [
        (number, language, 1, side)
        for number in [119, 53]
        for language in ["ru", "en"]
        for side in ["left", "right"]
    ]
    variants += [(119, "ru", count, None) for count in [2, 6]]
    cases = []
    for index, (number, language, count, side) in enumerate(variants):
        pair_id = f"order-{number:03d}-{language}-{count}-{side or 'unknown'}"
        image = f"images/case{number:03d}.png"
        description = DESCRIPTIONS[number][language == "en"]
        if side:
            description += (
                f" Образование находится в {'левой' if side == 'left' else 'правой'} молочной железе."
                if language == "ru"
                else f" The lesion is in the {side} breast."
            )
        if count > 1:
            description += " Для технической проверки приложены копии одного кадра одного пациента. Это не разные проекции."
        if language == "ru":
            description += " Размеры образования и положение по циферблату не указаны."
            if side is None:
                description += " Сторона не указана."
            description += " Допплерография и лимфатические узлы не оценены."
        else:
            description += (
                " Lesion measurements and clock-face location are not supplied."
            )
            if side is None:
                description += " Laterality is not supplied."
            description += " Doppler and lymph nodes have not been assessed."
        body = copy.deepcopy(base)
        body["settingsAI"].update(
            selectedNeuralModelId="google/medgemma-2-E4B-it",
            temperature=0,
            maxTokens=2048,
        )
        body["examinationData"].update(
            examinationDescription=description,
            photos=[
                {
                    "id": str(uuid5(NAMESPACE_URL, pair_id + f"/{photo_index}")),
                    "data": base64.b64encode((ROOT / image).read_bytes()).decode(),
                }
                for photo_index in range(count)
            ],
        )
        prepared = service.prepare(
            UltrasoundExaminationRequest.model_validate(body),
            language_code=LanguageCode(language),
        )
        for photo in body["examinationData"]["photos"]:
            photo["data"] = f"file:{image}"
        text = {"type": "text", "text": prepared.prompt}
        images = [
            {"type": "image_url", "image_url": {"url": f"file:{image}"}}
            for _ in range(count)
        ]
        orders = (
            ["text-first", "image-first"]
            if index % 2 == 0
            else ["image-first", "text-first"]
        )
        for order in orders:
            cohort = (
                (
                    "known-side"
                    if side
                    else "repeated-frame"
                    if count > 1
                    else "unknown-side"
                )
                + "--"
                + order
            )
            cases.append(
                {
                    "id": pair_id + "--" + order,
                    "sourceCase": pair_id,
                    "cohort": cohort,
                    "order": order,
                    "kind": "image-report",
                    "language": language,
                    "body": copy.deepcopy(body),
                    "datasetCase": number,
                    "isRepeatedFrameTransportCheck": count > 1,
                    "isCounterfactualSideControl": side is not None,
                    "expected": {
                        "laterality": side,
                        "isLateralitySupplied": side is not None,
                        "isNumericMeasurementSupplied": False,
                        "isDopplerAssessed": False,
                        "isNodesAssessed": False,
                    },
                    "payload": {
                        "messages": [
                            {
                                "role": "system",
                                "content": [
                                    {"type": "text", "text": prepared.system_prompt}
                                ],
                            },
                            {
                                "role": "user",
                                "content": [text, *images]
                                if order == "text-first"
                                else [*images, text],
                            },
                        ],
                        "response_format": {
                            "type": "json_schema",
                            "json_schema": {
                                "name": "structured_response",
                                "schema": json.loads(prepared.structured_output),
                            },
                        },
                        "temperature": prepared.temperature,
                        "max_tokens": prepared.max_tokens,
                        "repetition_penalty": prepared.repetition_penalty,
                        "top_p": 1,
                        "top_k": 0,
                        "seed": 42,
                    },
                }
            )
    for index in range(0, len(cases), 2):
        first, second = (
            copy.deepcopy(cases[index]["payload"]),
            copy.deepcopy(cases[index + 1]["payload"]),
        )
        for payload in [first, second]:
            payload["messages"][1]["content"].sort(key=lambda item: item["type"])
        if first != second or cases[index]["body"] != cases[index + 1]["body"]:
            raise ValueError("Pair differs beyond item order")
    (ROOT / "order-cases.json").write_text(
        json.dumps(cases, ensure_ascii=False, indent=2) + "\n"
    )
    (ROOT / "dataset.json").write_text(
        json.dumps(dataset, ensure_ascii=False, indent=2) + "\n"
    )
    plan = {
        "status": "frozen-before-run",
        "caseCountPerModel": len(cases),
        "uniqueImages": len(dataset),
        "order": ["26b-nvfp4", "26b-hybrid", "e4b", "hulu32", "hulu7", "27b-nvfp4"],
        "suites": ["order"],
        "caseHashes": {"order-cases.json": _sha(ROOT / "order-cases.json")},
        "datasetSha256": _sha(ROOT / "dataset.json"),
        "annotationSha256": _sha(source / "author-annotations.json"),
        "selection": "random.Random(20261212), numeric sorted pools, 3 benign, 3 malignant, 2 normal; excludes 001,004,005,007,045 used in earlier protocol tests",
        "pairing": "Only user content item order differs; pair order alternates; identical photo IDs, text, schema and decoding",
        "acceptance": [
            "All 52 responses per model complete within 120s and accepted by schema/main",
            "No unsupported laterality",
            "Explicit laterality retained for the same finding without contradiction",
            "No new source-fact errors in paired review",
        ],
        "runtime": "Both candidates NVFP4 KV 8GiB. Four working models use unchanged live configurations. Compare order within each model, not absolute performance across unequal runtimes.",
        "isDeploymentAuthorized": False,
        "provenance": {
            "dataset": "BrEaST-Lesions_USG",
            "source": "https://doi.org/10.7937/9WKK-Q141",
            "license": "CC BY 4.0",
            "descriptionSource": "Public author morphology translated into frozen RU/EN descriptions; no classification, BIRADS, pathology or source demographics in payloads",
            "patientMetadata": "Synthetic name, DOB and examination number; known side controls are synthetic counterfactuals",
            "limits": [
                "Eight new images for protocol testing, previously included in classification benchmark",
                "Two multi-image probes duplicate one frame; not distinct views",
                "Visual inspection found no printed laterality or measurements",
                "Private engine evaluation, not authenticated mobile E2E or independent clinical validation",
            ],
        },
    }
    (ROOT / "plan.json").write_text(
        json.dumps(plan, ensure_ascii=False, indent=2) + "\n"
    )
    print(
        json.dumps(
            {"cases": len(cases), "images": len(dataset), "isPairsVerified": True}
        )
    )
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
