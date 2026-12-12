"""Run isolated quantization with memory protection and managed-stack restoration."""

from __future__ import annotations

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

from runtime import ROOT, _memory, _root, _run, _state, _wait

INFERENCE = Path("/opt/doglyad/inference")
QUANTIZER = "sha256:686299ea9e5d26204dc7b0f34f056cf3ee1a2245a892cfb4b9e8ef500e6b1308"
CONTAINER = "doglyad-medgemma2-26b-quantization"
OBSERVATION = (
    INFERENCE
    / "diagnostics/memory-20261207-after-ultrasound-classification-verified-24h.jsonl"
)
NEW_OBSERVATION = (
    INFERENCE / "diagnostics/memory-20261207-after-medgemma2-quantization-24h.jsonl"
)
SNAPSHOT = "/root/.cache/huggingface/hub/models--google--medgemma-2-26B-A4B-it/snapshots/7b3cfd24a9016d61812993108993b225c840f38e"
ENGINES = [
    "doglyad-dgx-vllm_medgemma_27b-1",
    "doglyad-dgx-vllm_hulu_med_32b-1",
    "doglyad-dgx-vllm_hulu_med_7b-1",
    "doglyad-dgx-vllm_medgemma_4b-1",
]


def _sha(path: Path) -> str:
    with path.open("rb") as stream:
        return hashlib.file_digest(stream, "sha256").hexdigest()


def _save(state: dict[str, Any]) -> None:
    path = ROOT / "quantization-runtime.tmp"
    path.write_text(json.dumps(state, indent=2) + "\n")
    path.replace(ROOT / "quantization-runtime.json")


def _oom_count() -> int:
    return int(
        dict(line.split() for line in Path("/proc/vmstat").read_text().splitlines())[
            "oom_kill"
        ]
    )


def _interrupt(signum: int, frame: Any) -> None:
    raise InterruptedError(f"Received signal {signum}")


