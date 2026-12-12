"""Compare image order on two candidates and four working engines, then restore."""

from __future__ import annotations

import argparse
import fcntl
import hashlib
import json
import os
import shlex
import shutil
import signal
import subprocess
import sys
import threading
import time
import urllib.error
import urllib.request
from pathlib import Path
from typing import Any

from benchmark import _request
from runtime import IMAGE, ROOT, _memory, _root, _run, _state, _wait

INFERENCE = Path("/opt/doglyad/inference")
WEIGHTS = {
    "26b-hybrid": Path(
        "/opt/doglyad/evaluation/medgemma2-migration-20261207/nvfp4-experts-bf16-dense-vllm"
    ),
    "26b-nvfp4": Path(
        "/opt/doglyad/evaluation/medgemma2-migration-20261207/nvfp4-preserved"
    ),
}
MODELS = {
    "26b-hybrid": "google/medgemma-2-26B-A4B-it",
    "26b-nvfp4": "google/medgemma-2-26B-A4B-it",
    "e4b": "google/medgemma-2-E4B-it",
    "27b-nvfp4": "google/medgemma-27b-it",
    "hulu32": "ZJU-AI4H/Hulu-Med-32B",
    "hulu7": "ZJU-AI4H/Hulu-Med-7B",
}
MANAGED = {
    "e4b": "doglyad-dgx-vllm_medgemma_2_e4b-1",
    "27b-nvfp4": "doglyad-dgx-vllm_medgemma_27b-1",
    "hulu32": "doglyad-dgx-vllm_hulu_med_32b-1",
    "hulu7": "doglyad-dgx-vllm_hulu_med_7b-1",
}
FILES = [
    "profile.json",
    "docker-compose.yml",
    "config/server.json",
    "start.sh",
    "start.py",
    "host_profile.py",
    "compose_document.py",
]


def _sha(path: Path) -> str:
    try:
        with path.open("rb") as stream:
            return hashlib.file_digest(stream, "sha256").hexdigest()
    except PermissionError:
        return _root("sha256sum -- " + shlex.quote(str(path)), timeout=1800).split()[0]


def _oom() -> int:
    return int(
        next(
            line.split()[1]
            for line in Path("/proc/vmstat").read_text().splitlines()
            if line.startswith("oom_kill ")
        )
    )


def _interrupt(signum: int, frame: Any) -> None:
    raise InterruptedError(f"Signal {signum}")


def _command(slug: str, container: str) -> list[str]:
    return [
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
        f"type=bind,source={WEIGHTS[slug]},target=/model,readonly",
        "--mount",
        "type=volume,source=doglyad-dgx-huggingface,target=/root/.cache/huggingface,readonly",
        "-e",
        "HF_HUB_OFFLINE=1",
        "-e",
        "TRANSFORMERS_OFFLINE=1",
        IMAGE,
        "/model",
        "--served-model-name",
        MODELS[slug],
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
        str(8 * 1024**3),
        "--kv-cache-dtype",
        "auto",
        "--mm-processor-cache-gb",
        "0.5",
        "--limit-mm-per-prompt",
        json.dumps({"image": 6, "video": 0}),
        "--enable-prefix-caching",
        "--no-enable-log-requests",
        "--no-enable-log-outputs",
        "--structured-outputs-config",
        '{"backend":"xgrammar","disable_any_whitespace":true}',
        "--default-chat-template-kwargs",
        '{"enable_thinking":false}',
    ]


def _logs(container: str, path: Path) -> None:
    result = subprocess.run(
        ["docker", "logs", container], capture_output=True, text=True, timeout=60
    )
    path.write_text(result.stdout + result.stderr)


def _restore(output: Path) -> None:
    errors = []

    def start() -> None:
        try:
            result = _root("systemctl start doglyad-inference.service", timeout=7200)
            (output / "restoration.log").write_text(result)
        except BaseException as error:
            errors.append(error)

    thread = threading.Thread(target=start)
    thread.start()
    low_samples = 0
    with (output / "restoration-memory.jsonl").open("x") as stream:
        while thread.is_alive():
            memory = _memory()
            stream.write(json.dumps({"time": time.time(), "memory": memory}) + "\n")
            stream.flush()
            low_samples = low_samples + 1 if memory["MemAvailable"] < 8 * 1024**2 else 0
            if low_samples >= 3:
                _root("systemctl stop doglyad-inference.service", timeout=240)
                thread.join(240)
                raise MemoryError("Restoration reserve below 8 GiB for three samples")
            thread.join(1)
    if errors:
        raise errors[0]


