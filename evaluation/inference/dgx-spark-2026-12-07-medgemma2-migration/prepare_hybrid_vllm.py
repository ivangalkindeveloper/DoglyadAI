"""Preserve hybrid weights and exclude tied virtual value projections from quantization."""

from __future__ import annotations

import argparse
import json
import os
import time
from pathlib import Path

from run_quantization import _sha


def main() -> int:
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--parent", type=Path, required=True)
    parser.add_argument("--output", type=Path, required=True)
    args = parser.parse_args()
    if args.output.exists():
        raise FileExistsError(args.output)
    manifest = json.loads((args.parent / "quantization-run.json").read_text())
    config = json.loads((args.parent / "config.json").read_text())
    restored = set(manifest["restoredDenseModules"])
    virtual = sorted(
        name.removesuffix("k_proj") + "v_proj"
        for name in restored
        if name.endswith(".self_attn.k_proj")
        and name.removesuffix("k_proj") + "v_proj" not in restored
    )
    if len(virtual) != 5:
        raise ValueError("Unexpected tied value-projection inventory")
    config["quantization_config"]["ignore"] = sorted(
        set(config["quantization_config"]["ignore"]) | set(virtual)
    )
    args.output.mkdir()
    for path in args.parent.iterdir():
        if path.is_file() and path.name not in {"config.json", "quantization-run.json"}:
            os.link(path, args.output / path.name)
    (args.output / "config.json").write_text(json.dumps(config, indent=2) + "\n")
    manifest.update(
        ignore=config["quantization_config"]["ignore"],
        compatibilityParentManifestSha256=_sha(args.parent / "quantization-run.json"),
        vllmCompatibilityExtraIgnoredModules=virtual,
        compatibilityReason="Global attention ties V to K and omits V checkpoint weights, but vLLM checks the Q/K/V quantization schemes before constructing its fused layer",
        compatibilityScriptSha256=_sha(Path(__file__)),
        compatibilityPrepared=time.time(),
    )
    manifest["files"]["config.json"] = {
        "bytes": (args.output / "config.json").stat().st_size,
        "sha256": _sha(args.output / "config.json"),
    }
    (args.output / "quantization-run.json").write_text(
        json.dumps(manifest, indent=2) + "\n"
    )
    from vllm.model_executor.layers.quantization.compressed_tensors.compressed_tensors import (
        CompressedTensorsConfig,
    )
    from vllm.model_executor.layers.quantization.compressed_tensors.utils import (
        should_ignore_layer,
    )
    from vllm.model_executor.models.gemma4_mm import Gemma4ForConditionalGeneration

    quantization = CompressedTensorsConfig.from_config(config["quantization_config"])
    quantization.apply_vllm_mapper(Gemma4ForConditionalGeneration.hf_to_vllm_mapper)
    checks = {}
    for index in range(config["text_config"]["num_hidden_layers"]):
        for suffix in [
            "self_attn.qkv_proj",
            "self_attn.o_proj",
            "mlp.gate_up_proj",
            "mlp.down_proj",
        ]:
            name = f"language_model.model.layers.{index}.{suffix}"
            checks[name] = should_ignore_layer(
                name,
                ignore=quantization.ignore,
                fused_mapping=Gemma4ForConditionalGeneration.packed_modules_mapping,
            )
    result = {
        "virtualIgnoredModules": virtual,
        "denseFusedChecks": checks,
        "isPassed": all(checks.values()),
        "isAllWeightFilesHardlinked": all(
            (args.parent / p.name).stat().st_ino == p.stat().st_ino
            for p in args.output.glob("*.safetensors")
        ),
    }
    (args.output / "vllm-compatibility.json").write_text(
        json.dumps(result, indent=2) + "\n"
    )
    print(
        json.dumps(
            {key: value for key, value in result.items() if key != "denseFusedChecks"},
            indent=2,
        )
    )
    return 0 if result["isPassed"] and result["isAllWeightFilesHardlinked"] else 1


if __name__ == "__main__":
    raise SystemExit(main())
