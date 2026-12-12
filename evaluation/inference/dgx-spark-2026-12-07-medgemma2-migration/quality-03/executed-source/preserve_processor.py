"""Create a distinct export with original tokenizer and processor metadata."""

from __future__ import annotations

import argparse
import hashlib
import json
import os
import shutil
from pathlib import Path


def _sha(path: Path) -> str:
    with path.open("rb") as stream:
        return hashlib.file_digest(stream, "sha256").hexdigest()


def main() -> int:
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--source", type=Path, required=True)
    parser.add_argument("--raw", type=Path, required=True)
    parser.add_argument("--output", type=Path, required=True)
    args = parser.parse_args()
    args.output.mkdir()
    restored = []
    for path in args.raw.iterdir():
        if not path.is_file() or path.name == "quantization-run.json":
            continue
        target = args.output / path.name
        source = args.source / path.name
        if "processor" in path.name or path.name in {
            "chat_template.jinja",
            "tokenizer.json",
            "tokenizer_config.json",
            "special_tokens_map.json",
            "generation_config.json",
        }:
            shutil.copyfile(source, target)
            restored.append(
                {
                    "name": path.name,
                    "rawSha256": _sha(path),
                    "sourceSha256": _sha(source),
                    "finalSha256": _sha(target),
                }
            )
        elif path.suffix == ".safetensors":
            os.link(path, target)
        else:
            shutil.copyfile(path, target)
    manifest = json.loads((args.raw / "quantization-run.json").read_text())
    manifest.update(
        rawExportManifestSha256=_sha(args.raw / "quantization-run.json"),
        processorRestoration=restored,
        processorRestorationReason="Remove saved calibration truncation at 8192 tokens and preserve exact original metadata",
        preservationScriptSha256=_sha(Path(__file__)),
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
            {"restoredProcessorFiles": len(restored), "output": str(args.output)}
        )
    )
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
