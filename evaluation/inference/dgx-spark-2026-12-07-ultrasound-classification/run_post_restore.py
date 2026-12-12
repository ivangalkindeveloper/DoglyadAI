"""Complete visual sanity controls and verify the restored DGX stack."""

from __future__ import annotations

import hashlib
import json
import os
import shutil
import signal
import subprocess
import sys
import time
import urllib.error
import urllib.request
from pathlib import Path
from typing import Any

from runtime import ROOT, _memory, _run, _state


def main() -> int:
    deadline = time.monotonic() + 14400
    while time.monotonic() < deadline:
        study = json.loads((ROOT / "runtime.json").read_text())
        if study.get("restorationError"):
            raise RuntimeError("Study restoration failed")
        if study.get("restored") and study.get("newIdleObservation"):
            break
        time.sleep(5)
    else:
        raise TimeoutError("Study restoration deadline exceeded")
    if study.get("error"):
        raise RuntimeError("Primary study failed; do not report completion")
    if (ROOT / "post-restore.json").exists():
        raise FileExistsError("Post-restoration verification already exists")
    result: dict[str, Any] = {"started": time.time(), "memoryBefore": _memory()}
    for slug, suite in [
        ("4b", "sanity"),
        ("4b", "counterfactual"),
        ("27b", "counterfactual"),
    ]:
        container = f"doglyad-dgx-vllm_medgemma_{slug}-1"
        value = json.loads(_run(["docker", "inspect", container]))[0]
        address = next(iter(value["NetworkSettings"]["Networks"].values()))["IPAddress"]
        with (ROOT / f"{slug}-{suite}-progress.log").open("x") as output:
            subprocess.run(
                [
                    sys.executable,
                    str(ROOT / "benchmark.py"),
                    "--url",
                    f"http://{address}:8000",
                    "--model",
                    f"google/medgemma-{slug}-it",
                    "--cases",
                    str(ROOT / f"cases-{suite}.json"),
                    "--image-root",
                    str(ROOT),
                    "--output",
                    str(ROOT / f"{slug}-{suite}.jsonl"),
                ],
                stdout=output,
                stderr=subprocess.STDOUT,
                check=True,
                timeout=600,
            )
    result["diagnosticFinished"] = time.time()
    observer = study["newIdleObservation"]
    command = Path(f"/proc/{observer['pid']}/cmdline")
    if command.exists():
        text = command.read_bytes()
        if b"memory-observe.py" in text and observer["output"].encode() in text:
            os.kill(observer["pid"], signal.SIGTERM)
            time.sleep(1)
            result["interruptedInitialObserver"] = {
                **observer,
                "stopped": time.time(),
                "reason": "Restart a full idle observation after the seven final visual sanity requests",
            }
    if Path(observer["output"]).exists():
        shutil.copyfile(
            observer["output"], ROOT / "post-restore-initial-observation.jsonl"
        )
    observation = Path(
        "/opt/doglyad/inference/diagnostics/memory-20261207-after-ultrasound-classification-verified-24h.jsonl"
    )
    if observation.exists():
        raise FileExistsError("Final observation already exists")
    with (ROOT / "final-observer.log").open("x") as output:
        process = subprocess.Popen(
            [
                sys.executable,
                "/opt/doglyad/inference/memory-observe.py",
                "--output",
                str(observation),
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
    result["idleObservation"] = {
        "pid": process.pid,
        "output": str(observation),
        "started": time.time(),
        "duration": 86400,
    }
    for _ in range(10):
        if observation.exists() and observation.stat().st_size:
            break
        if process.poll() is not None:
            raise RuntimeError("Final memory observer exited")
        time.sleep(1)
    else:
        raise RuntimeError("Final memory observer did not write its first sample")
    result["unit"] = _run(["systemctl", "is-active", "doglyad-inference.service"])
    names = [
        "vllm_medgemma_4b",
        "vllm_medgemma_27b",
        "vllm_hulu_med_7b",
        "vllm_hulu_med_32b",
        "backend_inference",
    ]
    result["containers"] = [_state("doglyad-dgx-" + name + "-1") for name in names]
    for item in result["containers"]:
        if not item["state"]["Running"]:
            raise RuntimeError("Working container is stopped")
        if "Health" in item["state"] and item["state"]["Health"]["Status"] != "healthy":
            raise RuntimeError("Working engine is unhealthy")
    request = urllib.request.Request(
        "http://100.110.227.68:8100/v1/generation",
        data=b"{}",
        headers={"Content-Type": "application/json"},
    )
    try:
        with urllib.request.urlopen(request, timeout=10) as response:
            result["unauthenticatedApiStatus"] = response.status
    except urllib.error.HTTPError as error:
        result["unauthenticatedApiStatus"] = error.code
    if result["unauthenticatedApiStatus"] != 401:
        raise RuntimeError("Unexpected unauthenticated API status")
    result["profileHashes"] = {
        path: hashlib.sha256(Path(path).read_bytes()).hexdigest()
        for path in study["profileHashesBefore"]
    }
    if result["profileHashes"] != study["profileHashesBefore"]:
        raise RuntimeError("Working profile changed")
    result["oomCount"] = int(
        dict(line.split() for line in Path("/proc/vmstat").read_text().splitlines())[
            "oom_kill"
        ]
    )
    result["memoryAfter"] = _memory()
    result["completed"] = time.time()
    (ROOT / "post-restore.json").write_text(json.dumps(result, indent=2) + "\n")
    print(
        json.dumps({"event": "post_restoration_verified", "observerPid": process.pid}),
        flush=True,
    )
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
