"""Test E4B beside the three retained engines, then restore the original 4B."""

from __future__ import annotations

import argparse
import fcntl
import hashlib
import json
import os
import shutil
import signal
import subprocess
import sys
import time
from pathlib import Path
from typing import Any

from runtime import IMAGE, ROOT, _memory, _root, _run, _state, _wait

INFERENCE = Path("/opt/doglyad/inference")
OLD = "doglyad-dgx-vllm_medgemma_4b-1"
API = "doglyad-dgx-backend_inference-1"
CANDIDATE = "doglyad-e4b-rollout-preflight"
COMPANIONS = {
    "google/medgemma-27b-it": "doglyad-dgx-vllm_medgemma_27b-1",
    "ZJU-AI4H/Hulu-Med-32B": "doglyad-dgx-vllm_hulu_med_32b-1",
    "ZJU-AI4H/Hulu-Med-7B": "doglyad-dgx-vllm_hulu_med_7b-1",
}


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


def main() -> int:
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--attempt", type=int, default=2)
    parser.add_argument(
        "--reorder-start", dest="is_reordered_start", action="store_true"
    )
    args = parser.parse_args()
    output = ROOT / f"preflight-{args.attempt:02d}"
    output.mkdir()
    lock = (INFERENCE / "evaluation.lock").open("a")
    fcntl.flock(lock, fcntl.LOCK_EX | fcntl.LOCK_NB)
    fleet_lock = (INFERENCE / ".infrastructure-operation-lock").open("a")
    fcntl.flock(fleet_lock, fcntl.LOCK_EX | fcntl.LOCK_NB)
    if (INFERENCE / ".infrastructure-update-lock").exists():
        raise RuntimeError("An infrastructure release lock exists")
    containers = [*COMPANIONS.values(), OLD, API]
    before = {name: _state(name) for name in containers}
    if not all(item["state"]["Running"] for item in before.values()):
        raise RuntimeError("The original stack is not running")
    state: dict[str, Any] = {
        "started": time.time(),
        "memoryBefore": _memory(),
        "isReorderedStart": args.is_reordered_start,
        "oomBefore": _oom(),
        "containersBefore": before,
        "sourceHashes": {
            p.name: hashlib.sha256(p.read_bytes()).hexdigest()
            for p in ROOT.glob("*.py")
        },
    }

    def save() -> None:
        temporary = output / "runtime.tmp"
        temporary.write_text(json.dumps(state, indent=2) + "\n")
        temporary.replace(output / "runtime.json")

    child: subprocess.Popen[str] | None = None
    is_candidate_created = False
    signal.signal(signal.SIGTERM, _interrupt)
    signal.signal(signal.SIGINT, _interrupt)
    try:
        for path in Path("/proc").glob("[0-9]*/cmdline"):
            try:
                command = path.read_bytes()
            except OSError:
                continue
            if b"memory-observe.py" in command and (
                b"after-medgemma2-" in command or b"after-e4b-" in command
            ):
                parts = command.decode().split("\0")
                source = Path(parts[parts.index("--output") + 1])
                os.kill(int(path.parent.name), signal.SIGTERM)
                if source.is_file():
                    shutil.copyfile(source, output / source.name)
        _run(
            [
                "docker",
                "stop",
                "--time",
                "60",
                API,
                OLD,
                *(
                    [COMPANIONS["google/medgemma-27b-it"]]
                    if args.is_reordered_start
                    else []
                ),
            ]
        )
        _root("sync; sysctl -w vm.drop_caches=3")
        document = json.loads((ROOT / "candidate-compose.json").read_text())
        command = document["services"]["vllm_medgemma_2_e4b"]["command"]
        state["candidateCommand"] = command
        save()
        _run(
            [
                "docker",
                "run",
                "--detach",
                "--name",
                CANDIDATE,
                "--restart",
                "no",
                "--gpus",
                "device=0",
                "--shm-size",
                "8g",
                "--network",
                "doglyad-dgx_default",
                "--mount",
                "type=volume,source=doglyad-dgx-huggingface,target=/root/.cache/huggingface,readonly",
                "-e",
                "HF_HUB_OFFLINE=1",
                "-e",
                "TRANSFORMERS_OFFLINE=1",
                IMAGE,
                *command,
            ]
        )
        is_candidate_created = True
        url = _wait(CANDIDATE, time.monotonic() + 1800)
        state.update(ready=time.time(), memoryReady=_memory())
        if args.is_reordered_start:
            _root("sync; sysctl -w vm.drop_caches=3")
            retained = COMPANIONS["google/medgemma-27b-it"]
            _run(["docker", "start", retained])
            _wait(retained, time.monotonic() + 1800)
            state["allModelsReady"] = time.time()
            state["memoryAllReady"] = _memory()
        routes = {"google/medgemma-2-E4B-it": url}
        for model, name in COMPANIONS.items():
            item = json.loads(_run(["docker", "inspect", name]))[0]
            address = item["NetworkSettings"]["Networks"]["doglyad-dgx_default"][
                "IPAddress"
            ]
            routes[model] = f"http://{address}:8000"
        (output / "routes.json").write_text(json.dumps(routes, indent=2) + "\n")
        save()
        with (output / "stress.log").open("x") as log:
            child = subprocess.Popen(
                [
                    sys.executable,
                    str(ROOT / "stress.py"),
                    "--routes",
                    str(output / "routes.json"),
                    "--output",
                    str(output / "responses.jsonl"),
                ],
                stdout=log,
                stderr=subprocess.STDOUT,
                text=True,
            )
            deadline = time.monotonic() + 2400
            low_samples = 0
            with (output / "memory.jsonl").open("x") as stream:
                while child.poll() is None:
                    memory = _memory()
                    stream.write(
                        json.dumps({"time": time.time(), "memory": memory}) + "\n"
                    )
                    stream.flush()
                    low_samples = (
                        low_samples + 1 if memory["MemAvailable"] < 8 * 1024**2 else 0
                    )
                    if low_samples >= 3:
                        raise MemoryError("Available RAM below 8 GiB for three samples")
                    if time.monotonic() > deadline:
                        raise TimeoutError("Load test exceeded forty minutes")
                    time.sleep(1)
                if child.returncode:
                    raise RuntimeError(f"Load test exited with {child.returncode}")
                state["loadCompleted"] = time.time()
                save()
                for _ in range(60):
                    memory = _memory()
                    stream.write(
                        json.dumps(
                            {"time": time.time(), "memory": memory, "phase": "idle"}
                        )
                        + "\n"
                    )
                    stream.flush()
                    if memory["MemAvailable"] < 8 * 1024**2:
                        raise MemoryError("Idle reserve below 8 GiB")
                    time.sleep(5)
        state["candidateAfter"] = _state(CANDIDATE)
        state["companionsAfter"] = {name: _state(name) for name in COMPANIONS.values()}
        state["oomAfter"] = _oom()
        if state["oomAfter"] != state["oomBefore"]:
            raise RuntimeError("A new host OOM was recorded")
        for name, item in state["companionsAfter"].items():
            is_intended_restart = (
                args.is_reordered_start and name == COMPANIONS["google/medgemma-27b-it"]
            )
            if (
                item["restarts"] != before[name]["restarts"]
                or item["image"] != before[name]["image"]
                or item["command"] != before[name]["command"]
            ):
                raise RuntimeError(
                    "A retained engine changed or restarted unexpectedly"
                )
            if (
                not is_intended_restart
                and item["state"]["StartedAt"] != before[name]["state"]["StartedAt"]
            ):
                raise RuntimeError("An unrelated retained engine restarted")
        state["isPassed"] = True
    except BaseException as error:
        state["error"] = type(error).__name__ + ": " + str(error)
        state["isPassed"] = False
        raise
    finally:
        signal.signal(signal.SIGTERM, signal.SIG_IGN)
        signal.signal(signal.SIGINT, signal.SIG_IGN)
        if child is not None and child.poll() is None:
            child.terminate()
            try:
                child.wait(10)
            except subprocess.TimeoutExpired:
                child.kill()
                child.wait(10)
        try:
            if is_candidate_created:
                logs = subprocess.run(
                    ["docker", "logs", CANDIDATE],
                    capture_output=True,
                    text=True,
                    timeout=30,
                )
                (output / "engine.log").write_text(logs.stdout + logs.stderr)
                _run(["docker", "stop", "--time", "30", CANDIDATE])
                _run(["docker", "rm", CANDIDATE])
            _root("sync; sysctl -w vm.drop_caches=3")
            retained = COMPANIONS["google/medgemma-27b-it"]
            if not _state(retained)["state"]["Running"]:
                _run(["docker", "start", retained])
                _wait(retained, time.monotonic() + 1800)
            _run(["docker", "start", OLD])
            _wait(OLD, time.monotonic() + 1800)
            _run(["docker", "start", API])
            state.update(
                restored=time.time(),
                memoryRestored=_memory(),
                containersRestored={name: _state(name) for name in containers},
            )
            observation = (
                INFERENCE
                / f"diagnostics/memory-20261207-after-e4b-preflight-{args.attempt:02d}-24h.jsonl"
            )
            if observation.exists():
                raise FileExistsError(observation)
            with (output / "observer.log").open("x") as log:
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
                    stdout=log,
                    stderr=subprocess.STDOUT,
                    start_new_session=True,
                )
            state["observer"] = {"pid": observer.pid, "output": str(observation)}
        except BaseException as error:
            state["restorationError"] = type(error).__name__ + ": " + str(error)
            raise
        finally:
            save()
            fleet_lock.close()
            lock.close()
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
