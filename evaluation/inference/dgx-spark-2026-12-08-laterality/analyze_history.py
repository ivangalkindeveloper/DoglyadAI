"""Revalidate archived reports and summarize reviewed laterality errors without inference."""

from __future__ import annotations

import hashlib
import json
import re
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
REPOSITORY = ROOT.parents[2]
MIGRATION = ROOT.parent / "dgx-spark-2026-12-07-medgemma2-migration"
KV8 = ROOT.parent / "dgx-spark-2026-12-07-nvfp4-kv8"
RUNS = [
    (MIGRATION / "quality-01", "26b-bf16", 4),
    (MIGRATION / "quality-01", "26b-nvfp4", 4),
    (MIGRATION / "quality-03", "26b-hybrid", 4),
    (KV8 / "run-02", "26b-nvfp4", 8),
    (KV8 / "run-02", "27b-nvfp4", 8),
]


def _sha(path: Path) -> str:
    return hashlib.sha256(path.read_bytes()).hexdigest()


def main() -> int:
    if _sha(MIGRATION / "report-cases.json") != _sha(KV8 / "report-cases.json"):
        raise ValueError("Historical payloads differ")
    cases = {
        item["id"]: item for item in json.loads((KV8 / "report-cases.json").read_text())
    }
    configuration = ConfigurationLoader(
        REPOSITORY / "backend/main/config/development"
    ).load()
    service = ReportGenerationService(configuration, MockNeuralModelService())
    summaries = []
    for directory, slug, cache in RUNS:
        path = directory / f"{slug}-report.jsonl"
        review_path = directory / f"review-image-reports-{slug}.json"
        review = json.loads(review_path.read_text())
        if review.get("artifactSha256", _sha(path)) != _sha(path):
            raise ValueError("Historical review checksum mismatch")
        errors = {
            item["case"]
            for item in review.get("results", [])
            if item["isUnsupportedLateralityPresent"]
        }
        if len(errors) != review["unsupportedLateralityCount"]:
            raise ValueError("Historical error inventory incomplete")
        details: list[dict[str, Any]] = []
        rows = [json.loads(line) for line in path.read_text().splitlines()]
        if {row["case"] for row in rows} != set(cases) or len(rows) != len(cases):
            raise ValueError("Historical case coverage mismatch")
        for row in rows:
            case = cases[row["case"]]
            item: dict[str, Any] = {
                "case": row["case"],
                "language": case["language"],
                "datasetCase": case["datasetCase"],
                "isUnsupportedLateralityPresent": row["case"] in errors,
                "isApplicationAccepted": False,
                "isComplete": row.get("httpStatus") == 200
                and row.get("finishReason") == "stop"
                and not row.get("error"),
                "temperature": case["payload"]["temperature"],
                "promptTokens": row["usage"]["prompt_tokens"],
            }
            try:
                service.complete(
                    row["content"],
                    UltrasoundExaminationRequest.model_validate(case["body"]),
                    model_id=row["model"],
                    language_code=LanguageCode(case["language"]),
                )
                item["isApplicationAccepted"] = True
            except Exception as error:
                item["applicationError"] = type(error).__name__
            if item["isUnsupportedLateralityPresent"]:
                report = json.loads(row["content"])
                item["sourceDescription"] = case["body"]["examinationData"][
                    "examinationDescription"
                ]
                item["unsupportedSentences"] = [
                    {"field": field, "text": sentence}
                    for field in ["description", "conclusion"]
                    for sentence in re.split(r"(?<=[.!?])\s+", report[field])
                    if re.search(
                        r"\b(прав\w*|лев\w*|right|left)\b", sentence, re.IGNORECASE
                    )
                ]
                item["isRightAtDescriptionStart"] = report["description"].startswith(
                    "В правой молочной железе"
                )
            details.append(item)
        summaries.append(
            {
                "artifact": str(path.relative_to(REPOSITORY)),
                "artifactSha256": _sha(path),
                "reviewSha256": _sha(review_path),
                "model": slug,
                "kvCacheGiB": cache,
                "count": len(rows),
                "unsupportedLateralityCount": len(errors),
                "acceptedUnsupportedCount": sum(
                    x["isApplicationAccepted"] and x["isUnsupportedLateralityPresent"]
                    for x in details
                ),
                "languageCounts": {
                    language: {
                        "count": sum(x["language"] == language for x in details),
                        "unsupported": sum(
                            x["language"] == language
                            and x["isUnsupportedLateralityPresent"]
                            for x in details
                        ),
                    }
                    for language in ["ru", "en"]
                },
                "details": details,
            }
        )
    result = {
        "isNewInferencePerformed": False,
        "isHistoricalPayloadIdentical": True,
        "caseSha256": _sha(KV8 / "report-cases.json"),
        "uniqueImages": len({case["datasetCase"] for case in cases.values()}),
        "reviewScope": "Archived laterality review labels, current application validation and source/response comparison; no new physician review",
        "validatorSha256": _sha(
            REPOSITORY / "backend/main/app/service/report/report_validator.py"
        ),
        "runs": summaries,
    }
    (ROOT / "historical-audit.json").write_text(
        json.dumps(result, ensure_ascii=False, indent=2) + "\n"
    )
    print(
        json.dumps(
            {
                "responsesRevalidated": sum(x["count"] for x in summaries),
                "runs": [
                    {
                        k: item[k]
                        for k in [
                            "model",
                            "kvCacheGiB",
                            "unsupportedLateralityCount",
                            "acceptedUnsupportedCount",
                        ]
                    }
                    for item in summaries
                ],
            },
            ensure_ascii=False,
        )
    )
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
