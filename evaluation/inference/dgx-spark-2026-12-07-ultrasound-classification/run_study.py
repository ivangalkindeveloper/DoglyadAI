"""Evaluate four engines sequentially and restore the managed DGX services."""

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

from runtime import IMAGE, ROOT, _memory, _root, _run, _state, _wait

INFERENCE = Path("/opt/doglyad/inference")
OBSERVATION = INFERENCE / "diagnostics/memory-20261207-after-ultrasound-24h.jsonl"
NEW_OBSERVATION = (
    INFERENCE / "diagnostics/memory-20261207-after-ultrasound-classification-24h.jsonl"
)
MODELS = [
    ("4b", "google/medgemma-4b-it", "doglyad-dgx-vllm_medgemma_4b-1"),
    ("27b", "google/medgemma-27b-it", "doglyad-dgx-vllm_medgemma_27b-1"),
    ("e4b-ngram", "google/medgemma-2-E4B-it", "doglyad-ultrasound-class-e4b-ngram"),
    ("26b", "google/medgemma-2-26B-A4B-it", "doglyad-ultrasound-class-26b"),
]
SNAPSHOTS = {
    "google/medgemma-2-E4B-it": "394ee9f08c07a240872abc64a7b63e0bb8cbc13b",
    "google/medgemma-2-26B-A4B-it": "7b3cfd24a9016d61812993108993b225c840f38e",
}


def _sha(path: Path) -> str:
    return hashlib.sha256(path.read_bytes()).hexdigest()


def _oom_count() -> int:
    return int(
        dict(line.split() for line in Path("/proc/vmstat").read_text().splitlines())[
            "oom_kill"
        ]
    )


def _save(value: dict[str, Any]) -> None:
    temporary = ROOT / "runtime.tmp"
    temporary.write_text(json.dumps(value, indent=2) + "\n")
    temporary.replace(ROOT / "runtime.json")


def _candidate(slug: str, model: str, container: str) -> list[str]:
    limits = {"image": 6, "video": 0}
    if slug == "e4b-ngram":
        limits["audio"] = 0
    snapshot = (
        "/root/.cache/huggingface/hub/models--"
        + model.replace("/", "--")
        + "/snapshots/"
        + SNAPSHOTS[model]
    )
    command = [
        "docker",
        "run",
        "--detach",
        "--name",
        container,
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
        snapshot,
        "--served-model-name",
        model,
        "--host",
        "0.0.0.0",
        "--port",
        "8000",
        "--dtype",
        "bfloat16",
        "--max-model-len",
        "16384",
        "--max-num-seqs",
        "2",
        "--max-num-batched-tokens",
        "2048",
        "--gpu-memory-utilization",
        "0.8",
        "--tensor-parallel-size",
        "1",
        "--kv-cache-memory-bytes",
        "4294967296",
        "--mm-processor-cache-gb",
        "0.5",
        "--limit-mm-per-prompt",
        json.dumps(limits),
        "--enable-prefix-caching",
        "--no-enable-log-requests",
        "--no-enable-log-outputs",
        "--structured-outputs-config",
        '{"backend":"xgrammar","disable_any_whitespace":true}',
    ]
    if slug == "e4b-ngram":
        command.extend(
            [
                "--speculative-config",
                '{"method":"ngram","num_speculative_tokens":8,"prompt_lookup_min":2,"prompt_lookup_max":5}',
            ]
        )
    return command


def _interrupt_observer(study: dict[str, Any]) -> None:
    for path in Path("/proc").glob("[0-9]*/cmdline"):
        try:
            command = path.read_bytes()
        except (OSError, PermissionError):
            continue
        if b"memory-observe.py" in command and str(OBSERVATION).encode() in command:
            pid = int(path.parent.name)
            os.kill(pid, signal.SIGTERM)
            study["interruptedIdleObservation"] = {
                "pid": pid,
                "time": time.time(),
                "reason": "User requested real ultrasound model comparison",
            }
            time.sleep(1)
    if OBSERVATION.exists():
        shutil.copyfile(OBSERVATION, ROOT / "idle-before.jsonl")
        study["idleBeforeSha256"] = _sha(ROOT / "idle-before.jsonl")


