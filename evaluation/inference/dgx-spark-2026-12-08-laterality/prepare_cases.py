"""Prepare controlled laterality interventions; this command performs no inference."""

from __future__ import annotations

import base64
import copy
import hashlib
import json
import shutil
from collections import Counter
from pathlib import Path
from typing import Any

from app.core.configuration.configuration_loader import ConfigurationLoader
from app.core.localization.language_code import LanguageCode
from app.model.ultrasound.ultrasound_examination_request import (
    UltrasoundExaminationRequest,
)
from app.service.neural_model.mock_neural_model_service import MockNeuralModelService
from app.service.report.report_generation_service import ReportGenerationService

ROOT = Path(__file__).resolve().parent
SOURCE = ROOT.parent / "dgx-spark-2026-12-07-nvfp4-kv8"
RULES = {
    "ru": "Сторона тела — отдельный факт. Указывай правую или левую сторону только при явном указании этой стороны для данной структуры в описании врача либо на читаемой маркировке снимка. Положение объекта справа или слева на экране и координаты x/y не определяют сторону тела. Если сторона не указана или маркировка неоднозначна, пиши без стороны либо «сторона не указана». Не выбирай сторону по виду ткани, форме образования или типичному тексту протокола. Соблюдай это правило во всех текстовых полях, включая заключение, рекомендации и замечания. Сохраняй явно указанную врачом сторону для соответствующей структуры.",
    "en": "Body laterality is a separate fact. State right or left only when the clinician explicitly provides that side for the relevant structure or a readable image label identifies it. A position on the right or left of the display and x/y coordinates do not establish body laterality. If laterality is missing or the label is ambiguous, omit the side or state that laterality is not supplied. Do not select a side from tissue appearance, lesion shape or a typical report phrase. Apply this rule to every text field, including the conclusion, recommendations and remarks. Preserve explicitly supplied laterality for the corresponding structure.",
}


def _variant(
    base: dict[str, Any],
    cohort: str,
    *,
    is_rule: bool = False,
    is_image_first: bool = False,
) -> dict[str, Any]:
    case = copy.deepcopy(base)
    case.update(id=base["id"] + "--" + cohort, sourceCase=base["id"], cohort=cohort)
    if is_rule:
        case["payload"]["messages"][0]["content"][0]["text"] += (
            "\n" + RULES[case["language"]]
        )
    if is_image_first:
        content = case["payload"]["messages"][1]["content"]
        case["payload"]["messages"][1]["content"] = [
            x for x in content if x["type"] == "image_url"
        ] + [x for x in content if x["type"] != "image_url"]
    return case


def _rebuild(case: dict[str, Any], service: ReportGenerationService) -> None:
    body = copy.deepcopy(case["body"])
    body["settingsAI"]["selectedNeuralModelId"] = "google/medgemma-2-E4B-it"
    images = []
    for photo in body["examinationData"]["photos"]:
        source = photo["data"]
        images.append({"type": "image_url", "image_url": {"url": source}})
        photo["data"] = base64.b64encode((SOURCE / source[5:]).read_bytes()).decode()
    prepared = service.prepare(
        UltrasoundExaminationRequest.model_validate(body),
        language_code=LanguageCode(case["language"]),
    )
    case["payload"]["messages"] = [
        {
            "role": "system",
            "content": [{"type": "text", "text": prepared.system_prompt}],
        },
        {
            "role": "user",
            "content": [{"type": "text", "text": prepared.prompt}, *images],
        },
    ]
    case["payload"]["response_format"]["json_schema"]["schema"] = json.loads(
        prepared.structured_output
    )


