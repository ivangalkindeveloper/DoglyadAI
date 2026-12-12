"""Record the final model routes, private API protection and host memory."""

from __future__ import annotations

import hashlib
import json
import subprocess
import time
import urllib.error
import urllib.request
from pathlib import Path
from typing import Any

from runtime import ROOT, _memory, _run, _state


def main() -> int:
    output = ROOT / "rollout-03"
    runtime = json.loads((output / "runtime.json").read_text())
    if not runtime.get("isPassed"):
        raise RuntimeError("The guarded rollout has not passed")
    directory = Path("/opt/doglyad/inference")
    hashes = {
        name: hashlib.sha256((directory / name).read_bytes()).hexdigest()
        for name in runtime["generatedHashes"]
    }
    assert hashes == runtime["generatedHashes"]
    states = {name: _state(name) for name in runtime["models"].values()}
    for model, name in runtime["models"].items():
        assert states[name]["state"]["Health"]["Status"] == "healthy"
        assert not states[name]["state"]["OOMKilled"]
        assert states[name]["restarts"] == 0
    api = "doglyad-dgx-backend_inference-1"
    value = json.loads(_run(["docker", "inspect", api]))[0]
    assert value["State"]["Running"] and not value["State"]["OOMKilled"]
    assert value["Image"] == runtime["before"][api]["image"]
    env = dict(item.split("=", 1) for item in value["Config"]["Env"])
    routes = json.loads(env["VLLM_ENDPOINTS"])
    assert set(routes) == set(runtime["models"])
    assert "google/medgemma-4b-it" not in routes
    ports = value["NetworkSettings"]["Ports"]["8000/tcp"]
    assert len(ports) == 1 and ports[0]["HostIp"] == _run(["tailscale", "ip", "-4"])
    url = f"http://{ports[0]['HostIp']}:{ports[0]['HostPort']}/v1/generation"
    request = urllib.request.Request(
        url, data=b"{}", headers={"Content-Type": "application/json"}
    )
    try:
        with urllib.request.urlopen(request, timeout=10) as response:
            status = response.status
    except urllib.error.HTTPError as error:
        status = error.code
    assert status == 401
    assert _run(["systemctl", "is-active", "doglyad-inference.service"]) == "active"
    assert _run(["systemctl", "is-enabled", "doglyad-inference.service"]) == "enabled"
    old = _state("doglyad-dgx-vllm_medgemma_4b-1")
    assert not old["state"]["Running"]
    memory = _memory()
    result: dict[str, Any] = {
        "time": time.time(),
        "isPassed": True,
        "models": list(routes),
        "generatedHashes": hashes,
        "engines": states,
        "api": _state(api),
        "unauthenticatedStatus": status,
        "isPrivateBinding": True,
        "isSequentialStartupEnabled": True,
        "isOld4BStopped": True,
        "memory": memory,
        "availableGiB": memory["MemAvailable"] / 1024**2,
        "usedGiB": (memory["MemTotal"] - memory["MemAvailable"]) / 1024**2,
        "swapUsedGiB": (memory["SwapTotal"] - memory["SwapFree"]) / 1024**2,
    }
    observation = directory / "diagnostics/memory-20261207-after-e4b-rollout-24h.jsonl"
    if observation.exists():
        raise FileExistsError(observation)
    with (output / "observer.log").open("x") as log:
        observer = subprocess.Popen(
            [
                "python3",
                str(directory / "memory-observe.py"),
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
    result["observer"] = {
        "pid": observer.pid,
        "output": str(observation),
        "durationSeconds": 86400,
    }
    (output / "live-verification.json").write_text(json.dumps(result, indent=2) + "\n")
    print(
        json.dumps(
            {
                key: result[key]
                for key in [
                    "isPassed",
                    "availableGiB",
                    "usedGiB",
                    "swapUsedGiB",
                    "unauthenticatedStatus",
                    "observer",
                ]
            }
        )
    )
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
