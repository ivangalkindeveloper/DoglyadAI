"""Restore original dense language layers while preserving calibrated NVFP4 expert tensors."""

from __future__ import annotations

import argparse
import hashlib
import json
import shutil
import struct
from pathlib import Path
from typing import Any

from audit_export import _inventory


def _sha(path: Path) -> str:
    with path.open("rb") as stream:
        return hashlib.file_digest(stream, "sha256").hexdigest()


def _write_shard(path: Path, tensors: dict[str, dict[str, Any]]) -> None:
    header: dict[str, Any] = {"__metadata__": {"format": "pt"}}
    offset = 0
    for name, metadata in tensors.items():
        first, last = metadata["data_offsets"]
        size = last - first
        header[name] = {
            "dtype": metadata["dtype"],
            "shape": metadata["shape"],
            "data_offsets": [offset, offset + size],
        }
        offset += size
    encoded = json.dumps(header, separators=(",", ":")).encode()
    encoded += b" " * (-len(encoded) % 8)
    with path.open("xb") as output:
        output.write(struct.pack("<Q", len(encoded)))
        output.write(encoded)
        for metadata in tensors.values():
            first, last = metadata["data_offsets"]
            remaining = last - first
            with Path(metadata["file"]).open("rb") as source:
                source.seek(metadata["headerBytes"] + first)
                while remaining:
                    block = source.read(min(8 * 1024**2, remaining))
                    if not block:
                        raise ValueError("Truncated source tensor")
                    output.write(block)
                    remaining -= len(block)


def main() -> int:
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--source", type=Path, required=True)
    parser.add_argument("--parent", type=Path, required=True)
    parser.add_argument("--output", type=Path, required=True)
    args = parser.parse_args()
    args.output.mkdir()
    original = _inventory(args.source)
    parent = _inventory(args.parent)
    manifest = json.loads((args.parent / "quantization-run.json").read_text())
    dense = {name for name in manifest["quantizedModules"] if ".experts." not in name}
    if not dense or any(
        not name.startswith("model.language_model.layers.") for name in dense
    ):
        raise ValueError("Unexpected dense language module inventory")
    assignments: dict[str, dict[str, Any]] = {}
    shard_for_dense = {}
    for name, metadata in parent.items():
        prefix = name.rsplit(".", 1)[0]
        if prefix in dense:
            shard_for_dense.setdefault(prefix, Path(metadata["file"]).name)
        else:
            assignments[name] = {**metadata, "targetShard": Path(metadata["file"]).name}
    for prefix in sorted(dense):
        name = prefix + ".weight"
        if name not in original or prefix not in shard_for_dense:
            raise ValueError("Missing original dense tensor " + name)
        assignments[name] = {**original[name], "targetShard": shard_for_dense[prefix]}
    weight_map = {}
    total = 0
    for filename in sorted({value["targetShard"] for value in assignments.values()}):
        tensors = {
            name: metadata
            for name, metadata in sorted(assignments.items())
            if metadata["targetShard"] == filename
        }
        _write_shard(args.output / filename, tensors)
        for name, metadata in tensors.items():
            weight_map[name] = filename
            total += metadata["data_offsets"][1] - metadata["data_offsets"][0]
        print(json.dumps({"event": "shard_written", "file": filename}), flush=True)
    for path in args.parent.iterdir():
        if (
            path.is_file()
            and path.suffix != ".safetensors"
            and path.name
            not in {
                "model.safetensors.index.json",
                "config.json",
                "quantization-run.json",
                "recipe.yaml",
            }
        ):
            shutil.copyfile(path, args.output / path.name)
    config = json.loads((args.parent / "config.json").read_text())
    config["quantization_config"]["ignore"] = sorted(
        set(config["quantization_config"]["ignore"]) | dense
    )
    (args.output / "config.json").write_text(json.dumps(config, indent=2) + "\n")
    (args.output / "model.safetensors.index.json").write_text(
        json.dumps(
            {"metadata": {"total_size": total}, "weight_map": weight_map}, indent=2
        )
        + "\n"
    )
    manifest.update(
        hybridParentManifestSha256=_sha(args.parent / "quantization-run.json"),
        quantizedModules=[
            name for name in manifest["quantizedModules"] if name not in dense
        ],
        ignore=config["quantization_config"]["ignore"],
        restoredDenseModules=sorted(dense),
        recipe="NVFP4 experts only; original BF16 attention and shared MLP restored",
        isRecalibrated=False,
        calibrationLimit="Expert scales retained from the full-language calibration; no new calibration or evaluation examples used",
        derivationScriptSha256=_sha(Path(__file__)),
        files={
            path.name: {"bytes": path.stat().st_size, "sha256": _sha(path)}
            for path in sorted(args.output.iterdir())
            if path.is_file()
        },
    )
    (args.output / "quantization-run.json").write_text(
        json.dumps(manifest, indent=2) + "\n"
    )
    print(
        json.dumps(
            {"event": "complete", "restoredModules": len(dense), "tensorBytes": total}
        ),
        flush=True,
    )
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