def main() -> int:
    lock = (INFERENCE / "evaluation.lock").open("a")
    fcntl.flock(lock, fcntl.LOCK_EX | fcntl.LOCK_NB)
    if (INFERENCE / ".infrastructure-update-lock").exists():
        raise RuntimeError("Infrastructure update is active")
    if (ROOT / "quantization-runtime.json").exists() or NEW_OBSERVATION.exists():
        raise FileExistsError("Use a new run directory and observation path")
    if _run(["systemctl", "is-active", "doglyad-inference.service"]) != "active":
        raise RuntimeError("Working stack must be active")
    source = json.loads((ROOT / "calibration-source.json").read_text())
    if _sha(ROOT / "calibration.json") != source["calibrationSha256"]:
        raise ValueError("Calibration checksum mismatch")
    state: dict[str, Any] = {
        "started": time.time(),
        "memoryBefore": _memory(),
        "oomBefore": _oom_count(),
        "profileHashesBefore": {
            str(p): _sha(p)
            for p in [INFERENCE / "profile.json", INFERENCE / "config/server.json"]
        },
        "sourceHashes": {p.name: _sha(p) for p in ROOT.glob("*.py")},
        "enginesBefore": [_state(name) for name in ENGINES],
        "quantizerImage": QUANTIZER,
        "calibration": source,
    }
    _save(state)
    signal.signal(signal.SIGTERM, _interrupt)
    signal.signal(signal.SIGINT, _interrupt)
    is_created = False
    try:
        for path in Path("/proc").glob("[0-9]*/cmdline"):
            try:
                command = path.read_bytes()
            except OSError:
                continue
            if b"memory-observe.py" in command and str(OBSERVATION).encode() in command:
                pid = int(path.parent.name)
                os.kill(pid, signal.SIGTERM)
                state["interruptedObserver"] = {
                    "pid": pid,
                    "time": time.time(),
                    "output": str(OBSERVATION),
                }
        if OBSERVATION.exists():
            shutil.copyfile(OBSERVATION, ROOT / "idle-before.jsonl")
        _root("systemctl stop doglyad-inference.service")
        _root("sync; sysctl -w vm.drop_caches=3")
        state["memoryStopped"] = _memory()
        command = [
            "docker",
            "run",
            "--detach",
            "--name",
            CONTAINER,
            "--restart",
            "no",
            "--network",
            "none",
            "--gpus",
            "device=0",
            "--shm-size",
            "2g",
            "--memory",
            "104g",
            "--memory-swap",
            "104g",
            "--cpus",
            "8",
            "--mount",
            "type=volume,source=doglyad-dgx-huggingface,target=/root/.cache/huggingface,readonly",
            "--mount",
            f"type=bind,source={ROOT},target=/study",
            "-e",
            "HF_HUB_OFFLINE=1",
            "-e",
            "TRANSFORMERS_OFFLINE=1",
            "-e",
            "PYTHONUNBUFFERED=1",
            "--entrypoint",
            "python3",
            QUANTIZER,
            "/study/quantize.py",
            "--model",
            SNAPSHOT,
            "--calibration",
            "/study/calibration.json",
            "--output",
            "/study/nvfp4-raw",
            "--offload",
            "/study/offload",
        ]
        state["dockerCommand"] = command
        _run(command)
        is_created = True
        _save(state)
        print(json.dumps({"event": "quantization_started"}), flush=True)
        deadline = time.monotonic() + 18000
        low_samples = 0
        with (ROOT / "quantization-memory.jsonl").open("x") as output:
            while time.monotonic() < deadline:
                memory = _memory()
                output.write(json.dumps({"time": time.time(), "memory": memory}) + "\n")
                output.flush()
                low_samples = (
                    low_samples + 1 if memory["MemAvailable"] < 8 * 1024**2 else 0
                )
                if low_samples >= 3:
                    raise MemoryError(
                        "Available host RAM below 8 GiB for three samples"
                    )
                current = _state(CONTAINER)
                if not current["state"]["Running"]:
                    state["quantizerFinal"] = current
                    if current["state"]["ExitCode"] != 0:
                        raise RuntimeError(
                            f"Quantizer exit {current['state']['ExitCode']}"
                        )
                    if not (ROOT / "nvfp4-raw/quantization-run.json").is_file():
                        raise RuntimeError("Missing completed export manifest")
                    state["quantized"] = time.time()
                    break
                time.sleep(3)
            else:
                raise TimeoutError("Quantization exceeded five hours")
    except BaseException as error:
        state["error"] = type(error).__name__ + ": " + str(error)
        raise
    finally:
        signal.signal(signal.SIGTERM, signal.SIG_IGN)
        signal.signal(signal.SIGINT, signal.SIG_IGN)
        try:
            if is_created:
                _run(["docker", "stop", "--time", "30", CONTAINER], timeout=100)
                logs = subprocess.run(
                    ["docker", "logs", CONTAINER],
                    capture_output=True,
                    text=True,
                    timeout=60,
                )
                (ROOT / "quantizer.log").write_text(logs.stdout + logs.stderr)
                state["quantizerFinal"] = _state(CONTAINER)
                _run(["docker", "rm", CONTAINER])
            state["oomAfter"] = _oom_count()
            _save(state)
            print(json.dumps({"event": "restoring_working_stack"}), flush=True)
            _root("systemctl start doglyad-inference.service", timeout=3600)
            for name in ENGINES:
                _wait(name, time.monotonic() + 60)
            state.update(
                restored=time.time(),
                memoryRestored=_memory(),
                enginesAfter=[_state(name) for name in ENGINES],
            )
            state["profileHashesAfter"] = {
                p: _sha(Path(p)) for p in state["profileHashesBefore"]
            }
            if state["profileHashesAfter"] != state["profileHashesBefore"]:
                raise RuntimeError("Working profile changed during quantization")
            signal.signal(signal.SIGTERM, _interrupt)
            signal.signal(signal.SIGINT, _interrupt)
            with (ROOT / "new-observer.log").open("x") as output:
                process = subprocess.Popen(
                    [
                        sys.executable,
                        str(INFERENCE / "memory-observe.py"),
                        "--output",
                        str(NEW_OBSERVATION),
                        "--duration",
                        "86400",
                        "--interval",
                        "60",
                    ],
                    stdin=subprocess.DEVNULL,
                    stdout=output,
                    stderr=subprocess.STDOUT,
                    start_new_session=True,
                )
            state["newIdleObservation"] = {
                "pid": process.pid,
                "output": str(NEW_OBSERVATION),
                "started": time.time(),
            }
            print(json.dumps({"event": "working_stack_restored"}), flush=True)
        except BaseException as error:
            state["restorationError"] = type(error).__name__ + ": " + str(error)
            raise
        finally:
            _save(state)
            lock.close()
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
