"""Probe image ordering after the active secondary series, then release its paused coordinator."""

from __future__ import annotations

import json
import os
import signal
import subprocess
import sys
import time
from pathlib import Path


def main() -> int:
    root = Path(__file__).resolve().parent
    parent_pid = 1955617
    if (
        b"run_candidate.py\x00e4b"
        not in Path(f"/proc/{parent_pid}/cmdline").read_bytes()
    ):
        raise RuntimeError("Unexpected coordinator process")
    try:
        deadline = time.monotonic() + 900
        while time.monotonic() < deadline:
            path = root / "recommended-e4b.jsonl"
            if path.exists() and len(path.read_text().splitlines()) == 13:
                break
            time.sleep(2)
        else:
            raise TimeoutError("Secondary series did not finish")
        inspected = subprocess.run(
            ["docker", "inspect", "doglyad-bench-medgemma2-e4b"],
            capture_output=True,
            text=True,
            check=True,
            timeout=15,
        )
        container = json.loads(inspected.stdout)[0]
        address = next(iter(container["NetworkSettings"]["Networks"].values()))[
            "IPAddress"
        ]
        subprocess.run(
            [
                sys.executable,
                str(root / "benchmark.py"),
                "--url",
                f"http://{address}:8000",
                "--model",
                "google/medgemma-2-E4B-it",
                "--cases",
                str(root / "cases-vision-diagnostic.json"),
                "--output",
                str(root / "diagnostic-e4b.jsonl"),
            ],
            check=True,
            timeout=600,
        )
    finally:
        os.kill(parent_pid, signal.SIGCONT)
        print("Primary coordinator resumed", flush=True)
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
