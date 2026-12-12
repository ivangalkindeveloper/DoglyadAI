"""Compare calibrated and original models, restoring the working services afterward."""

from __future__ import annotations

import argparse
import fcntl
import json
import os
import shutil
import signal
import subprocess
import sys
import time
from pathlib import Path
from typing import Any

from run_quantization import ENGINES, INFERENCE, SNAPSHOT, _interrupt, _oom_count, _sha
from runtime import IMAGE, ROOT, _memory, _root, _run, _state, _wait


def _candidate(slug: str, container: str, quantized_directory: Path) -> list[str]:
    is_small = slug == "e4b"
    model = "google/medgemma-2-E4B-it" if is_small else "google/medgemma-2-26B-A4B-it"
    source = (
        SNAPSHOT
        if not is_small
        else "/root/.cache/huggingface/hub/models--google--medgemma-2-E4B-it/snapshots/394ee9f08c07a240872abc64a7b63e0bb8cbc13b"
    )
    mounts = [
        "--mount",
        "type=volume,source=doglyad-dgx-huggingface,target=/root/.cache/huggingface,readonly",
    ]
    if slug in {"26b-nvfp4", "26b-hybrid"}:
        source = "/model"
        mounts += [
            "--mount",
            f"type=bind,source={quantized_directory},target=/model,readonly",
        ]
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
        *mounts,
        "-e",
        "HF_HUB_OFFLINE=1",
        "-e",
        "TRANSFORMERS_OFFLINE=1",
        IMAGE,
        source,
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
        str((2 if is_small else 4) * 1024**3),
        "--mm-processor-cache-gb",
        "0.5",
        "--limit-mm-per-prompt",
        json.dumps({"image": 6, "video": 0, **({"audio": 0} if is_small else {})}),
        "--enable-prefix-caching",
        "--no-enable-log-requests",
        "--no-enable-log-outputs",
        "--structured-outputs-config",
        '{"backend":"xgrammar","disable_any_whitespace":true}',
        "--default-chat-template-kwargs",
        '{"enable_thinking":false}',
    ]
    if is_small:
        command += [
            "--speculative-config",
            '{"method":"ngram","num_speculative_tokens":8,"prompt_lookup_min":2,"prompt_lookup_max":5}',
        ]
    return command