def main() -> int:
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--attempt", type=int, default=1)
    args = parser.parse_args()
    locks = []
    for name in ["evaluation.lock", ".infrastructure-operation-lock"]:
        lock = (INFERENCE / name).open("a")
        fcntl.flock(lock, fcntl.LOCK_EX | fcntl.LOCK_NB)
        locks.append(lock)
    if (INFERENCE / ".infrastructure-update-lock").exists():
        raise RuntimeError("An infrastructure update lock exists")
    output = ROOT / f"run-{args.attempt:02d}"
    output.mkdir()
    profile = json.loads((INFERENCE / "profile.json").read_text())
    engines = [f"doglyad-dgx-{item['service']}-1" for item in profile["models"]]
    backend = "doglyad-dgx-backend_inference-1"
    if _run(["systemctl", "is-active", "doglyad-inference.service"]) != "active":
        raise RuntimeError("Managed service must be active")
    before = [_state(name) for name in [*engines, backend]]
    if not all(item["state"]["Running"] for item in before):
        raise RuntimeError("A managed container is not running")
    state: dict[str, Any] = {
        "started": time.time(),
        "oomBefore": _oom(),
        "memoryBefore": _memory(),
        "containersBefore": before,
        "models": [],
        "profileHashesBefore": {name: _sha(INFERENCE / name) for name in FILES},
        "sourceHashes": {path.name: _sha(path) for path in ROOT.glob("*.py")},
        "caseHashes": {path.name: _sha(path) for path in ROOT.glob("*-cases.json")},
    }

    def save() -> None:
        temporary = output / "runtime.tmp"
        temporary.write_text(json.dumps(state, indent=2) + "\n")
        temporary.replace(output / "runtime.json")

    save()
    executed = output / "executed-source"
    executed.mkdir()
    for path in ROOT.glob("*.py"):
        shutil.copyfile(path, executed / path.name)
    plan = json.loads((ROOT / "plan.json").read_text())
    if plan["caseHashes"] != state["caseHashes"]:
        raise ValueError("Frozen case checksum mismatch")
    if plan["datasetSha256"] != _sha(ROOT / "dataset.json"):
        raise ValueError("Frozen dataset checksum mismatch")
    for slug, name in MANAGED.items():
        model = next(
            item
            for item in profile["models"]
            if name == f"doglyad-dgx-{item['service']}-1"
        )
        if model["modelId"] != MODELS[slug]:
            raise ValueError("Managed model ID mismatch")
    for item in json.loads((ROOT / "dataset.json").read_text()):
        if _sha(ROOT / item["image"]) != item["sha256"]:
            raise ValueError("Image checksum mismatch")
    audit = json.loads((ROOT / "export-audit.json").read_text())
    if not all(
        audit[k]
        for k in [
            "isUnquantizedPreserved",
            "isQuantizationInventoryExpected",
            "isProcessorPreserved",
        ]
    ):
        raise ValueError("Export audit failed")
    hybrid_audit = json.loads((ROOT / "export-audit-hybrid-vllm.json").read_text())
    if not all(
        hybrid_audit[k]
        for k in [
            "isUnquantizedPreserved",
            "isQuantizationInventoryExpected",
            "isProcessorPreserved",
        ]
    ):
        raise ValueError("Hybrid export audit failed")
    for slug, directory in WEIGHTS.items():
        manifest_path = directory / "quantization-run.json"
        manifest = json.loads(manifest_path.read_text())
        for name, metadata in manifest["files"].items():
            path = directory / name
            if (
                path.stat().st_size != metadata["bytes"]
                or _sha(path) != metadata["sha256"]
            ):
                raise ValueError(f"Weight manifest mismatch: {slug}/{name}")
        shutil.copyfile(manifest_path, output / f"{slug}-weight-manifest.json")
    state["isWeightsVerified"] = True
    save()
    current = None
    created = []
    is_stopped = False
    signal.signal(signal.SIGTERM, _interrupt)
    signal.signal(signal.SIGINT, _interrupt)
    try:
        state["observersBefore"] = []
        for path in Path("/proc").glob("[0-9]*/cmdline"):
            try:
                values = path.read_bytes().decode().split("\0")
            except (OSError, UnicodeDecodeError):
                continue
            if (
                str(INFERENCE / "memory-observe.py") not in values
                or "--output" not in values
            ):
                continue
            observation = Path(values[values.index("--output") + 1])
            if (
                observation
                != INFERENCE / "diagnostics/memory-after-laterality-20261212-24h.jsonl"
            ):
                raise RuntimeError("Unexpected memory observer")
            pid = int(path.parent.name)
            os.kill(pid, signal.SIGTERM)
            for _ in range(50):
                if not path.exists() or not path.read_bytes():
                    break
                time.sleep(0.1)
            else:
                raise RuntimeError("Memory observer did not stop")
            shutil.copyfile(observation, output / "previous-idle-observation.jsonl")
            state["observersBefore"].append(
                {"pid": pid, "output": str(observation), "isStopped": True}
            )
        is_stopped = True
        _root("systemctl stop doglyad-inference.service", timeout=240)
        if any(_state(name)["state"]["Running"] for name in engines):
            raise RuntimeError("A managed engine remains running")
        save()
        for slug in plan["order"]:
            _root("sync; sysctl -w vm.drop_caches=3")
            current = MANAGED.get(slug, f"doglyad-image-order-20261212-{slug}")
            command = (
                ["docker", "start", current]
                if slug in MANAGED
                else _command(slug, current)
            )
            entry: dict[str, Any] = {
                "slug": slug,
                "model": MODELS[slug],
                "started": time.time(),
                "memoryStopped": _memory(),
                "dockerCommand": command,
            }
            state["models"].append(entry)
            save()
            _run(command)
            if slug not in MANAGED:
                created.append(current)
            url = _wait(current, time.monotonic() + 1800)
            entry.update(
                ready=time.time(),
                memoryReady=_memory(),
                containerBefore=_state(current),
            )
            save()
            print(json.dumps({"event": "model_ready", "slug": slug}), flush=True)
            for suite in plan["suites"]:
                case = json.loads((ROOT / f"{suite}-cases.json").read_text())[0]
                warmup = _request(case, url, MODELS[slug])
                (output / f"{slug}-{suite}-warmup.json").write_text(
                    json.dumps(warmup, ensure_ascii=False, indent=2) + "\n"
                )
                with (output / f"{slug}-{suite}.log").open("x") as progress:
                    subprocess.run(
                        [
                            sys.executable,
                            str(ROOT / "benchmark.py"),
                            "--url",
                            url,
                            "--model",
                            MODELS[slug],
                            "--cases",
                            str(ROOT / f"{suite}-cases.json"),
                            "--output",
                            str(output / f"{slug}-{suite}.jsonl"),
                        ],
                        stdout=progress,
                        stderr=subprocess.STDOUT,
                        check=True,
                        timeout=16000,
                    )
                print(
                    json.dumps(
                        {"event": "suite_complete", "slug": slug, "suite": suite}
                    ),
                    flush=True,
                )
            entry.update(
                completed=time.time(),
                memoryAfter=_memory(),
                containerAfter=_state(current),
            )
            _logs(current, output / f"{slug}-engine.log")
            _run(["docker", "stop", "--time", "60", current])
            current = None
            save()
    except BaseException as error:
        state["error"] = type(error).__name__ + ": " + str(error)
        save()
        raise
    finally:
        signal.signal(signal.SIGTERM, signal.SIG_IGN)
        signal.signal(signal.SIGINT, signal.SIG_IGN)
        try:
            if current is not None:
                subprocess.run(
                    ["docker", "stop", "--time", "60", current],
                    capture_output=True,
                    timeout=100,
                )
                _logs(current, output / "interrupted-engine.log")
            state["oomAfterTests"] = _oom()
            save()
            if is_stopped:
                print(json.dumps({"event": "restoring_working_stack"}), flush=True)
                _restore(output)
                after = [_state(name) for name in [*engines, backend]]
                for old, new in zip(before, after, strict=True):
                    if (
                        not new["state"]["Running"]
                        or old["image"] != new["image"]
                        or old["command"] != new["command"]
                    ):
                        raise RuntimeError("Restored container differs from original")
                for name in engines:
                    _wait(name, time.monotonic() + 180)
                state.update(
                    restored=time.time(),
                    memoryRestored=_memory(),
                    containersAfter=after,
                )
                state["profileHashesAfter"] = {
                    name: _sha(INFERENCE / name) for name in FILES
                }
                if state["profileHashesBefore"] != state["profileHashesAfter"]:
                    raise ValueError("Managed configuration changed")
                address = _run(["tailscale", "ip", "-4"])
                request = urllib.request.Request(
                    f"http://{address}:8100/v1/generation",
                    data=b"{}",
                    headers={"Content-Type": "application/json"},
                )
                for probe_attempt in range(30):
                    try:
                        with urllib.request.urlopen(request, timeout=3) as response:
                            state["unauthorizedStatus"] = response.status
                    except urllib.error.HTTPError as error:
                        state["unauthorizedStatus"] = error.code
                    except OSError:
                        state["unauthorizedStatus"] = None
                    if state["unauthorizedStatus"] == 401:
                        break
                    time.sleep(2)
                if state["unauthorizedStatus"] != 401:
                    raise ValueError("App Check negative probe failed")
                for name in created:
                    _run(["docker", "rm", name])
                observation = (
                    INFERENCE
                    / "diagnostics/memory-after-image-order-20261212-24h.jsonl"
                )
                if observation.exists():
                    raise FileExistsError(observation)
                signal.signal(signal.SIGTERM, _interrupt)
                signal.signal(signal.SIGINT, _interrupt)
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
                state["newIdleObservation"] = {
                    "pid": observer.pid,
                    "output": str(observation),
                }
                print(json.dumps({"event": "working_stack_restored"}), flush=True)
            state["oomAfterRestoration"] = _oom()
        except BaseException as error:
            state["restorationError"] = type(error).__name__ + ": " + str(error)
            raise
        finally:
            save()
            for lock in locks:
                lock.close()
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
