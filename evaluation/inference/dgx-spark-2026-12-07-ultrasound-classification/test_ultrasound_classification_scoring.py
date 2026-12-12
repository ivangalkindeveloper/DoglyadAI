"""Verify classification denominators, image identity and paired statistics."""

from __future__ import annotations

import copy
import hashlib
import importlib.util
import json
from pathlib import Path

import pytest

_spec = importlib.util.spec_from_file_location(
    "ultrasound_classification_analysis", Path(__file__).with_name("analyze.py")
)
assert _spec is not None and _spec.loader is not None
analyze = importlib.util.module_from_spec(_spec)
_spec.loader.exec_module(analyze)


def test_abstention_and_http_error_remain_in_denominator(
    tmp_path: Path, monkeypatch: pytest.MonkeyPatch
) -> None:
    template = json.loads((analyze.ROOT / "cases.json").read_text())[0]
    cases = {}
    dataset = {}
    responses = []
    for index, prediction in enumerate(["benign", "uncertain", "invalid"]):
        case = copy.deepcopy(template)
        case.update(id=str(index), sourceCaseIds=[index])
        cases[str(index)] = case
        dataset[index] = {"expected": {"classification": "benign"}}
        response = {
            "case": str(index),
            "httpStatus": 200,
            "finishReason": "stop",
            "seconds": 1,
            "ttftSeconds": 0.1,
            "usage": {"prompt_tokens": 10, "completion_tokens": 5},
            "content": json.dumps(
                {"images": [{"imageId": "image-1", "classification": prediction}]}
            ),
        }
        if prediction == "invalid":
            response.update(httpStatus=500, error="fixture failure")
        responses.append(response)
    (tmp_path / "fixture.jsonl").write_text(
        "\n".join(json.dumps(item) for item in responses) + "\n"
    )
    monkeypatch.setattr(analyze, "ROOT", tmp_path)
    summary, _ = analyze._score("fixture", cases, dataset)
    assert summary["lesionAccuracy"] == {"correct": 1, "total": 3, "fraction": 1 / 3}
    assert summary["abstentions"] == 1
    assert summary["protocolValid"]["correct"] == 2


def test_repeated_ids_and_incomplete_generation_are_errors() -> None:
    cases = json.loads((analyze.ROOT / "cases.json").read_text())
    case = next(item for item in cases if item["id"] == "multi-2-1-forward")
    result = {
        "httpStatus": 200,
        "finishReason": "stop",
        "content": json.dumps(
            {"images": [{"imageId": "image-1", "classification": "benign"}] * 2}
        ),
    }
    assert analyze._parse(result, case) == ([], "image_id_or_order")
    result["finishReason"] = "length"
    assert analyze._parse(result, case) == ([], "transport_or_incomplete")


def test_paired_statistics_match_known_discordance() -> None:
    old = {
        i: {"expected": "benign" if i < 3 else "malignant", "isCorrect": i in [0, 3]}
        for i in range(6)
    }
    new = {i: {**value, "isCorrect": True} for i, value in old.items()}
    result = analyze._comparison(old, new)
    assert result["improved"] == 4
    assert result["regressed"] == 0
    assert result["mcnemarExactP"] == pytest.approx(0.125)
    assert result["balancedAccuracyDifference95"][0] > 0


def test_visual_control_http_failure_cannot_pass_with_correct_content(
    tmp_path: Path, monkeypatch: pytest.MonkeyPatch
) -> None:
    contents = (analyze.ROOT / "cases-counterfactual.json").read_bytes()
    (tmp_path / "cases-counterfactual.json").write_bytes(contents)
    (tmp_path / "experiments.json").write_text(
        json.dumps(
            {
                "secondarySuites": [
                    {
                        "id": "counterfactual",
                        "cases": "cases-counterfactual.json",
                        "sha256": hashlib.sha256(contents).hexdigest(),
                    }
                ]
            }
        )
    )
    responses = [
        {
            "case": case["id"],
            "httpStatus": 200 if index == 0 else 500,
            "finishReason": "stop",
            "content": json.dumps({"answer": case["expected"]}),
        }
        for index, case in enumerate(json.loads(contents))
    ]
    (tmp_path / "4b-counterfactual.jsonl").write_text(
        "\n".join(json.dumps(item) for item in responses) + "\n"
    )
    monkeypatch.setattr(analyze, "ROOT", tmp_path)
    result = analyze._controls()["4b"]["counterfactual"]
    assert result["isComplete"] is True
    assert result["accuracy"] == {"correct": 1, "total": 2, "fraction": 0.5}
    assert result["cases"][1]["isProtocolValid"] is False
