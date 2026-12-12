"""Verify the restored managed stack and two samples from its bounded idle observer."""

from __future__ import annotations

import argparse
import json
import time
import urllib.error
import urllib.request
from pathlib import Path
from typing import Any

from run_quantization import ENGINES, INFERENCE, _oom_count, _sha
from runtime import ROOT, _memory, _run, _state


def main() -> int:
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--attempt", type=int, default=2)
    args = parser.parse_args()
    output = ROOT / f"quality-{args.attempt:02d}"
    evidence = output / "restoration-verification.json"
    if evidence.exists():
        raise FileExistsError(evidence)
    runtime = json.loads((output / "runtime.json").read_text())
    if not runtime.get("restored") or runtime.get("restorationError"):
        raise RuntimeError("The runner has not restored the managed stack")
    observer = runtime["newIdleObservation"]
    observation = Path(observer["output"])
    deadline = time.monotonic() + 90
    while time.monotonic() < deadline:
        samples = []
        for line in (
            observation.read_text().splitlines() if observation.exists() else []
        ):
            try:
                samples.append(json.loads(line))
            except json.JSONDecodeError:
                break
        if len(samples) >= 2:
            break
        time.sleep(2)
    process = Path(f"/proc/{observer['pid']}/cmdline")
    is_observer_alive = (
        process.exists() and str(observation).encode() in process.read_bytes()
    )
    baseline = json.loads((ROOT / "quantization-runtime.json").read_text())
    previous = {item["name"]: item for item in baseline["enginesBefore"]}
    containers = [_state(name) for name in ENGINES]
    checks: dict[str, bool] = {
        "isUnitActive": _run(["systemctl", "is-active", "doglyad-inference.service"])
        == "active",
        "isConfigurationUnchanged": all(
            _sha(Path(path)) == digest
            for path, digest in runtime["profileHashesBefore"].items()
        ),
        "isEngineSetHealthy": all(
            item["state"]["Running"]
            and item["state"].get("Health", {}).get("Status") == "healthy"
            for item in containers
        ),
        "isNoNewOom": _oom_count() == baseline["oomBefore"],
        "isNoContainerOom": all(not item["state"]["OOMKilled"] for item in containers),
        "isRestartCountUnchanged": all(
            item["restarts"] == previous[item["name"]]["restarts"]
            for item in containers
        ),
        "isEngineImageAndCommandUnchanged": all(
            item["image"] == previous[item["name"]]["image"]
            and item["command"] == previous[item["name"]]["command"]
            for item in containers
        ),
        "isObserverAlive": is_observer_alive,
        "isObserverSampledTwice": len(samples) >= 2,
    }
    values = json.loads(
        _run(["docker", "inspect", *ENGINES, "doglyad-dgx-backend_inference-1"])
    )
    checks["isEnginePortsPrivate"] = all(
        not value["HostConfig"]["PortBindings"] for value in values[:-1]
    )
    backend = values[-1]
    checks["isBackendRunning"] = (
        backend["State"]["Running"] and not backend["State"]["OOMKilled"]
    )
    bindings = backend["HostConfig"]["PortBindings"]["8000/tcp"]
    address = _run(["tailscale", "ip", "-4"])
    checks["isApiBoundToTailnetOnly"] = (
        len(bindings) == 1 and bindings[0]["HostIp"] == address
    )
    request = urllib.request.Request(
        f"http://{address}:{bindings[0]['HostPort']}/v1/generation",
        data=b"{}",
        headers={"Content-Type": "application/json"},
    )
    opener = urllib.request.build_opener(urllib.request.ProxyHandler({}))
    try:
        with opener.open(request, timeout=10) as response:
            status = response.status
    except urllib.error.HTTPError as error:
        status = error.code
    checks["isAppCheckRequired"] = status == 401
    active = _run(["docker", "ps", "--format", "{{.Names}}"]).splitlines()
    checks["isNoCandidateRunning"] = not any(
        name.startswith(("doglyad-migration-", "doglyad-dgx-candidate-"))
        for name in active
    )
    result: dict[str, Any] = {
        "checkedAt": time.time(),
        "checks": checks,
        "isPassed": all(checks.values()),
        "memory": _memory(),
        "unauthenticatedStatus": status,
        "engines": containers,
        "backendImage": backend["Image"],
        "observer": {**observer, "sampleCount": len(samples)},
        "isTwentyFourHoursComplete": False,
        "profileSha256": _sha(INFERENCE / "profile.json"),
    }
    evidence.write_text(json.dumps(result, indent=2) + "\n")
    print(
        json.dumps(
            {key: value for key, value in result.items() if key != "engines"}, indent=2
        )
    )
    return 0 if result["isPassed"] else 1


if __name__ == "__main__":
    raise SystemExit(main())
