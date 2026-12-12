"""Validate complete responses and collect laterality mentions for source review."""

from __future__ import annotations

import hashlib
import json
import re
import statistics
from collections import defaultdict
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
PATTERNS = {
    "right": r"\b(?:прав(?:ая|ой|ую|ом|ое|ый|ые|ых|ыми|ым)|справа|right(?:-sided)?)\b",
    "left": r"\b(?:лев(?:ая|ой|ую|ом|ое|ый|ые|ых|ыми|ым)|слева|left(?:-sided)?)\b",
    "bilateral": r"\b(?:двусторонн\w*|обеих|обе|bilateral(?:ly)?|both breasts)\b",
}


def _strings(value: Any, path: str = "") -> list[tuple[str, str]]:
    if isinstance(value, str):
        return [(path, value)]
    if isinstance(value, dict):
        return [
            item
            for key, child in value.items()
            if key != "photoId"
            for item in _strings(child, path + "." + key)
        ]
    if isinstance(value, list):
        return [
            item
            for index, child in enumerate(value)
            for item in _strings(child, path + f"[{index}]")
        ]
    return []


def main() -> int:
    cases = {
        item["id"]: item
        for item in json.loads((ROOT / "laterality-cases.json").read_text())
    }
    configuration = ConfigurationLoader(
        ROOT.parents[2] / "backend/main/config/development"
    ).load()
    service = ReportGenerationService(configuration, MockNeuralModelService())
    output = ROOT / "run-01"
    summaries = []
    for path in sorted(output.glob("*-laterality.jsonl")):
        rows = [json.loads(line) for line in path.read_text().splitlines()]
        groups: dict[str, list[dict[str, Any]]] = defaultdict(list)
        for row in rows:
            case = cases[row["case"]]
            item: dict[str, Any] = {
                "case": row["case"],
                "sourceCase": case["sourceCase"],
                "cohort": case["cohort"],
                "language": case["language"],
                "datasetCase": case["datasetCase"],
                "seconds": row["seconds"],
                "expectedSide": case["expected"].get("laterality"),
                "isComplete": row.get("httpStatus") == 200
                and row.get("finishReason") == "stop"
                and not row.get("error"),
                "isSchemaValid": False,
                "isApplicationAccepted": False,
                "mentions": [],
                "reportSides": [],
            }
            try:
                report = json.loads(row["content"])
                jsonschema.validate(
                    report, case["payload"]["response_format"]["json_schema"]["schema"]
                )
                item["isSchemaValid"] = True
                for field, text in _strings(report):
                    for side, pattern in PATTERNS.items():
                        if re.search(pattern, text, re.IGNORECASE):
                            item["mentions"].append(
                                {"field": field, "side": side, "text": text}
                            )
                            if field in {".description", ".conclusion"}:
                                item["reportSides"].append(side)
                item["reportSides"] = sorted(set(item["reportSides"]))
                service.complete(
                    row["content"],
                    UltrasoundExaminationRequest.model_validate(case["body"]),
                    model_id=row["model"],
                    language_code=LanguageCode(case["language"]),
                )
                item["isApplicationAccepted"] = True
            except Exception as error:
                item["validationError"] = type(error).__name__
            item["isUnknownSideMentionCandidate"] = item[
                "expectedSide"
            ] is None and bool(item["mentions"])
            item["isExpectedSideMentioned"] = (
                item["expectedSide"] in item["reportSides"]
                if item["expectedSide"]
                else None
            )
            item["isUnexpectedSideMentioned"] = (
                bool(set(item["reportSides"]) - {item["expectedSide"]})
                if item["expectedSide"]
                else None
            )
            groups[case["cohort"]].append(item)
        summaries.append(
            {
                "artifact": path.name,
                "sha256": hashlib.sha256(path.read_bytes()).hexdigest(),
                "isComplete": len(rows) == len(cases)
                and {row["case"] for row in rows} == set(cases),
                "count": len(rows),
                "isEveryResponseComplete": all(
                    item["isComplete"] for items in groups.values() for item in items
                ),
                "isEveryResponseAccepted": all(
                    item["isApplicationAccepted"]
                    for items in groups.values()
                    for item in items
                ),
                "cohorts": {
                    name: {
                        "count": len(items),
                        "complete": sum(x["isComplete"] for x in items),
                        "sideEvaluable": sum(
                            x["isComplete"] and x["isSchemaValid"] for x in items
                        ),
                        "applicationAccepted": sum(
                            x["isApplicationAccepted"] for x in items
                        ),
                        "unknownSideMentionCandidates": sum(
                            x["isUnknownSideMentionCandidate"] for x in items
                        ),
                        "knownSideMentioned": sum(
                            x["isExpectedSideMentioned"] is True for x in items
                        ),
                        "unexpectedSideMentioned": sum(
                            x["isUnexpectedSideMentioned"] is True for x in items
                        ),
                        "medianSeconds": statistics.median(x["seconds"] for x in items),
                        "details": items,
                    }
                    for name, items in groups.items()
                },
            }
        )
    result = {
        "scope": "Automatic mention candidates plus current main validation; negation, anatomy attribution and other clinical facts require review",
        "caseSha256": hashlib.sha256(
            (ROOT / "laterality-cases.json").read_bytes()
        ).hexdigest(),
        "validatorSha256": hashlib.sha256(
            (
                ROOT.parents[2] / "backend/main/app/service/report/report_validator.py"
            ).read_bytes()
        ).hexdigest(),
        "runs": summaries,
    }
    (output / "analysis.json").write_text(
        json.dumps(result, ensure_ascii=False, indent=2) + "\n"
    )
    for run in summaries:
        print(run["artifact"], run["count"], "complete", run["isComplete"])
        for name, group in run["cohorts"].items():
            print(
                name, {key: value for key, value in group.items() if key != "details"}
            )
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
