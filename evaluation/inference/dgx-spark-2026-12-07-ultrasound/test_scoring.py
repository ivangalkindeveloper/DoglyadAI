"""Check failure denominators, image identity, mask geometry and paired statistics."""

from __future__ import annotations

import copy
import json
from pathlib import Path
from typing import Any

import numpy as np
import pytest
from PIL import Image

from analyze import ROOT, _comparison, _parse, _point, _score


def _fixture() -> tuple[dict[str, Any], dict[str, Any], dict[str, Any]]:
    cases = json.loads((ROOT / "cases.json").read_text())
    row = json.loads((ROOT / "dataset.json").read_text())[0]
    observation = {
        "imageId": "image-1",
        **row["expected"],
        "lesionPoint": {"x": 0.5, "y": 0.5},
    }
    result = {
        "httpStatus": 200,
        "finishReason": "stop",
        "content": json.dumps({"images": [observation]}),
    }
    return cases[0], row, result


def test_complete_response_and_truncation() -> None:
    case, _, result = _fixture()
    assert _parse(result, case)[1] is None
    result["finishReason"] = "length"
    assert _parse(result, case) == ([], "transport_or_incomplete")


def test_duplicate_image_ids_do_not_pass_schema_alone() -> None:
    _, _, result = _fixture()
    case = next(
        item
        for item in json.loads((ROOT / "cases.json").read_text())
        if item["id"] == "multi-2-1-forward"
    )
    value = json.loads(result["content"])
    value["images"] *= 2
    result["content"] = json.dumps(value)
    assert _parse(result, case) == ([], "image_id_or_order")


def test_normalized_point_uses_original_mask_geometry() -> None:
    _, row, _ = _fixture()
    cache = ROOT.parents[2] / "build/evaluation/ultrasound/breast-v1"
    mask = np.array(Image.open(cache / row["masks"][0]["path"]).convert("L"))
    positive = np.argwhere(mask > 0)[len(np.argwhere(mask > 0)) // 2]
    negative = np.argwhere(mask == 0)[0]
    for (y, x), expected in [(positive, True), (negative, False)]:
        observation = {
            "lesionPoint": {
                "x": (float(x) + 0.5) / row["width"],
                "y": (float(y) + 0.5) / row["height"],
            }
        }
        assert _point(observation, row, cache) == expected
    assert not _point({"lesionPoint": None}, row, cache)
    assert not _point({"lesionPoint": {"x": 1.1, "y": 0.5}}, row, cache)


def test_abstention_and_failed_requests_remain_in_denominator(
    tmp_path: Path, monkeypatch: pytest.MonkeyPatch
) -> None:
    import analyze

    case, row, result = _fixture()
    cases = {}
    dataset = {}
    responses = []
    for index in range(3):
        item = copy.deepcopy(case)
        item["id"] = str(index)
        item["sourceCaseIds"] = [index]
        cases[str(index)] = item
        dataset[index] = row
        response = copy.deepcopy(result)
        response.update(case=str(index), seconds=1, ttftSeconds=0.1)
        if index == 1:
            value = json.loads(response["content"])
            value["images"][0]["classification"] = "uncertain"
            response["content"] = json.dumps(value)
        if index == 2:
            response.update(httpStatus=500, error="test failure")
        responses.append(response)
    (tmp_path / "fixture.jsonl").write_text(
        "\n".join(json.dumps(item) for item in responses) + "\n"
    )
    monkeypatch.setattr(analyze, "ROOT", tmp_path)
    monkeypatch.setattr(analyze, "_point", lambda *arguments: False)
    summary, _ = _score("fixture", cases, dataset, tmp_path)
    assert summary["lesionAccuracy"] == {"correct": 1, "total": 3, "fraction": 1 / 3}
    assert summary["abstentions"] == 1
    assert summary["protocolValid"]["correct"] == 2


def test_paired_statistics_match_known_discordance() -> None:
    old = {
        i: {"expected": "benign" if i < 3 else "malignant", "isCorrect": i in [0, 3]}
        for i in range(6)
    }
    new = {i: {**value, "isCorrect": True} for i, value in old.items()}
    result = _comparison(old, new)
    assert result["improved"] == 4
    assert result["regressed"] == 0
    assert result["mcnemarExactP"] == pytest.approx(0.125)
    assert result["balancedAccuracyDifference95"][0] > 0
