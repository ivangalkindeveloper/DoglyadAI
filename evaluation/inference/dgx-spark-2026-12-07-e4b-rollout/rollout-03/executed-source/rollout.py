"""Apply the generated E4B profile with a memory guard and automatic rollback."""

from __future__ import annotations

import fcntl
import hashlib
import json
import shutil
import signal
import subprocess
import sys
import time
import urllib.error
import urllib.request
from pathlib import Path
from typing import Any

from runtime import IMAGE, ROOT, _memory, _root, _run, _state

INFERENCE = Path("/opt/doglyad/inference")
OUTPUT = ROOT / "rollout-03"
STAGED = ROOT / "generated"
HELPER = "doglyad-e4b-start-helper"
OLD = "doglyad-dgx-vllm_medgemma_4b-1"
API = "doglyad-dgx-backend_inference-1"
FILES = [
    "docker-compose.yml",
    "profile.json",
    "start.sh",
    "start.py",
    "host_profile.py",
    "compose_document.py",
    "config/server.json",
]


def _oom() -> int:
    return int(
        next(
            line.split()[1]
            for line in Path("/proc/vmstat").read_text().splitlines()
            if line.startswith("oom_kill ")
        )
    )


def _interrupt(number: int, frame: Any) -> None:
    raise InterruptedError(f"Received signal {number}")


def _guard(child: subprocess.Popen[str], phase: str, duration: float) -> None:
    deadline = time.monotonic() + duration
    low_samples = 0
    with (OUTPUT / "memory.jsonl").open("a") as stream:
        while child.poll() is None:
            memory = _memory()
            stream.write(
                json.dumps({"time": time.time(), "phase": phase, "memory": memory})
                + "\n"
            )
            stream.flush()
            low_samples = low_samples + 1 if memory["MemAvailable"] < 8 * 1024**2 else 0
            if low_samples >= 3:
                raise MemoryError("Host reserve below 8 GiB for three samples")
            if time.monotonic() >= deadline:
                raise TimeoutError(phase + " deadline exceeded")
            time.sleep(1)
    if child.returncode:
        raise RuntimeError(f"{phase} exited with {child.returncode}")


def _start() -> list[str]:
    return [
        "docker",
        "run",
        "--rm",
        "--name",
        HELPER,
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
        "/bin/bash",
        str(INFERENCE / "start.sh"),
    ]


