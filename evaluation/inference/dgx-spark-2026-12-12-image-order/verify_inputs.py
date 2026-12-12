"""Verify frozen prompts against the current main builder and preserve catalog hashes."""

from __future__ import annotations

import base64
import copy
import hashlib
import json
from pathlib import Path

from app.core.configuration.configuration_loader import ConfigurationLoader
from app.core.localization.language_code import LanguageCode
from app.model.ultrasound.ultrasound_examination_request import (
    UltrasoundExaminationRequest,
)
from app.service.neural_model.mock_neural_model_service import MockNeuralModelService
from app.service.report.report_generation_service import ReportGenerationService

ROOT = Path(__file__).resolve().parent
REPOSITORY = ROOT.parents[2]


def main() -> int:
    destination = ROOT / "run-01/prompt-regeneration-verification.json"
    if destination.exists():
        raise FileExistsError(destination)
    configuration = ConfigurationLoader(
        REPOSITORY / "backend/main/config/development"
    ).load()
    service = ReportGenerationService(configuration, MockNeuralModelService())
    cases = json.loads((ROOT / "order-cases.json").read_text())
    checks = []
    for case in cases:
        body = copy.deepcopy(case["body"])
        for photo in body["examinationData"]["photos"]:
            path = (ROOT / photo["data"][5:]).resolve()
            if not path.is_relative_to(ROOT / "images"):
                raise ValueError("Image outside study directory")
            photo["data"] = base64.b64encode(path.read_bytes()).decode()
        prepared = service.prepare(
            UltrasoundExaminationRequest.model_validate(body),
            language_code=LanguageCode(case["language"]),
        )
        payload = case["payload"]
        text = [
            part["text"]
            for part in payload["messages"][1]["content"]
            if part["type"] == "text"
        ]
        checks.append(
            {
                "case": case["id"],
                "isSystemPromptIdentical": payload["messages"][0]["content"]
                == [{"type": "text", "text": prepared.system_prompt}],
                "isUserTextIdentical": text == [prepared.prompt],
                "isSchemaIdentical": payload["response_format"]["json_schema"]["schema"]
                == json.loads(prepared.structured_output),
                "isGenerationSettingsIdentical": payload["temperature"]
                == prepared.temperature
                and payload["max_tokens"] == prepared.max_tokens
                and payload["repetition_penalty"] == prepared.repetition_penalty,
            }
        )
    pair_checks = []
    for index in range(0, len(cases), 2):
        first, second = cases[index : index + 2]
        normalized = []
        for case in [first, second]:
            payload = copy.deepcopy(case["payload"])
            payload["messages"][1]["content"].sort(key=lambda part: part["type"])
            normalized.append(payload)
        pair_checks.append(
            {
                "sourceCase": first["sourceCase"],
                "isOnlyOrderDifferent": first["sourceCase"] == second["sourceCase"]
                and first["body"] == second["body"]
                and normalized[0] == normalized[1]
                and first["order"] != second["order"],
            }
        )
    paths = list((REPOSITORY / "backend/main/app/prompt").rglob("*.py"))
    paths += [
        REPOSITORY / f"backend/main/config/development/{language}/l10n.json"
        for language in ["ru", "en"]
    ]
    paths += [
        REPOSITORY
        / "backend/main/app/schema/ultrasound_examination_report_structured_output.py",
        REPOSITORY / "backend/main/app/service/report/report_generation_service.py",
    ]
    result = {
        "checkedCases": len(checks),
        "checkedPairs": len(pair_checks),
        "isPassed": all(
            value
            for item in checks
            for key, value in item.items()
            if key.startswith("is")
        )
        and all(item["isOnlyOrderDifferent"] for item in pair_checks),
        "caseChecks": checks,
        "pairChecks": pair_checks,
        "currentSourceHashes": {
            str(path.relative_to(REPOSITORY)): hashlib.sha256(
                path.read_bytes()
            ).hexdigest()
            for path in sorted(paths)
        },
        "scope": "Current main builder reproduces every frozen system prompt, text, schema and generation setting; catalog hashes are taken at verification time. No inference requests are made.",
    }
    destination.write_text(json.dumps(result, indent=2) + "\n")
    print(
        json.dumps(
            {key: result[key] for key in ["checkedCases", "checkedPairs", "isPassed"]}
        )
    )
    return 0 if result["isPassed"] else 1


if __name__ == "__main__":
    raise SystemExit(main())
