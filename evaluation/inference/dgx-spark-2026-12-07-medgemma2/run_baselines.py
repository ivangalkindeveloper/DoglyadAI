"""Measure deployed engines independently, then restore the managed inference stack."""

from __future__ import annotations

import json
import os
import signal
import subprocess
import sys
import time
import urllib.request
from pathlib import Path
from typing import Any

ROOT = Path(__file__).resolve().parent
IMAGE = "sha256:89154ef00dd15368d2b293c167e5cc7dbb521fcfb2fbb77510e0d4df2b820e8f"


def _run(arguments: list[str], timeout: int = 180) -> str:
    result = subprocess.run(
        arguments, check=True, capture_output=True, text=True, timeout=timeout
    )
    return result.stdout.strip()


def _root(command: str, timeout: int = 180) -> str:
    return _run(
        [
            "docker",
            "run",
            "--rm",
            "--network",
            "none",
            "--privileged",
            "--pid=host",
            "--user",
            "0",
            "--entrypoint",
            "/usr/bin/nsenter",
            IMAGE,
            "--target",
            "1",
            "--mount",
            "--pid",
            "--",
            "/bin/sh",
            "-eu",
            "-c",
            command,
        ],
        timeout,
    )


def _memory() -> dict[str, int]:
    keys = {
        "MemTotal",
        "MemAvailable",
        "Cached",
        "AnonPages",
        "Slab",
        "SwapTotal",
        "SwapFree",
    }
    return {
        line.split(":")[0]: int(line.split()[1])
        for line in Path("/proc/meminfo").read_text().splitlines()
        if line.split(":")[0] in keys
    }


def _state(container: str) -> dict[str, Any]:
    value = json.loads(_run(["docker", "inspect", container]))[0]
    return {
        "name": container,
        "image": value["Image"],
        "state": value["State"],
        "restarts": value["RestartCount"],
        "command": value["Config"]["Cmd"],
    }


def _wait(container: str, deadline: float) -> str:
    low_samples = 0
    while time.monotonic() < deadline:
        value = json.loads(_run(["docker", "inspect", container]))[0]
        if not value["State"]["Running"]:
            raise RuntimeError("Engine exited: " + container)
        memory = _memory()
        with (ROOT / "baseline-startup-memory.jsonl").open("a") as stream:
            stream.write(
                json.dumps(
                    {"time": time.time(), "container": container, "memory": memory}
                )
                + "\n"
            )
        low_samples = low_samples + 1 if memory["MemAvailable"] < 8 * 1024 * 1024 else 0
        if low_samples >= 3:
            _run(["docker", "stop", "--time", "30", container])
            raise MemoryError("Host reserve below 8 GiB for three samples")
        address = next(iter(value["NetworkSettings"]["Networks"].values()))["IPAddress"]
        try:
            with urllib.request.urlopen(
                f"http://{address}:8000/health", timeout=3
            ) as response:
                if response.status == 200:
                    return f"http://{address}:8000"
        except OSError:
            pass
        time.sleep(3)
    raise TimeoutError("Engine startup deadline exceeded")


def main() -> int:
    study: dict[str, Any] = {
        "started": time.time(),
        "models": [],
        "memoryBefore": _memory(),
    }
    observer_pid = 1860222
    command = Path(f"/proc/{observer_pid}/cmdline")
    if (
        command.exists()
        and b"memory-observe.py" in command.read_bytes()
        and b"memory-20261206-idle-24h.jsonl" in command.read_bytes()
    ):
        os.kill(observer_pid, signal.SIGTERM)
        study["interruptedIdleObservation"] = {
            "pid": observer_pid,
            "time": time.time(),
            "reason": "User-requested model comparison and weight download",
        }
    try:
        _root("systemctl stop doglyad-inference.service")
        for slug, model in (
            ("4b", "google/medgemma-4b-it"),
            ("27b", "google/medgemma-27b-it"),
        ):
            container = f"doglyad-dgx-vllm_medgemma_{slug}-1"
            _root("sync; sysctl -w vm.drop_caches=3")
            entry: dict[str, Any] = {"model": model, "memoryStopped": _memory()}
            started = time.monotonic()
            _run(["docker", "start", container])
            url = _wait(container, time.monotonic() + 1200)
            entry["startupSeconds"] = time.monotonic() - started
            entry["memoryReady"] = _memory()
            entry["containerBefore"] = _state(container)
            download = json.loads(
                _run(["docker", "inspect", "doglyad-medgemma2-download"])
            )[0]
            is_downloading = download["State"]["Running"]
            if is_downloading:
                _run(["docker", "pause", "doglyad-medgemma2-download"])
            try:
                _run(
                    [
                        sys.executable,
                        str(ROOT / "benchmark.py"),
                        "--url",
                        url,
                        "--model",
                        model,
                        "--output",
                        str(ROOT / f"baseline-{slug}.jsonl"),
                    ],
                    timeout=3600,
                )
            finally:
                if is_downloading:
                    _run(["docker", "unpause", "doglyad-medgemma2-download"])
            entry["containerAfter"] = _state(container)
            entry["memoryAfter"] = _memory()
            study["models"].append(entry)
            (ROOT / "baseline-runtime.json").write_text(
                json.dumps(study, indent=2) + "\n"
            )
            _run(["docker", "stop", "--time", "60", container])
            print(
                json.dumps(
                    {
                        "model": model,
                        "event": "complete",
                        "startupSeconds": entry["startupSeconds"],
                    }
                ),
                flush=True,
            )
    finally:
        _root("systemctl start doglyad-inference.service", timeout=3600)
        study["restored"] = time.time()
        study["memoryRestored"] = _memory()
        (ROOT / "baseline-runtime.json").write_text(json.dumps(study, indent=2) + "\n")
        print(json.dumps({"event": "working_stack_restored"}), flush=True)
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
