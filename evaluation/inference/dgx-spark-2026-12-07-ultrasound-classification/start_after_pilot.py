"""Start the corrected protocol only after the interrupted pilot restores services."""

from __future__ import annotations

import json
import os
import sys
import time
from pathlib import Path


def main() -> int:
    root = Path(__file__).resolve().parent
    pilot = root.with_name("ultrasound-20261207")
    review = json.loads((pilot / "protocol-review.json").read_text())
    if review["status"] != "aborted_protocol_pilot":
        raise RuntimeError("Unexpected pilot state")
    deadline = time.monotonic() + 3600
    while time.monotonic() < deadline:
        state = json.loads((pilot / "runtime.json").read_text())
        if state.get("restorationError"):
            raise RuntimeError("Pilot did not restore the working stack")
        if state.get("restored") and state.get("newIdleObservation"):
            os.execv(sys.executable, [sys.executable, "-u", str(root / "run_study.py")])
        time.sleep(5)
    raise TimeoutError("Pilot restoration timeout")


if __name__ == "__main__":
    raise SystemExit(main())