def main() -> int:
    OUTPUT.mkdir()
    lock = (INFERENCE / "evaluation.lock").open("a")
    fleet_lock = (INFERENCE / ".infrastructure-operation-lock").open("a")
    for handle in (lock, fleet_lock):
        fcntl.flock(handle, fcntl.LOCK_EX | fcntl.LOCK_NB)
    if (INFERENCE / ".infrastructure-update-lock").exists():
        raise RuntimeError("A fleet release lock exists")
    profile = json.loads((STAGED / "profile.json").read_text())
    models = {
        model["modelId"]: "doglyad-dgx-" + model["service"] + "-1"
        for model in profile["models"]
    }
    previous = json.loads((INFERENCE / "profile.json").read_text())
    old_containers = [
        "doglyad-dgx-" + model["service"] + "-1" for model in previous["models"]
    ]
    state: dict[str, Any] = {
        "started": time.time(),
        "oomBefore": _oom(),
        "memoryBefore": _memory(),
        "models": models,
        "before": {name: _state(name) for name in old_containers + [API]},
    }
    backup = OUTPUT / "backup"
    backup.mkdir()
    for name in FILES:
        destination = backup / name
        destination.parent.mkdir(exist_ok=True, parents=True)
        shutil.copy2(INFERENCE / name, destination)
    state["generatedHashes"] = {
        name: hashlib.sha256((STAGED / name).read_bytes()).hexdigest() for name in FILES
    }
    state["sourceHashes"] = {
        p.name: hashlib.sha256(p.read_bytes()).hexdigest() for p in ROOT.glob("*.py")
    }
    shutil.copytree(STAGED, OUTPUT / "generated")
    source = OUTPUT / "executed-source"
    source.mkdir()
    for path in ROOT.glob("*.py"):
        shutil.copy2(path, source / path.name)
    child: subprocess.Popen[str] | None = None
    is_applied = False

    def save() -> None:
        temporary = OUTPUT / "runtime.tmp"
        temporary.write_text(json.dumps(state, indent=2) + "\n")
        temporary.replace(OUTPUT / "runtime.json")

    signal.signal(signal.SIGTERM, _interrupt)
    signal.signal(signal.SIGINT, _interrupt)
    save()
    try:
        _run(
            [
                "docker",
                "stop",
                "--time",
                "60",
                API,
                OLD,
                models["google/medgemma-27b-it"],
            ]
        )
        is_applied = True
        for name in FILES:
            _root(f"cp {STAGED / name} {INFERENCE / name}")
        with (OUTPUT / "startup.log").open("x") as log:
            child = subprocess.Popen(
                _start(), stdout=log, stderr=subprocess.STDOUT, text=True
            )
            _guard(child, "startup", 2400)
        state.update(ready=time.time(), memoryReady=_memory())
        routes = {}
        for model, name in models.items():
            value = json.loads(_run(["docker", "inspect", name]))[0]
            address = value["NetworkSettings"]["Networks"]["doglyad-dgx_default"][
                "IPAddress"
            ]
            routes[model] = f"http://{address}:8000"
            with urllib.request.urlopen(
                routes[model] + "/health", timeout=5
            ) as response:
                if response.status != 200:
                    raise RuntimeError("Model health failed: " + model)
        (OUTPUT / "routes.json").write_text(json.dumps(routes, indent=2) + "\n")
        save()
        with (OUTPUT / "stress.log").open("x") as log:
            child = subprocess.Popen(
                [
                    sys.executable,
                    str(ROOT / "stress.py"),
                    "--routes",
                    str(OUTPUT / "routes.json"),
                    "--output",
                    str(OUTPUT / "responses.jsonl"),
                ],
                stdout=log,
                stderr=subprocess.STDOUT,
                text=True,
            )
            _guard(child, "load", 2400)
        state["loadCompleted"] = time.time()
        save()
        with (OUTPUT / "memory.jsonl").open("a") as stream:
            for _ in range(60):
                memory = _memory()
                stream.write(
                    json.dumps({"time": time.time(), "phase": "idle", "memory": memory})
                    + "\n"
                )
                stream.flush()
                if memory["MemAvailable"] < 8 * 1024**2:
                    raise MemoryError("Idle reserve below 8 GiB")
                time.sleep(5)
        state["after"] = {name: _state(name) for name in [*models.values(), API]}
        if not all(
            item["state"]["Running"] and not item["state"]["OOMKilled"]
            for item in state["after"].values()
        ):
            raise RuntimeError("A required container stopped or was OOM killed")
        for name in (
            "doglyad-dgx-vllm_hulu_med_7b-1",
            "doglyad-dgx-vllm_hulu_med_32b-1",
        ):
            if (
                state["before"][name]["state"]["StartedAt"]
                != state["after"][name]["state"]["StartedAt"]
            ):
                raise RuntimeError("A Hulu engine restarted")
        state["oomAfter"] = _oom()
        if state["oomAfter"] != state["oomBefore"]:
            raise RuntimeError("A new host OOM was recorded")
        state.update(isPassed=True, completed=time.time(), memoryAfter=_memory())
    except BaseException as error:
        state.update(isPassed=False, error=type(error).__name__ + ": " + str(error))
        signal.signal(signal.SIGTERM, signal.SIG_IGN)
        signal.signal(signal.SIGINT, signal.SIG_IGN)
        if child is not None and child.poll() is None:
            child.terminate()
            try:
                child.wait(10)
            except subprocess.TimeoutExpired:
                child.kill()
        subprocess.run(
            ["docker", "stop", "--time", "10", HELPER], capture_output=True, timeout=30
        )
        save()
        if is_applied:
            try:
                present = _run(
                    ["docker", "ps", "-a", "--format", "{{.Names}}"]
                ).splitlines()
                names = [
                    name for name in [*models.values(), API, OLD] if name in present
                ]
                _run(["docker", "stop", "--time", "60", *names])
                for name in FILES:
                    _root(f"cp {backup / name} {INFERENCE / name}")
                with (OUTPUT / "rollback.log").open("x") as log:
                    child = subprocess.Popen(
                        _start(), stdout=log, stderr=subprocess.STDOUT, text=True
                    )
                    _guard(child, "rollback", 2400)
                state.update(restored=time.time(), memoryRestored=_memory())
            except BaseException as restoration_error:
                state["restorationError"] = (
                    type(restoration_error).__name__ + ": " + str(restoration_error)
                )
        raise
    finally:
        save()
        fleet_lock.close()
        lock.close()
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
