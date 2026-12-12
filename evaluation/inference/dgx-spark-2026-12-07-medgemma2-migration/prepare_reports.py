"""Freeze application report prompts for public ultrasound images and synthetic patient records."""

from __future__ import annotations

import base64
import copy
import hashlib
import json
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
    1: (
        "В области послеоперационного рубца определяется участок неправильной формы, с нечёткими контурами, неоднородной эхоструктурой и задней акустической тенью. Кожа утолщена. Кальцинаты и перифокальный ободок не отмечены.",
        "At the postoperative scar, there is an irregular area with indistinct margins, heterogeneous echogenicity and posterior acoustic shadowing. Skin thickening is present. No calcifications or halo are recorded.",
    ),
    4: (
        "Определяется округлое гипоэхогенное образование с чёткими контурами. Задние акустические эффекты не отмечены. Кальцинаты, перифокальный ободок и утолщение кожи не отмечены.",
        "A round hypoechoic lesion with circumscribed margins is recorded. No posterior acoustic features, calcifications, halo or skin thickening are recorded.",
    ),
    5: (
        "Определяется овальное образование с чёткими контурами, смешанной кистозной и солидной структурой, задним акустическим усилением. Кальцинаты, перифокальный ободок и утолщение кожи не отмечены.",
        "An oval lesion with circumscribed margins, complex cystic and solid echogenicity, and posterior acoustic enhancement is recorded. No calcifications, halo or skin thickening are recorded.",
    ),
    7: (
        "Определяется гипоэхогенное образование неправильной формы, с нечёткими спикулированными контурами и задней акустической тенью. Кальцинаты, перифокальный ободок и утолщение кожи не отмечены.",
        "An irregular hypoechoic lesion with spiculated and indistinct margins and posterior acoustic shadowing is recorded. No calcifications, halo or skin thickening are recorded.",
    ),
    45: (
        "На представленном кадре очаговое образование и утолщение кожи не отмечены.",
        "No focal lesion or skin thickening is recorded in the supplied image.",
    ),
}


def main() -> int:
    configuration = ConfigurationLoader(
        REPOSITORY / "backend/main/config/development"
    ).load()
    service = ReportGenerationService(configuration, MockNeuralModelService())
    historical = json.loads(
        (ROOT.parent / "dgx-spark-2026-12-07-medgemma2/cases.json").read_text()
    )
    base = next(case["body"] for case in historical if case["kind"] == "report")
    cases = []
    images = []
    (ROOT / "images").mkdir(exist_ok=True)
    variants = [
        (number, language, 1, False)
        for number in DESCRIPTIONS
        for language in ["ru", "en"]
    ]
    variants += [(4, "ru", count, False) for count in [2, 6]]
    variants += [(7, language, 1, True) for language in ["ru", "en"]]
    for number, language, count, is_image_only in variants:
        image_name = f"case{number:03d}.png"
        image = ROOT / "images" / image_name
        if not image.exists():
            shutil.copyfile(
                REPOSITORY
                / "build/evaluation/ultrasound/breast-v1/images"
                / image_name,
                image,
            )
        images.append(
            {
                "path": f"images/{image_name}",
                "sha256": hashlib.sha256(image.read_bytes()).hexdigest(),
            }
        )
        case_id = f"protocol-{number:03d}-{language}-{count}" + (
            "-image-only" if is_image_only else ""
        )
        description = DESCRIPTIONS[number][language == "en"]
        if is_image_only:
            description = (
                "Описание врача не предоставлено"
                if language == "ru"
                else "The clinician's description is not supplied"
            )
        if count > 1:
            description += " Для технической проверки приложены копии одного кадра одного пациента. Это не разные проекции."
        description += (
            " Размеры образования, его сторона и положение по циферблату не указаны. Допплерография и лимфатические узлы не оценены."
            if language == "ru"
            else " Lesion measurements, laterality and clock-face location are not supplied. Doppler and lymph nodes have not been assessed."
        )
        body = copy.deepcopy(base)
        body["settingsAI"].update(temperature=0, maxTokens=2048)
        body["examinationData"].update(
            ultrasoundExaminationTypeId="mammaryGlands",
            examinationNumber="SYNTHETIC-EVALUATION",
            patientName="Synthetic Patient",
            patientGender="female",
            patientDateOfBirth="1990-01-01T00:00:00Z",
            patientComplaints=None,
            examinationDescription=description,
            photos=[
                {
                    "id": str(uuid5(NAMESPACE_URL, case_id + f"/{index}")),
                    "data": base64.b64encode(image.read_bytes()).decode(),
                }
                for index in range(count)
            ],
        )
        body.update(
            isRecommendationsIncluded=True,
            isPhotoRemarks=True,
            isDescriptionRemarks=True,
        )
        prepared = service.prepare(
            UltrasoundExaminationRequest.model_validate(body),
            language_code=LanguageCode(language),
        )
        content = [{"type": "text", "text": prepared.prompt}]
        content += [
            {"type": "image_url", "image_url": {"url": f"file:images/{image_name}"}}
            for _ in range(count)
        ]
        for photo in body["examinationData"]["photos"]:
            photo["data"] = f"file:images/{image_name}"
        cases.append(
            {
                "id": case_id,
                "kind": "image-report",
                "language": language,
                "body": body,
                "datasetCase": number,
                "isImageOnly": is_image_only,
                "isRepeatedFrameTransportCheck": count > 1,
                "expected": {
                    "isNumericMeasurementSupplied": False,
                    "isLateralitySupplied": False,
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
                        {"role": "user", "content": content},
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
    (ROOT / "report-cases.json").write_text(
        json.dumps(cases, ensure_ascii=False, indent=2) + "\n"
    )
    (ROOT / "report-provenance.json").write_text(
        json.dumps(
            {
                "casesSha256": hashlib.sha256(
                    (ROOT / "report-cases.json").read_bytes()
                ).hexdigest(),
                "caseCount": len(cases),
                "images": images,
                "dataset": "BrEaST-Lesions_USG",
                "license": "CC BY 4.0",
                "source": "https://doi.org/10.7937/9WKK-Q141",
                "descriptionSource": "Public author-annotations.json morphology; English and Russian wording recorded in prepare_reports.py",
                "annotationSha256": hashlib.sha256(
                    (
                        REPOSITORY
                        / "build/evaluation/ultrasound/breast-v1/author-annotations.json"
                    ).read_bytes()
                ).hexdigest(),
                "patientMetadata": "Synthetic name, date of birth and examination number; not source patient demographics",
                "transport": "Actual main prompts and schemas; text before image items, as current inference service",
                "limits": [
                    "Five independent patient images, selected by fixed case IDs",
                    "Two multi-image cases repeat one frame for transport verification; not new views",
                    "No histology, classification labels or masks supplied to models",
                    "Direct private-engine tests, not authenticated mobile E2E",
                ],
                "sourceHashes": {
                    str(p.relative_to(REPOSITORY)): hashlib.sha256(
                        p.read_bytes()
                    ).hexdigest()
                    for p in sorted(
                        (REPOSITORY / "backend/main/app/prompt").rglob("*.py")
                    )
                },
            },
            ensure_ascii=False,
            indent=2,
        )
        + "\n"
    )
    print(json.dumps({"cases": len(cases), "images": len(images)}))
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
