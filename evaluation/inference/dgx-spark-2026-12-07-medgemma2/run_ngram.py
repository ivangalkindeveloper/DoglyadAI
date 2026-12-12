"""Check the existing ngram acceleration recipe on E4B after its primary series."""

from __future__ import annotations

import json
import subprocess
import sys
import time
from pathlib import Path


def main() -> int:
    root = Path(__file__).resolve().parent
    deadline = time.monotonic() + 3600
    while time.monotonic() < deadline:
        path = root / "candidate-e4b-runtime.json"
        if path.exists():
            try:
                if json.loads(path.read_text()).get("restored"):
                    break
            except json.JSONDecodeError:
                pass
        time.sleep(10)
    else:
        raise TimeoutError("Primary E4B series has not restored the stack")
    subprocess.run(
        [sys.executable, str(root / "run_candidate.py"), "e4b", "--is-ngram"],
        check=True,
        timeout=7200,
    )
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
