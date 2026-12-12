"""Download pinned model snapshots and verify every weight file against its LFS hash."""

from __future__ import annotations

import hashlib
import json
import os
import time
from pathlib import Path

from huggingface_hub import snapshot_download


def main() -> int:
    root = Path("/study")
    models = json.loads((root / "model-metadata.json").read_text())
    results = []
    token = os.environ["HF_TOKEN"].strip()
    if len(token) >= 2 and token[0] == token[-1] and token[0] in {"'", '"'}:
        token = token[1:-1]
    for model in models:
        print(
            json.dumps(
                {
                    "model": model["model"],
                    "event": "download_started",
                    "time": time.time(),
                }
            ),
            flush=True,
        )
        path = Path(
            snapshot_download(
                repo_id=model["model"],
                token=token,
                revision=model["revision"],
                max_workers=1,
                allow_patterns=[
                    "*.json",
                    "*.model",
                    "*.txt",
                    "*.safetensors",
                    "*.jinja",
                    "README.md",
                    "LICENSE",
                ],
            )
        )
        files = []
        for weight in model["weights"]:
            digest = hashlib.sha256()
            with (path / weight["rfilename"]).open("rb") as stream:
                while chunk := stream.read(8 * 1024 * 1024):
                    digest.update(chunk)
            assert digest.hexdigest() == weight["lfs"]["sha256"]
            files.append(
                {
                    "file": weight["rfilename"],
                    "sha256": digest.hexdigest(),
                    "bytes": (path / weight["rfilename"]).stat().st_size,
                }
            )
        results.append(
            {
                "model": model["model"],
                "revision": model["revision"],
                "snapshot": str(path),
                "weights": files,
                "isVerified": True,
            }
        )
        (root / "download-results.json").write_text(
            json.dumps(results, indent=2) + "\n"
        )
        print(
            json.dumps(
                {"model": model["model"], "event": "verified", "time": time.time()}
            ),
            flush=True,
        )
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
