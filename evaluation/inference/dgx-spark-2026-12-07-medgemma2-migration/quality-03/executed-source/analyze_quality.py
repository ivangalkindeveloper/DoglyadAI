"""Validate migration responses with main's report checks and the frozen ultrasound scorer."""

from __future__ import annotations

import argparse
import importlib.util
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

ROOT = Path(__file__).resolve().parent


def main() -> int:
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--attempt", type=int, default=1)
    parser.add_argument("--classification-slug", default="26b-nvfp4")
    args = parser.parse_args()
    output = ROOT / f"quality-{args.attempt:02d}"
    configuration = ConfigurationLoader(
        ROOT.parents[2] / "backend/main/config/development"
    ).load()
    reports = ReportGenerationService(configuration, MockNeuralModelService())
    summaries = []
    for path in sorted(output.glob("*.jsonl")):
        if ".memory." in path.name or not path.stem.endswith(("-synthetic", "-report")):
            continue
        suite = path.stem.rsplit("-", 1)[-1]
        cases = {
            item["id"]: item
            for item in json.loads((ROOT / f"{suite}-cases.json").read_text())
        }
        rows = [json.loads(line) for line in path.read_text().splitlines()]
        if len({row["case"] for row in rows}) != len(rows):
            raise ValueError("Duplicate response case IDs")
        details = []
        for row in rows:
            case = cases[row["case"]]
            result: dict[str, Any] = {
                "case": row["case"],
                "isSchemaValid": False,
                "isApplicationValid": False,
                "seconds": row["seconds"],
            }
            try:
                if (
                    row.get("error")
                    or row.get("httpStatus") != 200
                    or row.get("finishReason") != "stop"
                ):
                    raise ValueError("Incomplete or failed generation")
                generated = json.loads(row["content"])
                jsonschema.validate(
                    generated,
                    case["payload"]["response_format"]["json_schema"]["schema"],
                )
                result["isSchemaValid"] = True
                if case["kind"] == "vision":
                    result["isApplicationValid"] = generated == case["expected"]
                elif case["kind"] == "dictation":
                    proposals = VoiceFormValidator(
                        configuration.voice_source_localization(
                            LanguageCode(case["language"])
                        )
                    ).validate(
                        UltrasoundVoiceFormGeneration.model_validate(generated),
                        case["transcript"],
                    )
                    actual = {
                        item.fieldId.value: item.value for item in proposals.proposals
                    }
                    expected = {
                        "patient_name": case["expected"]["patientName"],
                        "patient_height_cm": case["expected"]["patientHeightCm"],
                        "patient_weight_kg": case["expected"]["patientWeightKg"],
                    }
                    result["isApplicationValid"] = (
                        all(actual.get(k) == v for k, v in expected.items())
                        and "patient_complaints" in actual
                        and not set(actual) - {*expected, "patient_complaints"}
                    )
                else:
                    reports.complete(
                        row["content"],
                        UltrasoundExaminationRequest.model_validate(case["body"]),
                        model_id=row["model"],
                        language_code=LanguageCode(case["language"]),
                    )
                    result["isApplicationValid"] = True
            except Exception as error:
                result["errorType"] = type(error).__name__
                result["errorCode"] = getattr(error, "code", None)
                result["diagnostic"] = str(error)[:250]
            details.append(result)
        memory_path = path.with_suffix(".memory.jsonl")
        memory = (
            [
                json.loads(line)["memory"]
                for line in memory_path.read_text().splitlines()
            ]
            if memory_path.exists()
            else []
        )
        summaries.append(
            {
                "artifact": path.name,
                "count": len(rows),
                "expectedCount": len(cases),
                "isComplete": len(rows) == len(cases),
                "schemaPassed": sum(row["isSchemaValid"] for row in details),
                "applicationPassed": sum(row["isApplicationValid"] for row in details),
                "medianSeconds": statistics.median(row["seconds"] for row in rows)
                if rows
                else None,
                "minAvailableGiB": min(sample["MemAvailable"] for sample in memory)
                / 1024**2
                if memory
                else None,
                "details": details,
            }
        )
    result: dict[str, Any] = {"suites": summaries}
    classification = output / f"{args.classification_slug}-classification.jsonl"
    if classification.exists():
        old_root = ROOT.parent / "dgx-spark-2026-12-07-ultrasound-classification"
        spec = importlib.util.spec_from_file_location(
            "frozen_ultrasound_scorer", old_root / "analyze.py"
        )
        if spec is None or spec.loader is None:
            raise ImportError("Cannot load frozen ultrasound scorer")
        scorer = importlib.util.module_from_spec(spec)
        spec.loader.exec_module(scorer)
        cases = {
            case["id"]: case
            for case in json.loads((ROOT / "classification-cases.json").read_text())
        }
        dataset = {
            item["caseId"]: item
            for item in json.loads((ROOT / "dataset.json").read_text())
        }
        scorer.ROOT = old_root
        baseline, old_singles = scorer._score("26b", cases, dataset)
        scorer.ROOT = output
        candidate, new_singles = scorer._score(
            f"{args.classification_slug}-classification", cases, dataset
        )
        comparison = scorer._comparison(old_singles, new_singles)
        difference = (
            candidate["balancedLesionAccuracy"] - baseline["balancedLesionAccuracy"]
        )
        result["ultrasound"] = {
            "baseline": baseline,
            "candidate": candidate,
            "pairedComparison": comparison,
            "balancedAccuracyDifference": difference,
            "isWithinFivePointGate": candidate["isComplete"] and difference >= -0.05,
        }
        (output / "classification-scored.json").write_text(
            json.dumps(new_singles, indent=2) + "\n"
        )
    (output / "analysis.json").write_text(
        json.dumps(result, ensure_ascii=False, indent=2) + "\n"
    )
    print(
        json.dumps(
            {
                "suites": [
                    {k: v for k, v in entry.items() if k != "details"}
                    for entry in summaries
                ],
                "ultrasound": {
                    k: v
                    for k, v in result.get("ultrasound", {}).items()
                    if k
                    in {
                        "balancedAccuracyDifference",
                        "isWithinFivePointGate",
                        "pairedComparison",
                    }
                },
            },
            ensure_ascii=False,
            indent=2,
        )
    )
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
