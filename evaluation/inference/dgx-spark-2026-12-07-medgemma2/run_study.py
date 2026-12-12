"""Wait for verified snapshots and run the two candidates sequentially."""

from __future__ import annotations

import json
import subprocess
import sys
import time
from pathlib import Path


def main() -> int:
    root = Path(__file__).resolve().parent
    deadline = time.monotonic() + 6 * 3600
    for slug, model in (
        ("e4b", "google/medgemma-2-E4B-it"),
        ("26b", "google/medgemma-2-26B-A4B-it"),
    ):
        while time.monotonic() < deadline:
            download_path = root / "download-results.json"
            baseline_path = root / "baseline-runtime.json"
            try:
                downloads = (
                    json.loads(download_path.read_text())
                    if download_path.exists()
                    else []
                )
                baselines = (
                    json.loads(baseline_path.read_text())
                    if baseline_path.exists()
                    else {}
                )
            except json.JSONDecodeError:
                time.sleep(2)
                continue
            if baselines.get("restored") and any(
                item["model"] == model and item["isVerified"] for item in downloads
            ):
                break
            result = subprocess.run(
                [
                    "docker",
                    "inspect",
                    "-f",
                    "{{json .State}}",
                    "doglyad-medgemma2-download",
                ],
                check=True,
                capture_output=True,
                text=True,
                timeout=15,
            )
            state = json.loads(result.stdout)
            if not state["Running"] and state["ExitCode"] != 0:
                raise RuntimeError("Weight download failed")
            time.sleep(15)
        else:
            raise TimeoutError("Verified model snapshot deadline exceeded")
        print(
            json.dumps(
                {"model": model, "event": "candidate_started", "time": time.time()}
            ),
            flush=True,
        )
        subprocess.run(
            [sys.executable, str(root / "run_candidate.py"), slug],
            check=True,
            timeout=7200,
        )
        print(
            json.dumps(
                {"model": model, "event": "candidate_completed", "time": time.time()}
            ),
            flush=True,
        )
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
