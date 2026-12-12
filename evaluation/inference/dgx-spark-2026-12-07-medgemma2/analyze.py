"""Validate synthetic model outputs using the current main backend and explicit case expectations."""

from __future__ import annotations

import json
import statistics
from pathlib import Path
from typing import Any

import jsonschema

from app.core.configuration.configuration_loader import ConfigurationLoader
from app.core.localization.language_code import LanguageCode
from app.model.ultrasound.ultrasound_examination_request import (
    UltrasoundExaminationRequest,
)
from app.model.ultrasound.ultrasound_voice_form_generation import (
    UltrasoundVoiceFormGeneration,
)
from app.service.dictation.voice_form_validator import VoiceFormValidator
from app.service.neural_model.mock_neural_model_service import MockNeuralModelService
from app.service.report.report_generation_service import ReportGenerationService


def main() -> int:
    root = Path(__file__).resolve().parent
    cases = {item["id"]: item for item in json.loads((root / "cases.json").read_text())}
    for diagnostic_path in root.glob("cases-vision-*.json"):
        cases.update(
            {item["id"]: item for item in json.loads(diagnostic_path.read_text())}
        )
    configuration = ConfigurationLoader(
        root.parents[2] / "backend/main/config/development"
    ).load()
    reports = ReportGenerationService(configuration, MockNeuralModelService())
    summary = []
    for path in sorted(
        [
            *root.glob("baseline-?b.jsonl"),
            *root.glob("baseline-??b.jsonl"),
            *root.glob("candidate-*.jsonl"),
            *root.glob("recommended-*.jsonl"),
            *root.glob("diagnostic-*.jsonl"),
        ]
    ):
        if ".memory." in path.name:
            continue
        results = []
        for line in path.read_text().splitlines():
            source = json.loads(line)
            case = cases[source["case"]]
            row: dict[str, Any] = {
                "case": source["case"],
                "kind": case["kind"],
                "language": case["language"],
                "seconds": source["seconds"],
                "ttftSeconds": source["ttftSeconds"],
                "isSchemaValid": False,
                "isCasePassed": False,
                "isExpectedMatch": None,
                "finishReason": source["finishReason"],
            }
            try:
                if "error" in source:
                    raise ValueError(source["error"])
                parsed = json.loads(source["content"])
                schema = case["payload"]["response_format"]["json_schema"]["schema"]
                jsonschema.validate(parsed, schema)
                row["isSchemaValid"] = True
                language = LanguageCode(case["language"])
                if case["kind"] == "vision":
                    row["isExpectedMatch"] = parsed == case["expected"]
                    row["isCasePassed"] = row["isExpectedMatch"]
                elif case["kind"] == "dictation":
                    generated = UltrasoundVoiceFormGeneration.model_validate(parsed)
                    validated = VoiceFormValidator(
                        configuration.voice_source_localization(language)
                    ).validate(generated, case["transcript"])
                    actual = {
                        item.fieldId.value: item.value for item in validated.proposals
                    }
                    supported = {
                        "patient_name",
                        "patient_height_cm",
                        "patient_weight_kg",
                        "patient_complaints",
                    }
                    row["unsupportedRawFields"] = sorted(
                        {item.field_id.value for item in generated.root} - supported
                    )
                    row["unsupportedValidatedFields"] = sorted(set(actual) - supported)
                    mapping = {
                        "patientName": "patient_name",
                        "patientHeightCm": "patient_height_cm",
                        "patientWeightKg": "patient_weight_kg",
                    }
                    row["isExpectedMatch"] = (
                        all(
                            actual.get(mapping[key]) == value
                            for key, value in case["expected"].items()
                        )
                        and "patient_complaints" in actual
                        and not row["unsupportedValidatedFields"]
                    )
                    row["isCasePassed"] = row["isExpectedMatch"]
                    row["proposedFields"] = sorted(actual)
                    row["missingExpectedFields"] = [
                        mapping[key]
                        for key, value in case["expected"].items()
                        if actual.get(mapping[key]) != value
                    ]
                    if "patient_complaints" not in actual:
                        row["missingExpectedFields"].append("patient_complaints")
                    row["questionableFields"] = [
                        item.fieldId.value
                        for item in validated.proposals
                        if item.accuracy.value == "questionable"
                    ]
                else:
                    reports.complete(
                        source["content"],
                        UltrasoundExaminationRequest.model_validate(case["body"]),
                        model_id=source["model"],
                        language_code=language,
                    )
                    row["isCasePassed"] = True
                    if case["kind"] == "conflict":
                        row["isConflictRemarkPresent"] = bool(
                            parsed.get("descriptionRemarks")
                        )
                usage = source.get("usage") or {}
                row["outputTokens"] = usage.get("completion_tokens")
                if row["outputTokens"] and row["ttftSeconds"] is not None:
                    row["decodeTokensPerSecond"] = max(
                        0, row["outputTokens"] - 1
                    ) / max(0.001, row["seconds"] - row["ttftSeconds"])
            except Exception as error:
                row["errorType"] = type(error).__name__
                row["errorCode"] = getattr(error, "code", None)
                if row["errorCode"] is None:
                    row["diagnostic"] = str(error)[:400]
            results.append(row)
        if not results:
            continue
        model = json.loads(path.read_text().splitlines()[0])["model"]
        memory_path = path.with_suffix(".memory.jsonl")
        memory = (
            [
                json.loads(line)["memory"]
                for line in memory_path.read_text().splitlines()
            ]
            if memory_path.exists()
            else []
        )
        summary.append(
            {
                "model": model,
                "artifact": path.name,
                "recipe": "google_sampling"
                if path.name.startswith("recommended-")
                else "vision_diagnostic"
                if path.name.startswith("diagnostic-")
                else "ngram8"
                if "-ngram." in path.name
                else "primary",
                "count": len(results),
                "schemaPassed": sum(row["isSchemaValid"] for row in results),
                "checksPassed": sum(row["isCasePassed"] for row in results),
                "medianSeconds": statistics.median(row["seconds"] for row in results),
                "reportMedianSeconds": statistics.median(
                    row["seconds"]
                    for row in results
                    if row["kind"] not in {"vision", "dictation"}
                )
                if any(row["kind"] not in {"vision", "dictation"} for row in results)
                else None,
                "minAvailableGiB": min(item["MemAvailable"] for item in memory)
                / 1024**2
                if memory
                else None,
                "maxSwapUsedGiB": max(
                    item["SwapTotal"] - item["SwapFree"] for item in memory
                )
                / 1024**2
                if memory
                else None,
                "results": results,
            }
        )
    (root / "analysis.json").write_text(
        json.dumps(summary, ensure_ascii=False, indent=2) + "\n"
    )
    print(
        json.dumps(
            [
                {key: value for key, value in item.items() if key != "results"}
                for item in summary
            ],
            ensure_ascii=False,
            indent=2,
        )
    )
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