def main() -> int:
    lock = (INFERENCE / "evaluation.lock").open("a")
    fcntl.flock(lock, fcntl.LOCK_EX | fcntl.LOCK_NB)
    if (ROOT / "runtime.json").exists() or NEW_OBSERVATION.exists():
        raise FileExistsError("This study or its new observer already exists")
    provenance = json.loads((ROOT / "provenance.json").read_text())
    if _sha(ROOT / "cases.json") != provenance["casesSha256"]:
        raise ValueError("Frozen cases changed")
    for item in json.loads((ROOT / "dataset.json").read_text()):
        if _sha(ROOT / item["image"]) != item["sha256"]:
            raise ValueError("Image checksum mismatch")
    if _run(["systemctl", "is-active", "doglyad-inference.service"]) != "active":
        raise RuntimeError("Managed service must be active before the study")
    profile_hashes = {
        str(path): _sha(path)
        for path in [INFERENCE / "profile.json", INFERENCE / "config/server.json"]
    }
    study: dict[str, Any] = {
        "started": time.time(),
        "memoryBefore": _memory(),
        "oomBefore": _oom_count(),
        "profileHashesBefore": profile_hashes,
        "models": [],
        "caseCount": provenance["caseCount"],
        "casesSha256": provenance["casesSha256"],
        "vllmImage": IMAGE,
    }
    _save(study)
    current: str | None = None
    created: list[str] = []
    try:
        _interrupt_observer(study)
        _root("systemctl stop doglyad-inference.service")
        _save(study)
        for slug, model, container in MODELS:
            _root("sync; sysctl -w vm.drop_caches=3")
            entry: dict[str, Any] = {
                "slug": slug,
                "model": model,
                "started": time.time(),
                "memoryStopped": _memory(),
            }
            study["models"].append(entry)
            _save(study)
            started = time.monotonic()
            current = container
            if model in SNAPSHOTS:
                command = _candidate(slug, model, container)
                entry["dockerCommand"] = command
                _run(command)
                created.append(container)
            else:
                _run(["docker", "start", container])
            url = _wait(container, time.monotonic() + 1800)
            entry.update(
                startupSeconds=time.monotonic() - started,
                memoryReady=_memory(),
                containerBefore=_state(container),
            )
            _save(study)
            print(json.dumps({"event": "model_ready", "model": model}), flush=True)
            with (ROOT / f"{slug}-progress.log").open("x") as progress:
                subprocess.run(
                    [
                        sys.executable,
                        str(ROOT / "benchmark.py"),
                        "--url",
                        url,
                        "--model",
                        model,
                        "--cases",
                        str(ROOT / "cases.json"),
                        "--image-root",
                        str(ROOT),
                        "--output",
                        str(ROOT / f"{slug}.jsonl"),
                    ],
                    stdout=progress,
                    stderr=subprocess.STDOUT,
                    check=True,
                    timeout=16000,
                )
            entry.update(
                containerAfter=_state(container),
                memoryAfter=_memory(),
                completed=time.time(),
            )
            if container in created:
                logs = subprocess.run(
                    ["docker", "logs", container],
                    capture_output=True,
                    text=True,
                    timeout=30,
                )
                (ROOT / f"{slug}-startup.log").write_text(logs.stdout + logs.stderr)
            _run(["docker", "stop", "--time", "60", container])
            current = None
            _save(study)
            print(json.dumps({"event": "model_complete", "model": model}), flush=True)
    except BaseException as error:
        study["error"] = type(error).__name__ + ": " + str(error)
        raise
    finally:
        try:
            if current is not None:
                subprocess.run(
                    ["docker", "stop", "--time", "60", current],
                    capture_output=True,
                    timeout=100,
                )
            study["oomAfter"] = _oom_count()
            _save(study)
            _root("systemctl start doglyad-inference.service", timeout=3600)
            study.update(restored=time.time(), memoryRestored=_memory())
            study["profileHashesAfter"] = {
                path: _sha(Path(path)) for path in profile_hashes
            }
            for container in created:
                _run(["docker", "rm", container])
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
            study["newIdleObservation"] = {
                "pid": process.pid,
                "output": str(NEW_OBSERVATION),
                "started": time.time(),
                "duration": 86400,
            }
            print(json.dumps({"event": "working_stack_restored"}), flush=True)
        except BaseException as error:
            study["restorationError"] = type(error).__name__ + ": " + str(error)
            raise
        finally:
            _save(study)
            lock.close()
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
