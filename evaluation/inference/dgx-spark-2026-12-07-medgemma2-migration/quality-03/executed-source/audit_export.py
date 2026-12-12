"""Compare unquantized checkpoint tensors byte-for-byte without loading a model."""

from __future__ import annotations

import argparse
import hashlib
import json
import struct
from pathlib import Path
from typing import Any


def _inventory(directory: Path) -> dict[str, dict[str, Any]]:
    result = {}
    for path in sorted(directory.glob("*.safetensors")):
        with path.open("rb") as stream:
            length = struct.unpack("<Q", stream.read(8))[0]
            header = json.loads(stream.read(length))
        for name, metadata in header.items():
            if name == "__metadata__":
                continue
            if name in result:
                raise ValueError("Duplicate tensor " + name)
            result[name] = {**metadata, "file": str(path), "headerBytes": length + 8}
    return result


def _digest(metadata: dict[str, Any]) -> str:
    first, last = metadata["data_offsets"]
    remaining = last - first
    digest = hashlib.sha256()
    with Path(metadata["file"]).open("rb") as stream:
        stream.seek(metadata["headerBytes"] + first)
        while remaining:
            block = stream.read(min(8 * 1024**2, remaining))
            if not block:
                raise ValueError("Truncated tensor")
            digest.update(block)
            remaining -= len(block)
    return digest.hexdigest()


def main() -> int:
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--source", type=Path, required=True)
    parser.add_argument("--export", type=Path, required=True)
    parser.add_argument("--output", type=Path, required=True)
    parser.add_argument("--scope", choices=["language", "experts"], default="language")
    parser.add_argument("--parent", type=Path)
    args = parser.parse_args()
    if args.output.exists():
        raise FileExistsError(args.output)
    original = _inventory(args.source)
    exported = _inventory(args.export)
    language_linears = {
        name.removesuffix(".weight")
        for name in original
        if name.startswith("model.language_model.layers.")
        and name.endswith("_proj.weight")
        and (".self_attn." in name or ".mlp." in name)
    }
    expert_linears = {
        name.removesuffix("down_proj") + str(index) + "." + projection
        for name, metadata in original.items()
        if name.endswith(".experts.down_proj")
        for index in range(metadata["shape"][0])
        for projection in ["up_proj", "gate_proj", "down_proj"]
    }
    expected_names = expert_linears | (
        language_linears if args.scope == "language" else set()
    )
    manifest = json.loads((args.export / "quantization-run.json").read_text())
    quantized = set(manifest["quantizedModules"])
    preserved = []
    missing = []
    changed = []
    for name, metadata in original.items():
        if ".experts." in name or name.removesuffix(".weight") in quantized:
            continue
        candidate = exported.get(name)
        if candidate is None:
            missing.append(name)
            continue
        source_hash = _digest(metadata)
        export_hash = _digest(candidate)
        entry = {
            "name": name,
            "sourceSha256": source_hash,
            "exportSha256": export_hash,
            "dtype": metadata["dtype"],
            "shape": metadata["shape"],
        }
        if (
            source_hash != export_hash
            or metadata["shape"] != candidate["shape"]
            or metadata["dtype"] != candidate["dtype"]
        ):
            changed.append(entry)
        else:
            preserved.append(entry)
    source_config = json.loads((args.source / "config.json").read_text())
    export_config = json.loads((args.export / "config.json").read_text())
    config_changes = {
        key: {"source": source_config.get(key), "export": export_config.get(key)}
        for key in source_config.keys() | export_config.keys()
        if source_config.get(key) != export_config.get(key)
    }
    processors = {}
    for path in args.source.iterdir():
        if "processor" in path.name or path.name in {
            "chat_template.jinja",
            "tokenizer.json",
            "tokenizer_config.json",
            "special_tokens_map.json",
            "generation_config.json",
        }:
            target = args.export / path.name
            processors[path.name] = {
                "isPresent": target.is_file(),
                "isExact": target.is_file()
                and path.read_bytes() == target.read_bytes(),
            }
    parent_comparison = None
    if args.parent is not None:
        parent = _inventory(args.parent)
        parent_changed = []
        compared = 0
        combined_parent = hashlib.sha256()
        combined_export = hashlib.sha256()
        for name, metadata in sorted(exported.items()):
            if name.rsplit(".", 1)[0] not in quantized:
                continue
            previous = parent.get(name)
            compared += 1
            if previous is None:
                parent_changed.append(name)
                continue
            parent_hash, export_hash = _digest(previous), _digest(metadata)
            combined_parent.update((name + ":" + parent_hash).encode())
            combined_export.update((name + ":" + export_hash).encode())
            if (
                previous["dtype"] != metadata["dtype"]
                or previous["shape"] != metadata["shape"]
                or parent_hash != export_hash
            ):
                parent_changed.append(name)
        parent_comparison = {
            "compared": compared,
            "changed": parent_changed,
            "isExact": compared > 0 and not parent_changed,
            "parentTensorDigest": combined_parent.hexdigest(),
            "exportTensorDigest": combined_export.hexdigest(),
        }
    result = {
        "source": str(args.source),
        "export": str(args.export),
        "originalTensorCount": len(original),
        "exportedTensorCount": len(exported),
        "quantizedModuleCount": len(quantized),
        "preserved": preserved,
        "missing": missing,
        "changed": changed,
        "configChanges": config_changes,
        "processorFiles": processors,
        "isUnquantizedPreserved": bool(preserved) and not missing and not changed,
        "quantizationScope": args.scope,
        "expectedLanguageLinearModules": len(expected_names),
        "isQuantizationInventoryExpected": quantized == expected_names,
        "parentComparison": parent_comparison,
        "isProcessorPreserved": bool(processors)
        and all(item["isExact"] for item in processors.values())
        and set(config_changes) == {"quantization_config"},
    }
    args.output.write_text(json.dumps(result, indent=2) + "\n")
    print(
        json.dumps(
            {
                key: value
                for key, value in result.items()
                if key not in {"preserved", "configChanges", "processorFiles"}
            },
            indent=2,
        )
    )
    return (
        0
        if result["isUnquantizedPreserved"]
        and result["isQuantizationInventoryExpected"]
        else 1
    )


if __name__ == "__main__":
    raise SystemExit(main())
