"""Verify binary export rewriting against the independent safetensors reader."""

from __future__ import annotations

import json
import sys
from pathlib import Path

import numpy as np
import pytest
from safetensors.numpy import load_file, save_file

from derive_expert_export import main


def test_restores_dense_weights_and_preserves_experts(
    tmp_path: Path, monkeypatch: pytest.MonkeyPatch
) -> None:
    source, parent, output = (
        tmp_path / name for name in ["source", "parent", "output"]
    )
    source.mkdir()
    parent.mkdir()
    dense = "model.language_model.layers.0.self_attn.q_proj"
    expert = "model.language_model.layers.0.experts.0.up_proj"
    vision = "model.vision_tower.weight"
    original_dense = np.array([[1.25, -2.0], [3.5, 0]], dtype=np.float32)
    original_vision = np.array([4.75], dtype=np.float32)
    save_file(
        {dense + ".weight": original_dense, vision: original_vision},
        source / "model.safetensors",
    )
    expert_packed = np.array([1, 23, 45, 67], dtype=np.uint8)
    expert_scale = np.array([0.75], dtype=np.float32)
    save_file(
        {
            dense + ".weight_packed": np.array([255], dtype=np.uint8),
            dense + ".weight_scale": np.array([0.5], dtype=np.float32),
            expert + ".weight_packed": expert_packed,
            expert + ".weight_scale": expert_scale,
            vision: original_vision,
        },
        parent / "model.safetensors",
    )
    (parent / "quantization-run.json").write_text(
        json.dumps({"quantizedModules": [dense, expert]})
    )
    (parent / "config.json").write_text(
        json.dumps({"quantization_config": {"ignore": ["model.vision_tower"]}})
    )
    (parent / "processor_config.json").write_text('{"patch_size":14}')
    monkeypatch.setattr(
        sys,
        "argv",
        [
            "derive_expert_export.py",
            "--source",
            str(source),
            "--parent",
            str(parent),
            "--output",
            str(output),
        ],
    )
    assert main() == 0
    result = load_file(output / "model.safetensors")
    assert set(result) == {
        dense + ".weight",
        expert + ".weight_packed",
        expert + ".weight_scale",
        vision,
    }
    np.testing.assert_array_equal(result[dense + ".weight"], original_dense)
    np.testing.assert_array_equal(result[expert + ".weight_packed"], expert_packed)
    np.testing.assert_array_equal(result[expert + ".weight_scale"], expert_scale)
    np.testing.assert_array_equal(result[vision], original_vision)
    config = json.loads((output / "config.json").read_text())
    assert dense in config["quantization_config"]["ignore"]
    manifest = json.loads((output / "quantization-run.json").read_text())
    assert manifest["quantizedModules"] == [expert]
    assert manifest["isRecalibrated"] is False
    index = json.loads((output / "model.safetensors.index.json").read_text())
    assert set(index["weight_map"]) == set(result)
    assert (output / "processor_config.json").read_bytes() == (
        parent / "processor_config.json"
    ).read_bytes()
    with pytest.raises(FileExistsError):
        main()