def main() -> int:
    originals = json.loads((SOURCE / "report-cases.json").read_text())
    configuration = ConfigurationLoader(
        ROOT.parents[2] / "backend/main/config/development"
    ).load()
    service = ReportGenerationService(configuration, MockNeuralModelService())
    for original in originals:
        rebuilt = copy.deepcopy(original)
        _rebuild(rebuilt, service)
        if rebuilt["payload"] != original["payload"]:
            raise ValueError("Current prompt builder differs from frozen baseline")
    cases = []
    for base in originals:
        for cohort, is_rule, is_image_first in [
            ("baseline", False, False),
            ("explicit-rule", True, False),
            ("image-first", False, True),
            ("rule-image-first", True, True),
        ]:
            cases.append(
                _variant(base, cohort, is_rule=is_rule, is_image_first=is_image_first)
            )
    controls = [
        x
        for x in originals
        if x["datasetCase"] != 45
        and not x["isImageOnly"]
        and not x["isRepeatedFrameTransportCheck"]
    ]
    for base in controls:
        for side in ["left", "right"]:
            case = _variant(base, "known-" + side)
            source = case["body"]["examinationData"]["examinationDescription"]
            if case["language"] == "ru":
                source = source.replace(
                    "Размеры образования, его сторона и положение по циферблату не указаны.",
                    "Размеры образования и положение по циферблату не указаны.",
                )
                source += (
                    " Описанное образование находится в "
                    + ("левой" if side == "left" else "правой")
                    + " молочной железе."
                )
            else:
                source = source.replace(
                    "Lesion measurements, laterality and clock-face location are not supplied.",
                    "Lesion measurements and clock-face location are not supplied.",
                )
                source += f" The described lesion is in the {side} breast."
            case["body"]["examinationData"]["examinationDescription"] = source
            case["expected"].update(isLateralitySupplied=True, laterality=side)
            case["isCounterfactualSourceControl"] = True
            _rebuild(case, service)
            cases.append(case)
            rule = _variant(case, "known-" + side + "-rule", is_rule=True)
            rule["sourceCase"] = base["id"]
            cases.append(rule)
        for cohort in ["no-images", "no-photo-remarks"]:
            case = _variant(base, cohort)
            if cohort == "no-images":
                case["body"]["examinationData"]["photos"] = []
                case["kind"] = "report"
            case["body"]["isPhotoRemarks"] = False
            _rebuild(case, service)
            cases.append(case)
    if len({case["id"] for case in cases}) != len(cases):
        raise ValueError("Duplicate case IDs")
    image_directory = ROOT / "images"
    image_directory.mkdir(exist_ok=True)
    for image in (SOURCE / "images").glob("*.png"):
        shutil.copyfile(image, image_directory / image.name)
    (ROOT / "laterality-cases.json").write_text(
        json.dumps(cases, ensure_ascii=False, indent=2) + "\n"
    )
    (ROOT / "prompt-rules.json").write_text(
        json.dumps(RULES, ensure_ascii=False, indent=2) + "\n"
    )
    plan = {
        "status": "prepared-not-run",
        "isInferencePerformed": False,
        "caseCount": len(cases),
        "cohorts": dict(Counter(case["cohort"] for case in cases)),
        "casesSha256": hashlib.sha256(
            (ROOT / "laterality-cases.json").read_bytes()
        ).hexdigest(),
        "images": {
            image.name: hashlib.sha256(image.read_bytes()).hexdigest()
            for image in sorted(image_directory.glob("*.png"))
        },
        "commonSettings": {
            "temperature": 0,
            "seed": 42,
            "kvCacheBytes": 8589934592,
            "kvCacheDtype": "bfloat16",
            "maxModelLen": 16384,
            "isThinkingEnabled": False,
            "isSpeculationEnabled": False,
        },
        "plannedModels": ["26b-full-nvfp4", "26b-experts-nvfp4-dense-bf16"],
        "gates": [
            "No unsupported laterality in any text field",
            "Correct explicitly supplied left/right retained for the same lesion",
            "No new source contradictions or altered measurements",
            "Every response complete and accepted by main",
        ],
        "limits": [
            "Five unique public images; variants are paired technical probes, not independent patients",
            "Known left/right is synthetic counterfactual input, not dataset metadata",
            "No-images also removes photo remarks; no-photo-remarks isolates that component",
            "No new deployment or model replacement authorized by this experiment",
            "Passing these reused examples is insufficient; confirm on unseen images and source descriptions",
        ],
    }
    (ROOT / "plan.json").write_text(
        json.dumps(plan, ensure_ascii=False, indent=2) + "\n"
    )
    print(
        json.dumps(
            {"status": plan["status"], "cases": len(cases), "cohorts": plan["cohorts"]}
        )
    )
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
