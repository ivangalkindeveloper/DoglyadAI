"""Probe image count and ordering before the candidate coordinator restores the stack."""

from __future__ import annotations

import json
import os
import signal
import subprocess
import sys
import time
from pathlib import Path


def _processes() -> list[tuple[int, list[str]]]:
    result = []
    for path in Path("/proc").glob("[0-9]*/cmdline"):
        try:
            result.append((int(path.parent.name), path.read_text().split("\0")))
        except OSError:
            continue
    return result


def main() -> int:
    root = Path(__file__).resolve().parent
    parent_pid = None
    secondary_pid = None
    deadline = time.monotonic() + 300
    while time.monotonic() < deadline:
        for pid, arguments in _processes():
            if (
                any(Path(arg).name == "run_candidate.py" for arg in arguments)
                and "26b" in arguments
            ):
                parent_pid = pid
            if any(Path(arg).name == "benchmark.py" for arg in arguments) and any(
                arg.endswith("recommended-26b.jsonl") for arg in arguments
            ):
                secondary_pid = pid
        if parent_pid is not None and secondary_pid is not None:
            break
        time.sleep(0.5)
    else:
        raise TimeoutError("Active secondary series not found")
    is_paused = False
    try:
        os.kill(parent_pid, signal.SIGSTOP)
        is_paused = True
        print("Coordinator paused until bounded vision probe completes", flush=True)
        deadline = time.monotonic() + 600
        while time.monotonic() < deadline:
            if not Path(f"/proc/{secondary_pid}").exists():
                break
            status = Path(f"/proc/{secondary_pid}/status").read_text()
            if "State:\tZ" in status:
                break
            time.sleep(1)
        else:
            raise TimeoutError("Secondary benchmark did not complete")
        path = root / "recommended-26b.jsonl"
        if len(path.read_text().splitlines()) != 13:
            raise RuntimeError("Secondary series is incomplete")
        inspected = subprocess.run(
            ["docker", "inspect", "doglyad-bench-medgemma2-26b"],
            capture_output=True,
            text=True,
            check=True,
            timeout=15,
        )
        container = json.loads(inspected.stdout)[0]
        if not container["State"]["Running"]:
            raise RuntimeError("Candidate has already stopped")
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
                "google/medgemma-2-26B-A4B-it",
                "--cases",
                str(root / "cases-vision-26b.json"),
                "--output",
                str(root / "diagnostic-26b.jsonl"),
            ],
            check=True,
            timeout=600,
        )
    finally:
        if is_paused:
            os.kill(parent_pid, signal.SIGCONT)
            print("Coordinator resumed", flush=True)
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
