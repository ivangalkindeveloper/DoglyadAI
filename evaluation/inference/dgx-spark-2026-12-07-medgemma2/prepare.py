"""Normalize historical synthetic cases and regenerate prompts with the current main backend."""

from __future__ import annotations

import copy
import hashlib
import json
from pathlib import Path
from typing import Any

from app.core.configuration.configuration_loader import ConfigurationLoader
from app.core.localization.language_code import LanguageCode
from app.model.ultrasound.ultrasound_examination_request import (
    UltrasoundExaminationRequest,
)
from app.model.ultrasound.ultrasound_voice_form_generation import (
    UltrasoundVoiceFormGeneration,
)
from app.prompt.prompt_factory import PromptFactory
from app.service.neural_model.mock_neural_model_service import MockNeuralModelService
from app.service.report.report_generation_service import ReportGenerationService


def _payload(
    system: str,
    prompt: str,
    schema: dict[str, Any],
    temperature: float,
    maximum: int,
    penalty: float,
) -> dict[str, Any]:
    return {
        "model": "google/medgemma-4b-it",
        "messages": [
            {"role": "system", "content": [{"type": "text", "text": system}]},
            {"role": "user", "content": [{"type": "text", "text": prompt}]},
        ],
        "response_format": {
            "type": "json_schema",
            "json_schema": {"name": "structured_response", "schema": schema},
        },
        "temperature": temperature,
        "max_tokens": maximum,
        "repetition_penalty": penalty,
        "top_p": 1,
        "top_k": 0,
        "seed": 42,
        "stream": True,
        "stream_options": {"include_usage": True},
    }


def main() -> int:
    root = Path(__file__).resolve().parent
    repository = root.parents[2]
    source = (
        repository
        / "evaluation/inference/dgx-spark-2026-11-05-ngram-rollout/cases-4b.json"
    )
    second = (
        repository
        / "evaluation/inference/dgx-spark-2026-11-12-hulu-med-7b-bf16/synthetic-cases.json"
    )
    configuration = ConfigurationLoader(
        repository / "backend/main/config/development"
    ).load()
    service = ReportGenerationService(configuration, MockNeuralModelService())
    historical = json.loads(source.read_text())
    for item in json.loads(second.read_text()):
        historical.append(
            {
                "id": item["name"],
                "kind": "report",
                "body": item["body"],
                "language": item["name"][-2:],
            }
        )
    cases = []
    for item in historical:
        language = LanguageCode(item.get("language", "ru"))
        case = {"id": item["id"], "kind": item["kind"], "language": language.value}
        if item["kind"] == "vision":
            case.update(
                payload=copy.deepcopy(item["payload"]), expected=item["expected"]
            )
            case["payload"]["stream_options"] = {"include_usage": True}
        elif item["kind"] == "dictation":
            factory = PromptFactory(language, configuration)
            title = configuration.resolve_examination_title("thyroidGland", language)
            contextual = configuration.resolve_examination_contextual_strings(
                "thyroidGland", language
            )
            case["transcript"] = item["transcript"]
            case["expected"] = {
                "patientName": "Иванов Иван Иванович",
                "patientHeightCm": 180,
                "patientWeightKg": 80,
            }
            case["payload"] = _payload(
                factory.voice_system_prompt(),
                factory.voice_prompt(title, item["transcript"], contextual),
                json.loads(UltrasoundVoiceFormGeneration.structured_output()),
                0,
                configuration.server.voice_form_parsing.maxTokens,
                1,
            )
        else:
            body = copy.deepcopy(item["body"])
            examination = body["examinationData"]
            examination["ultrasoundExaminationTypeId"] = examination.pop(
                "usExaminationTypeId"
            )
            examination.setdefault("isPatientPreparedForExamination", True)
            examination.setdefault("isPatientConsent", True)
            body["settingsAI"]["selectedNeuralModelId"] = "google/medgemma-4b-it"
            parsed = UltrasoundExaminationRequest.model_validate(body)
            prepared = service.prepare(parsed, language_code=language)
            case["body"] = body
            case["measurements"] = prepared.report_measurements
            case["payload"] = _payload(
                prepared.system_prompt,
                prepared.prompt,
                json.loads(prepared.structured_output),
                prepared.temperature,
                prepared.max_tokens,
                prepared.repetition_penalty,
            )
        cases.append(case)
    vision = copy.deepcopy(next(item for item in cases if item["id"] == "vision-2"))
    vision["id"] = "vision-6"
    vision["payload"]["messages"][0]["content"] += copy.deepcopy(
        vision["payload"]["messages"][0]["content"][1:] * 2
    )
    vision["expected"] = {"colours": ["red", "blue"] * 3}
    cases.append(vision)
    transcript = "Patient name John Smith. Height 180 centimeters. Weight 80 kilograms. Complaints of neck discomfort."
    language = LanguageCode("en")
    factory = PromptFactory(language, configuration)
    cases.append(
        {
            "id": "dictation-en",
            "kind": "dictation",
            "language": "en",
            "transcript": transcript,
            "expected": {
                "patientName": "John Smith",
                "patientHeightCm": 180,
                "patientWeightKg": 80,
            },
            "payload": _payload(
                factory.voice_system_prompt(),
                factory.voice_prompt(
                    configuration.resolve_examination_title("thyroidGland", language),
                    transcript,
                    configuration.resolve_examination_contextual_strings(
                        "thyroidGland", language
                    ),
                ),
                json.loads(UltrasoundVoiceFormGeneration.structured_output()),
                0,
                configuration.server.voice_form_parsing.maxTokens,
                1,
            ),
        }
    )
    for item in copy.deepcopy(cases):
        if item["kind"] != "vision":
            item["id"] += "-repeat-7"
            item["payload"]["seed"] = 7
            cases.append(item)
    (root / "cases.json").write_text(
        json.dumps(cases, ensure_ascii=False, indent=2) + "\n"
    )
    recommended = copy.deepcopy(
        [item for item in cases if "-repeat-" not in item["id"]]
    )
    for item in recommended:
        item["payload"].update(temperature=1.0, top_p=0.95, top_k=64)
    (root / "cases-recommended.json").write_text(
        json.dumps(recommended, ensure_ascii=False, indent=2) + "\n"
    )
    provenance = {
        "sources": [
            {
                "path": str(path.relative_to(repository)),
                "sha256": hashlib.sha256(path.read_bytes()).hexdigest(),
            }
            for path in (source, second)
        ],
        "caseCount": len(cases),
        "secondaryRecipe": {
            "caseCount": len(recommended),
            "temperature": 1.0,
            "top_p": 0.95,
            "top_k": 64,
            "isThinkingEnabled": False,
            "source": "https://huggingface.co/google/medgemma-2-E4B-it",
            "isDirectlyComparableToPrimary": False,
        },
        "normalizations": [
            "usExaminationTypeId renamed to ultrasoundExaminationTypeId in evaluation copy",
            "Missing preparation and consent set to true for synthetic records",
            "Prompts and schemas regenerated using current main backend",
            "Same temperature, top_p=1, top_k=0, token budget and repetition penalty for all models",
            "Additional English dictation and six-image transport case",
            "Second run with seed 7 for all report and dictation cases",
        ],
        "casesSha256": hashlib.sha256((root / "cases.json").read_bytes()).hexdigest(),
    }
    (root / "provenance.json").write_text(json.dumps(provenance, indent=2) + "\n")
    print(
        json.dumps(
            {
                "cases": len(cases),
                "kinds": {
                    kind: sum(item["kind"] == kind for item in cases)
                    for kind in sorted({item["kind"] for item in cases})
                },
            }
        )
    )
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
