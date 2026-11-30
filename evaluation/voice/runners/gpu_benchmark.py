from __future__ import annotations

import argparse
import hashlib
import importlib.util
import json
from pathlib import Path
from typing import Any

from evaluation.voice.common import ROOT
from evaluation.voice.datasets.generate import file_sha256
from evaluation.voice.datasets.natural_birth_dates import VERSION as NATURAL_DATE_VERSION
from evaluation.voice.datasets.natural_birth_dates import natural_date_text
from evaluation.voice.runners.run_server_benchmark import PACKS
from evaluation.voice.runners.server_parse import load_cases, score_response, summarize


def prepare(output: Path, *, natural_dates: bool = False, quality_regressions: bool = False) -> None:
    from app.core.localization.language_code import LanguageCode
    from app.core.configuration.configuration_loader import ConfigurationLoader
    from app.core.configuration.variables import Variables
    from app.model.ultrasound.ultrasound_voice_form_generation import UltrasoundVoiceFormGeneration
    from app.prompt.prompt_factory import PromptFactory

    configuration = ConfigurationLoader(Variables().configuration_directory).load()
    schema = json.loads(UltrasoundVoiceFormGeneration.structured_output())
    rows: list[dict[str, Any]] = []
    for pack, corpus_name, folder in PACKS:
        cases = load_cases(
            ROOT / "build/voice-eval/text" / f"{corpus_name}.jsonl",
            None,
            ROOT / "build/voice-eval/audio" / folder / "manifest.json",
        )
        date_style_counts = {"en": 0, "ru": 0}
        for case in cases:
            if not case["inputText"]:
                raise ValueError(f"Missing ideal text: {case['id']}")
            language = LanguageCode(case["locale"])
            text = case["inputText"]
            date_style = None
            if natural_dates and "patientDateOfBirth" in case["expectedFields"]:
                spoken = date_style_counts[case["locale"]] % 2 == 0
                date_style_counts[case["locale"]] += 1
                text = natural_date_text(case, spoken=spoken)
                date_style = "spoken" if spoken else "written"
            rows.append(
                {
                    "id": case["id"],
                    "pack": pack,
                    "locale": case["locale"],
                    "scenario": case["scenario"],
                    "expectedFields": case["expectedFields"],
                    "inputText": text,
                    "inputVersion": NATURAL_DATE_VERSION if natural_dates else "legacy-digit-dates-v1",
                    "birthDateStyle": date_style,
                    "systemPrompt": PromptFactory(language, configuration).voice_system_prompt(),
                    "prompt": PromptFactory(LanguageCode.EN, configuration).voice_prompt(
                        configuration.resolve_examination_title(case["examinationTypeId"], language),
                        text,
                        configuration.resolve_examination_contextual_strings(case["examinationTypeId"], language),
                    ),
                    "schema": schema,
                }
            )
    if len(rows) != 372 or len({row["id"] for row in rows}) != 372:
        raise ValueError("Expected exactly 372 unique cases")
    for pack, _, _ in PACKS:
        for locale in ("en", "ru"):
            if sum(row["pack"] == pack and row["locale"] == locale for row in rows) != 62:
                raise ValueError(f"Incomplete {pack}/{locale}")
    if quality_regressions:
        fixtures = json.loads(
            (ROOT / "evaluation/voice/datasets/fixtures/gpu_quality_regression.json").read_text(encoding="utf-8")
        )
        for fixture in fixtures:
            template = next(row for row in rows if row["locale"] == fixture["locale"])
            rows.append(
                {
                    **template,
                    **fixture,
                    "pack": "quality-regression",
                    "scenario": "quality-regression",
                    "birthDateStyle": None,
                    "prompt": PromptFactory(LanguageCode.EN, configuration).voice_prompt(
                        json.loads(template["prompt"])["examinationType"],
                        fixture["inputText"],
                        json.loads(template["prompt"])["contextualStrings"],
                    ),
                }
            )
        if len({row["id"] for row in rows}) != len(rows):
            raise ValueError("Duplicate quality-regression case ID")
    output.parent.mkdir(parents=True, exist_ok=True)
    output.write_text("".join(json.dumps(row, ensure_ascii=False) + "\n" for row in rows), encoding="utf-8")
    print(f"Prepared {len(rows)} cases in {output}")


