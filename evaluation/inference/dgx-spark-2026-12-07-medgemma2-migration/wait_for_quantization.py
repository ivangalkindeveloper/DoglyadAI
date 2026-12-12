"""Start the frozen quality suite after quantization restores and releases the host."""

from __future__ import annotations

import fcntl
import json
import os
import sys
import time

from run_quantization import INFERENCE
from runtime import ROOT


def main() -> int:
    deadline = time.monotonic() + 7200
    while time.monotonic() < deadline:
        state = json.loads((ROOT / "quantization-runtime.json").read_text())
        if state.get("error") or state.get("restorationError"):
            raise RuntimeError(
                "Quantization or restoration failed; quality suite cancelled"
            )
        if state.get("restored") and state.get("newIdleObservation"):
            with (INFERENCE / "evaluation.lock").open("a") as lock:
                try:
                    fcntl.flock(lock, fcntl.LOCK_EX | fcntl.LOCK_NB)
                except BlockingIOError:
                    time.sleep(3)
                    continue
            print(
                json.dumps({"event": "quality_suite_starting", "time": time.time()}),
                flush=True,
            )
            os.execv(sys.executable, [sys.executable, str(ROOT / "run_quality.py")])
        time.sleep(3)
    raise TimeoutError("Quantization restoration wait exceeded two hours")


if __name__ == "__main__":
    raise SystemExit(main())
