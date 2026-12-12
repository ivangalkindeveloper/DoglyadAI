"""Bounded runtime helpers for the isolated ultrasound comparison."""

from __future__ import annotations

import json
import subprocess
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
        with (ROOT / "startup-memory.jsonl").open("a") as stream:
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
