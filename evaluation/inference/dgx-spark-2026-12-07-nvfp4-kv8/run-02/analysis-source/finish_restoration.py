"""Finish cleanup after the API startup race without restarting healthy engines."""

from __future__ import annotations

import fcntl
import json
import subprocess
import sys
import time
import urllib.error
import urllib.request

from compare import FILES, INFERENCE, _oom, _sha
from runtime import ROOT, _memory, _run, _state


def main() -> int:
    output = ROOT / "run-02"
    destination = output / "restoration-recovery.json"
    if destination.exists():
        raise FileExistsError(destination)
    locks = []
    for name in ["evaluation.lock", ".infrastructure-operation-lock"]:
        lock = (INFERENCE / name).open("a")
        fcntl.flock(lock, fcntl.LOCK_EX | fcntl.LOCK_NB)
        locks.append(lock)
    if (INFERENCE / ".infrastructure-update-lock").exists():
        raise RuntimeError("An infrastructure update lock exists")
    state = json.loads((output / "runtime.json").read_text())
    if state.get(
        "restorationError"
    ) != "URLError: <urlopen error [Errno 111] Connection refused>" or not state.get(
        "restored"
    ):
        raise ValueError("Unexpected restoration state")
    if {name: _sha(INFERENCE / name) for name in FILES} != state["profileHashesBefore"]:
        raise ValueError("Managed configuration changed")
    for before in state["containersBefore"]:
        after = _state(before["name"])
        if (
            not after["state"]["Running"]
            or after["image"] != before["image"]
            or after["command"] != before["command"]
        ):
            raise RuntimeError("Managed container changed")
    address = _run(["tailscale", "ip", "-4"])
    status = None
    for _ in range(20):
        request = urllib.request.Request(
            f"http://{address}:8100/v1/generation",
            data=b"{}",
            headers={"Content-Type": "application/json"},
        )
        try:
            with urllib.request.urlopen(request, timeout=5) as response:
                status = response.status
        except urllib.error.HTTPError as error:
            status = error.code
        except OSError:
            time.sleep(2)
            continue
        break
    if status != 401:
        raise RuntimeError(f"API readiness probe failed: {status}")
    for slug in ["27b-nvfp4", "26b-nvfp4"]:
        name = f"doglyad-kv8-{slug}"
        if _state(name)["state"]["Running"]:
            raise RuntimeError("A candidate is still running")
        _run(["docker", "rm", name])
    observation = INFERENCE / "diagnostics/memory-after-nvfp4-kv8-20261207-24h.jsonl"
    if observation.exists():
        raise FileExistsError(observation)
    with (output / "new-observer.log").open("x") as stream:
        observer = subprocess.Popen(
            [
                sys.executable,
                str(INFERENCE / "memory-observe.py"),
                "--output",
                str(observation),
                "--duration",
                "86400",
                "--interval",
                "60",
            ],
            stdin=subprocess.DEVNULL,
            stdout=stream,
            stderr=subprocess.STDOUT,
            start_new_session=True,
        )
    result = {
        "time": time.time(),
        "isPassed": True,
        "originalError": state["restorationError"],
        "resolution": "The first probe preceded API readiness; a bounded retry returned 401. No managed container or configuration was changed.",
        "unauthorizedStatus": status,
        "oomNow": _oom(),
        "memory": _memory(),
        "newIdleObservation": {"pid": observer.pid, "output": str(observation)},
        "scriptSha256": _sha(ROOT / "finish_restoration.py"),
    }
    destination.write_text(json.dumps(result, indent=2) + "\n")
    print(json.dumps(result, indent=2))
    for lock in locks:
        lock.close()
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