def main() -> int:
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--attempt", type=int, default=1)
    parser.add_argument(
        "--models",
        nargs="+",
        choices=["26b-nvfp4", "26b-hybrid", "26b-bf16", "4b", "27b", "e4b"],
        default=["26b-nvfp4", "26b-bf16", "4b", "27b", "e4b"],
    )
    parser.add_argument(
        "--quantized-directory", type=Path, default=ROOT / "nvfp4-preserved"
    )
    parser.add_argument("--export-audit", type=Path, default=ROOT / "export-audit.json")
    args = parser.parse_args()
    output = ROOT / f"quality-{args.attempt:02d}"
    output.mkdir()
    lock = (INFERENCE / "evaluation.lock").open("a")
    fcntl.flock(lock, fcntl.LOCK_EX | fcntl.LOCK_NB)
    audit = json.loads(args.export_audit.read_text())
    if (
        not audit["isUnquantizedPreserved"]
        or not audit["isQuantizationInventoryExpected"]
        or not audit["isProcessorPreserved"]
    ):
        raise ValueError("Export audit has not passed")
    if "26b-hybrid" in args.models and not audit.get("parentComparison", {}).get(
        "isExact"
    ):
        raise ValueError("Hybrid expert preservation audit has not passed")
    if _run(["systemctl", "is-active", "doglyad-inference.service"]) != "active":
        raise RuntimeError("Working stack must be active before quality tests")
    for item in json.loads((ROOT / "dataset.json").read_text()):
        if _sha(ROOT / item["image"]) != item["sha256"]:
            raise ValueError("Ultrasound image checksum mismatch")
    provenance = json.loads((ROOT / "report-provenance.json").read_text())
    if _sha(ROOT / "report-cases.json") != provenance["casesSha256"]:
        raise ValueError("Frozen report cases changed")
    state: dict[str, Any] = {
        "started": time.time(),
        "oomBefore": _oom_count(),
        "memoryBefore": _memory(),
        "models": [],
        "arguments": {
            key: str(value) if isinstance(value, Path) else value
            for key, value in vars(args).items()
        },
        "exportAuditSha256": _sha(args.export_audit),
        "sourceHashes": {path.name: _sha(path) for path in ROOT.glob("*.py")},
        "caseHashes": {path.name: _sha(path) for path in ROOT.glob("*-cases.json")},
        "profileHashesBefore": {
            str(path): _sha(path)
            for path in [INFERENCE / "profile.json", INFERENCE / "config/server.json"]
        },
    }

    def save() -> None:
        temporary = output / "runtime.tmp"
        temporary.write_text(json.dumps(state, indent=2) + "\n")
        temporary.replace(output / "runtime.json")

    current: str | None = None
    created = []
    observation = (
        INFERENCE
        / f"diagnostics/memory-20261207-after-medgemma2-quality-{args.attempt:02d}-24h.jsonl"
    )
    if observation.exists():
        raise FileExistsError(observation)
    signal.signal(signal.SIGTERM, _interrupt)
    signal.signal(signal.SIGINT, _interrupt)
    try:
        for path in Path("/proc").glob("[0-9]*/cmdline"):
            try:
                command = path.read_bytes()
            except OSError:
                continue
            if b"memory-observe.py" in command and b"after-medgemma2-" in command:
                values = command.decode().split("\0")
                source = Path(values[values.index("--output") + 1])
                os.kill(int(path.parent.name), signal.SIGTERM)
                if source.is_file():
                    shutil.copyfile(source, output / source.name)
        _root("systemctl stop doglyad-inference.service")
        save()
        for slug in args.models:
            _root("sync; sysctl -w vm.drop_caches=3")
            container = f"doglyad-migration-{args.attempt}-{slug}"
            model = "google/medgemma-2-26B-A4B-it"
            if slug == "4b":
                container, model = ENGINES[3], "google/medgemma-4b-it"
            elif slug == "27b":
                container, model = ENGINES[0], "google/medgemma-27b-it"
            elif slug == "e4b":
                model = "google/medgemma-2-E4B-it"
            current = container
            entry: dict[str, Any] = {
                "slug": slug,
                "model": model,
                "started": time.time(),
                "memoryStopped": _memory(),
            }
            state["models"].append(entry)
            save()
            if container in ENGINES:
                _run(["docker", "start", container])
            else:
                command = _candidate(slug, container, args.quantized_directory)
                entry["dockerCommand"] = command
                _run(command)
                created.append(container)
            url = _wait(container, time.monotonic() + 1800)
            entry.update(
                ready=time.time(),
                memoryReady=_memory(),
                containerBefore=_state(container),
            )
            save()
            print(json.dumps({"event": "model_ready", "slug": slug}), flush=True)
            suites = ["report"]
            if slug in {"26b-nvfp4", "26b-hybrid"}:
                suites += ["synthetic", "classification"]
            if slug == "e4b":
                suites += ["synthetic"]
            for suite in suites:
                with (output / f"{slug}-{suite}.log").open("x") as progress:
                    subprocess.run(
                        [
                            sys.executable,
                            str(ROOT / "benchmark.py"),
                            "--url",
                            url,
                            "--model",
                            model,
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
                if suite == "synthetic" and "classification" in suites:
                    entry["isAwaitingProtocolReview"] = True
                    save()
                    decision_path = output / "protocol-review-decision.json"
                    deadline = time.monotonic() + 1800
                    while not decision_path.exists() and time.monotonic() < deadline:
                        time.sleep(2)
                    if not decision_path.exists():
                        raise TimeoutError(
                            "Protocol quality review did not finish in thirty minutes"
                        )
                    decision = json.loads(decision_path.read_text())
                    for reviewed_suite in ["report", "synthetic"]:
                        if decision[f"{reviewed_suite}Sha256"] != _sha(
                            output / f"{slug}-{reviewed_suite}.jsonl"
                        ):
                            raise ValueError(
                                "Protocol review hashes differ from the actual responses"
                            )
                    entry["isAwaitingProtocolReview"] = False
                    entry["protocolReview"] = decision
                    save()
                    if not decision["isApprovedForClassification"]:
                        entry["skippedSuites"] = ["classification"]
                        print(
                            json.dumps(
                                {"event": "protocol_quality_rejected", "slug": slug}
                            ),
                            flush=True,
                        )
                        break
            entry.update(
                completed=time.time(),
                memoryAfter=_memory(),
                containerAfter=_state(container),
            )
            logs = subprocess.run(
                ["docker", "logs", container],
                capture_output=True,
                text=True,
                timeout=60,
            )
            (output / f"{slug}-startup.log").write_text(logs.stdout + logs.stderr)
            _run(["docker", "stop", "--time", "60", container])
            current = None
            save()
    except BaseException as error:
        state["error"] = type(error).__name__ + ": " + str(error)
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
                logs = subprocess.run(
                    ["docker", "logs", current],
                    capture_output=True,
                    text=True,
                    timeout=60,
                )
                (output / "interrupted-engine.log").write_text(
                    logs.stdout + logs.stderr
                )
            state["oomAfter"] = _oom_count()
            save()
            print(json.dumps({"event": "restoring_working_stack"}), flush=True)
            _root("systemctl start doglyad-inference.service", timeout=3600)
            state.update(
                restored=time.time(),
                memoryRestored=_memory(),
                enginesAfter=[_state(name) for name in ENGINES],
            )
            state["profileHashesAfter"] = {
                path: _sha(Path(path)) for path in state["profileHashesBefore"]
            }
            for container in created:
                _run(["docker", "rm", container])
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
        except BaseException as error:
            state["restorationError"] = type(error).__name__ + ": " + str(error)
            raise
        finally:
            save()
            lock.close()
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
