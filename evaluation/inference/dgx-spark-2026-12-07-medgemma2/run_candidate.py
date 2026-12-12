"""Run one pinned MedGemma 2 candidate in isolation and restore the managed stack."""

from __future__ import annotations

import argparse
import fcntl
import json
import os
import subprocess
import sys
import time
from pathlib import Path
from typing import Any

from run_baselines import IMAGE, ROOT, _memory, _root, _run, _state, _wait


def _oom_count() -> int:
    return int(
        dict(line.split() for line in Path("/proc/vmstat").read_text().splitlines())[
            "oom_kill"
        ]
    )


def main() -> int:
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("slug", choices=("e4b", "26b"))
    parser.add_argument("--is-ngram", action="store_true")
    args = parser.parse_args()
    lock_fd = os.open(ROOT / "gpu-benchmark.lock", os.O_CREAT | os.O_RDWR, 0o600)
    fcntl.flock(lock_fd, fcntl.LOCK_EX)
    result_slug = args.slug + ("-ngram" if args.is_ngram else "")
    model = (
        "google/medgemma-2-E4B-it"
        if args.slug == "e4b"
        else "google/medgemma-2-26B-A4B-it"
    )
    downloads = json.loads((ROOT / "download-results.json").read_text())
    snapshot = next(
        item for item in downloads if item["model"] == model and item["isVerified"]
    )
    if not json.loads((ROOT / "baseline-runtime.json").read_text()).get("restored"):
        raise RuntimeError("Baselines have not restored the working stack")
    if args.is_ngram and not json.loads(
        (ROOT / f"candidate-{args.slug}-runtime.json").read_text()
    ).get("restored"):
        raise RuntimeError(
            "Primary candidate series has not restored the working stack"
        )
    container = f"doglyad-bench-medgemma2-{result_slug}"
    limits = {"image": 6, "video": 0}
    if args.slug == "e4b":
        limits["audio"] = 0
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
        snapshot["snapshot"],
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
    if args.is_ngram:
        command.extend(
            [
                "--speculative-config",
                '{"method":"ngram","num_speculative_tokens":8,"prompt_lookup_min":2,"prompt_lookup_max":5}',
            ]
        )
    runtime: dict[str, Any] = {
        "model": model,
        "variant": "ngram8" if args.is_ngram else "default",
        "started": time.time(),
        "snapshot": snapshot,
        "dockerCommand": command,
        "oomBefore": _oom_count(),
    }
    is_created = False
    is_paused = False
    try:
        _root("systemctl stop doglyad-inference.service")
        _root("sync; sysctl -w vm.drop_caches=3")
        runtime["memoryStopped"] = _memory()
        started = time.monotonic()
        _run(command)
        is_created = True
        url = _wait(container, time.monotonic() + 1800)
        runtime["startupSeconds"] = time.monotonic() - started
        runtime["memoryReady"] = _memory()
        runtime["containerBefore"] = _state(container)
        download = json.loads(
            _run(["docker", "inspect", "doglyad-medgemma2-download"])
        )[0]
        if download["State"]["Running"]:
            _run(["docker", "pause", "doglyad-medgemma2-download"])
            is_paused = True
        _run(
            [
                sys.executable,
                str(ROOT / "benchmark.py"),
                "--url",
                url,
                "--model",
                model,
                "--output",
                str(ROOT / f"candidate-{result_slug}.jsonl"),
            ],
            timeout=3600,
        )
        runtime["containerAfter"] = _state(container)
        runtime["memoryAfter"] = _memory()
        if not args.is_ngram:
            _run(
                [
                    sys.executable,
                    str(ROOT / "benchmark.py"),
                    "--url",
                    url,
                    "--model",
                    model,
                    "--cases",
                    str(ROOT / "cases-recommended.json"),
                    "--output",
                    str(ROOT / f"recommended-{result_slug}.jsonl"),
                ],
                timeout=2400,
            )
            runtime["containerAfterSecondary"] = _state(container)
        else:
            _run(
                [
                    sys.executable,
                    str(ROOT / "benchmark.py"),
                    "--url",
                    url,
                    "--model",
                    model,
                    "--cases",
                    str(ROOT / "cases-vision-sampling.json"),
                    "--output",
                    str(ROOT / f"diagnostic-{result_slug}.jsonl"),
                ],
                timeout=1800,
            )
            runtime["containerAfterDiagnostics"] = _state(container)
    except Exception as error:
        runtime["error"] = type(error).__name__ + ": " + str(error)
        raise
    finally:
        if is_paused:
            _run(["docker", "unpause", "doglyad-medgemma2-download"])
        if is_created:
            logs = subprocess.run(
                ["docker", "logs", container],
                capture_output=True,
                text=True,
                timeout=30,
            )
            (ROOT / f"candidate-{result_slug}-startup.log").write_text(
                logs.stdout + logs.stderr
            )
            _run(["docker", "stop", "--time", "60", container])
            runtime["containerStopped"] = _state(container)
        runtime["oomAfter"] = _oom_count()
        (ROOT / f"candidate-{result_slug}-runtime.json").write_text(
            json.dumps(runtime, indent=2) + "\n"
        )
        _root("systemctl start doglyad-inference.service", timeout=3600)
        runtime["restored"] = time.time()
        runtime["memoryRestored"] = _memory()
        (ROOT / f"candidate-{result_slug}-runtime.json").write_text(
            json.dumps(runtime, indent=2) + "\n"
        )
        print(
            json.dumps({"model": model, "event": "working_stack_restored"}), flush=True
        )
        os.close(lock_fd)
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
