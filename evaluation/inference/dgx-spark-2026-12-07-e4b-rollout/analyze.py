"""Validate the live rollout responses with the current main service and JSON schemas."""

from __future__ import annotations

import json
from collections import Counter
from pathlib import Path
from typing import Any

import jsonschema

from app.core.configuration.configuration_loader import ConfigurationLoader
from app.core.localization.language_code import LanguageCode
from app.model.ultrasound.ultrasound_examination_request import (
    UltrasoundExaminationRequest,
)
from app.service.neural_model.mock_neural_model_service import MockNeuralModelService
from app.service.report.report_generation_service import ReportGenerationService

ROOT = Path(__file__).resolve().parent


def main() -> int:
    output = ROOT / "rollout-03"
    configuration = ConfigurationLoader(
        ROOT.parents[2] / "backend/main/config/development"
    ).load()
    reports = ReportGenerationService(configuration, MockNeuralModelService())
    cases = {
        case["id"]: case
        for name in ["report", "classification"]
        for case in json.loads((ROOT / f"{name}-cases.json").read_text())
    }
    rows = [
        json.loads(line)
        for line in (output / "responses.jsonl").read_text().splitlines()
    ]
    details = []
    for row in rows:
        result: dict[str, Any] = {
            "model": row["model"],
            "case": row.get("case"),
            "phase": row["phase"],
            "isPassed": False,
            "seconds": row.get("seconds"),
        }
        try:
            if row["phase"] == "overflow-rejection":
                assert row["httpStatus"] == 400
            else:
                assert row.get("httpStatus") == 200 and not row.get("error")
                assert row.get("finishReason") == "stop"
                assert row["seconds"] < 120
                generated = json.loads(row["content"])
                if row["phase"] == "two-near-limit-contexts":
                    assert generated == {"ok": True}
                    assert 16200 <= row["inputTokens"] <= 16256
                else:
                    case = cases[row["case"].split("-parallel-")[0]]
                    schema = case["payload"]["response_format"]["json_schema"]["schema"]
                    jsonschema.validate(generated, schema)
                    if row["phase"] == "eight-image-reports":
                        reports.complete(
                            row["content"],
                            UltrasoundExaminationRequest.model_validate(case["body"]),
                            model_id=row["model"],
                            language_code=LanguageCode(case["language"]),
                        )
                    else:
                        assert {item["imageId"] for item in generated["images"]} == {
                            f"image-{number}" for number in range(1, 7)
                        }
            result["isPassed"] = True
        except Exception as error:
            result.update(
                errorType=type(error).__name__, errorCode=getattr(error, "code", None)
            )
        details.append(result)
    counts = dict(Counter(row["phase"] for row in rows))
    is_complete = counts == {
        "eight-image-reports": 8,
        "two-near-limit-contexts": 8,
        "eight-six-image-requests": 8,
        "overflow-rejection": 4,
    }
    result = {
        "isComplete": is_complete,
        "isPassed": is_complete and all(row["isPassed"] for row in details),
        "count": len(rows),
        "passed": sum(row["isPassed"] for row in details),
        "phaseCounts": counts,
        "details": details,
    }
    (output / "validation.json").write_text(json.dumps(result, indent=2) + "\n")
    print(json.dumps({key: value for key, value in result.items() if key != "details"}))
    return 0 if result["isPassed"] else 1


if __name__ == "__main__":
    raise SystemExit(main())
