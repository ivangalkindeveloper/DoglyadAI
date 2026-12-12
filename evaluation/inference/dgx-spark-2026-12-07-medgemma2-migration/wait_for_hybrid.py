"""Start the hybrid comparison after the first suite restores the managed stack."""

from __future__ import annotations

import fcntl
import json
import os
import sys
import time

from run_quantization import INFERENCE
from runtime import ROOT


def main() -> int:
    deadline = time.monotonic() + 10800
    while time.monotonic() < deadline:
        state = json.loads((ROOT / "quality-01/runtime.json").read_text())
        hybrid_path = ROOT / "hybrid-builder-runtime.json"
        hybrid = json.loads(hybrid_path.read_text()) if hybrid_path.exists() else {}
        if state.get("error") or state.get("restorationError") or hybrid.get("error"):
            raise RuntimeError("Prerequisite failed; hybrid quality suite cancelled")
        if (
            state.get("restored")
            and state.get("newIdleObservation")
            and hybrid.get("completed")
        ):
            with (INFERENCE / "evaluation.lock").open("a") as lock:
                try:
                    fcntl.flock(lock, fcntl.LOCK_EX | fcntl.LOCK_NB)
                except BlockingIOError:
                    time.sleep(3)
                    continue
            print(
                json.dumps({"event": "hybrid_suite_starting", "time": time.time()}),
                flush=True,
            )
            os.execv(
                sys.executable,
                [
                    sys.executable,
                    str(ROOT / "run_quality.py"),
                    "--attempt",
                    "2",
                    "--models",
                    "26b-hybrid",
                    "--quantized-directory",
                    str(ROOT / "nvfp4-experts-bf16-dense"),
                    "--export-audit",
                    str(ROOT / "export-audit-hybrid.json"),
                ],
            )
        time.sleep(3)
    raise TimeoutError("Hybrid quality prerequisite wait exceeded three hours")


if __name__ == "__main__":
    raise SystemExit(main())