def score(
    cases_path: Path, results_path: Path, output_path: Path, *, baseline_validator_path: Path | None = None
) -> None:
    from app.core.localization.language_code import LanguageCode
    from app.core.configuration.configuration_loader import ConfigurationLoader
    from app.core.configuration.variables import Variables
    from app.model.ultrasound.ultrasound_voice_form_generation import UltrasoundVoiceFormGeneration
    from app.service.dictation.voice_form_validator import VoiceFormValidator

    baseline_validator = None
    configuration = ConfigurationLoader(Variables().configuration_directory).load()
    validator_path = ROOT / "backend/main/app/service/dictation/voice_form_validator.py"
    if baseline_validator_path is not None:
        spec = importlib.util.spec_from_file_location("voice_benchmark_baseline", baseline_validator_path)
        if spec is None or spec.loader is None:
            raise ValueError("Cannot load the frozen baseline validator")
        module = importlib.util.module_from_spec(spec)
        spec.loader.exec_module(module)
        baseline_validator = module.validate_voice_form_generation
        validator_path = baseline_validator_path

    cases = {
        row["id"]: row for line in cases_path.read_text(encoding="utf-8").splitlines() if (row := json.loads(line))
    }
    result_rows = [json.loads(line) for line in results_path.read_text(encoding="utf-8").splitlines()]
    results = {row["id"]: row for row in result_rows}
    if len(results) != len(result_rows):
        raise ValueError("Duplicate result case IDs")
    if set(results) != set(cases):
        raise ValueError(f"Case mismatch: {len(results)} results for {len(cases)} cases")
    scored: list[dict[str, Any]] = []
    for case_id, case in cases.items():
        result = results[case_id]
        row: dict[str, Any] = {
            "id": case_id,
            "pack": case["pack"],
            "locale": case["locale"],
            "scenario": case["pack"],
            "elapsedSeconds": result.get("elapsedSeconds"),
            "status": result["status"],
            "expectedFieldIds": list(case["expectedFields"]),
        }
        if result["status"] == "ok":
            try:
                generated = UltrasoundVoiceFormGeneration.model_validate_json(result["content"])
                if result.get("finishReason") == "length":
                    raise ValueError("Model output was truncated by the token limit")
                validated = (
                    baseline_validator(generated, case["inputText"])
                    if baseline_validator_path is not None
                    else VoiceFormValidator(
                        configuration.voice_source_localization(LanguageCode(case["locale"]))
                    ).validate(generated, case["inputText"])
                )
                response = validated.model_dump(mode="json")
                row["generatedProposals"] = generated.model_dump(mode="json")
                row["response"] = response
                row["score"] = score_response(case["expectedFields"], response, case["locale"])
            except (ValueError, TypeError, KeyError) as error:
                row["status"] = "validation_error"
                row["error"] = str(error)[:300]
        else:
            row["error"] = result.get("error", "")
        scored.append(row)
    report = {
        "modelId": json.loads(results_path.read_text(encoding="utf-8").splitlines()[0])["modelId"],
        "source": "ideal-text/direct-vllm",
        "casesSha256": file_sha256(cases_path),
        "rawResultsSha256": file_sha256(results_path),
        "validatorSha256": file_sha256(validator_path),
        "validationSourcesSha256": (
            {"baseline_validation.py": file_sha256(validator_path)}
            if baseline_validator_path is not None
            else {
                name: file_sha256(ROOT / "backend/main/app/service" / name)
                for name in (
                    "clinical_value_is_supported.py",
                    "examination_number_markers.py",
                    "gender_from_evidence.py",
                    "has_birth_date_cue.py",
                    "has_content_outside_evidence.py",
                    "has_examination_number_evidence.py",
                    "labeled_birth_date.py",
                    "labeled_clinical_text.py",
                    "labeled_examination_number.py",
                    "labeled_measurement.py",
                    "labeled_patient_gender.py",
                    "patient_name_metadata_evidence.py",
                    "repair_patient_name_evidence.py",
                    "source_birth_date.py",
                    "source_measurement.py",
                    "source_number.py",
                    "source_year.py",
                    "voice_form_validator.py",
                )
            }
        ),
        "inputsAndGoldSha256": hashlib.sha256(
            json.dumps(
                [
                    {key: case[key] for key in ("id", "pack", "locale", "expectedFields", "inputText", "schema")}
                    for case in cases.values()
                ],
                ensure_ascii=False,
                sort_keys=True,
            ).encode("utf-8")
        ).hexdigest(),
        "inputVersions": sorted({case.get("inputVersion", "legacy-digit-dates-v1") for case in cases.values()}),
        "results": scored,
        "byLocaleScenario": summarize(scored),
    }
    output_path.parent.mkdir(parents=True, exist_ok=True)
    output_path.write_text(json.dumps(report, ensure_ascii=False, indent=2) + "\n", encoding="utf-8")
    print(f"Scored {len(scored)} cases for {report['modelId']} in {output_path}")


def main() -> None:
    parser = argparse.ArgumentParser()
    subparsers = parser.add_subparsers(dest="command", required=True)
    prepare_parser = subparsers.add_parser("prepare")
    prepare_parser.add_argument("output", type=Path)
    prepare_parser.add_argument("--natural-dates", action="store_true")
    prepare_parser.add_argument("--quality-regressions", action="store_true")
    score_parser = subparsers.add_parser("score")
    score_parser.add_argument("cases", type=Path)
    score_parser.add_argument("results", type=Path)
    score_parser.add_argument("output", type=Path)
    score_parser.add_argument("--baseline-validator", type=Path)
    arguments = parser.parse_args()
    if arguments.command == "prepare":
        prepare(
            arguments.output, natural_dates=arguments.natural_dates, quality_regressions=arguments.quality_regressions
        )
    else:
        score(
            arguments.cases, arguments.results, arguments.output, baseline_validator_path=arguments.baseline_validator
        )


if __name__ == "__main__":
    main()
