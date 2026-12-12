"""Verify the restored managed engines, private routes and one response per model."""

from __future__ import annotations

import json
import time
import urllib.error
import urllib.request
from pathlib import Path
from typing import Any

from benchmark import _request
from run_study import FILES, INFERENCE, _oom, _sha
from runtime import ROOT, _memory, _root, _run


def main() -> int:
    output = ROOT / "run-01"
    state = json.loads((output / "runtime.json").read_text())
    recovery_path = output / "restoration-recovery.json"
    if recovery_path.exists():
        recovery = json.loads(recovery_path.read_text())
        if recovery["isPassed"]:
            state["restorationError"] = None
            state["newIdleObservation"] = recovery["newIdleObservation"]
    if not state.get("restored") or state.get("restorationError"):
        raise RuntimeError("The experiment has not restored the managed stack")
    destination = output / "restoration-verification.json"
    if destination.exists():
        raise FileExistsError(destination)
    profile = json.loads((INFERENCE / "profile.json").read_text())
    checks: dict[str, Any] = {
        "time": time.time(),
        "isServiceActive": _run(["systemctl", "is-active", "doglyad-inference.service"])
        == "active",
        "isServiceEnabled": _run(
            ["systemctl", "is-enabled", "doglyad-inference.service"]
        )
        == "enabled",
        "isConfigurationUnchanged": {name: _sha(INFERENCE / name) for name in FILES}
        == state["profileHashesBefore"],
        "oomBefore": state["oomBefore"],
        "oomNow": _oom(),
        "models": [],
    }
    case = {
        "id": "restoration-json-smoke",
        "expected": {"ok": True},
        "payload": {
            "messages": [
                {
                    "role": "user",
                    "content": [
                        {
                            "type": "text",
                            "text": 'Return exactly this JSON object: {"ok":true}',
                        }
                    ],
                }
            ],
            "temperature": 0,
            "max_tokens": 64,
            "response_format": {
                "type": "json_schema",
                "json_schema": {
                    "name": "smoke",
                    "schema": {
                        "type": "object",
                        "properties": {"ok": {"type": "boolean"}},
                        "required": ["ok"],
                        "additionalProperties": False,
                    },
                },
            },
        },
    }
    before = {item["name"]: item for item in state["containersBefore"]}
    for model in profile["models"]:
        name = f"doglyad-dgx-{model['service']}-1"
        value = json.loads(_run(["docker", "inspect", name]))[0]
        address = next(iter(value["NetworkSettings"]["Networks"].values()))["IPAddress"]
        url = f"http://{address}:8000"
        with urllib.request.urlopen(url + "/v1/models", timeout=10) as response:
            model_ids = [item["id"] for item in json.load(response)["data"]]
        result = _request(case, url, model["modelId"])
        (output / f"restored-{model['service']}-smoke.json").write_text(
            json.dumps(result, indent=2) + "\n"
        )
        is_response_valid = (
            not result.get("error")
            and result.get("httpStatus") == 200
            and result.get("finishReason") == "stop"
        )
        try:
            content = json.loads(result["content"])
            is_expected_response = content == case["expected"]
        except ValueError:
            is_response_valid = False
            is_expected_response = False
        checks["models"].append(
            {
                "model": model["modelId"],
                "isHealthy": value["State"].get("Health", {}).get("Status")
                == "healthy",
                "isImageUnchanged": value["Image"] == before[name]["image"],
                "isCommandUnchanged": value["Config"]["Cmd"] == before[name]["command"],
                "isModelIdCorrect": model_ids == [model["modelId"]],
                "isPortPrivate": not value["HostConfig"].get("PortBindings"),
                "restartCount": value["RestartCount"],
                "previousRestartCount": before[name]["restarts"],
                "isResponseValid": is_response_valid,
                "isExpectedResponse": is_expected_response,
            }
        )
    backend = json.loads(
        _run(["docker", "inspect", "doglyad-dgx-backend_inference-1"])
    )[0]
    environment = dict(
        item.split("=", 1) for item in backend["Config"]["Env"] if "=" in item
    )
    routes = json.loads(environment["VLLM_ENDPOINTS"])
    checks["isRouteMapCorrect"] = routes == {
        item["modelId"]: f"http://{item['service']}:8000" for item in profile["models"]
    }
    address = _run(["tailscale", "ip", "-4"])
    checks["isApiPrivate"] = backend["HostConfig"]["PortBindings"] == {
        "8000/tcp": [{"HostIp": address, "HostPort": "8100"}]
    }
    checks["isBackendImageUnchanged"] = (
        backend["Image"] == before["doglyad-dgx-backend_inference-1"]["image"]
    )
    request = urllib.request.Request(
        f"http://{address}:8100/v1/generation",
        data=b"{}",
        headers={"Content-Type": "application/json"},
    )
    try:
        with urllib.request.urlopen(request, timeout=10) as response:
            status = response.status
    except urllib.error.HTTPError as error:
        status = error.code
    checks["unauthorizedStatus"] = status
    checks["isAppCheckEnforcedForProbe"] = status == 401
    running = _run(["docker", "ps", "--format", "{{.Names}}"]).splitlines()
    checks["isCandidateStopped"] = not any(
        name.startswith("doglyad-image-order-20261212-") for name in running
    )
    observation = state["newIdleObservation"]
    command = (
        Path(f"/proc/{observation['pid']}/cmdline").read_bytes().decode().split("\0")
    )
    checks["isObserverRunning"] = observation["output"] in command
    source = Path(observation["output"])
    (output / "idle-observation-snapshot.jsonl").write_text(source.read_text())
    checks["observerSamples"] = len(source.read_text().splitlines())
    checks["memory"] = _memory()
    technical = _root(
        f"journalctl -k --since '@{int(state['started'])}' --no-pager -o short-iso | grep -Ei 'NVRM: Xid|Out of memory|oom-kill|Killed process|NV_ERR_NO_MEMORY' || true"
    )
    (output / "kernel-memory-errors.log").write_text(technical + "\n")
    checks["isKernelErrorFree"] = not technical.strip()
    checks["isPassed"] = (
        all(value for key, value in checks.items() if key.startswith("is"))
        and checks["oomBefore"] == checks["oomNow"]
        and all(
            all(value for key, value in model.items() if key.startswith("is"))
            and model["restartCount"] == model["previousRestartCount"]
            for model in checks["models"]
        )
    )
    destination.write_text(json.dumps(checks, indent=2) + "\n")
    print(json.dumps(checks, indent=2))
    return 0 if checks["isPassed"] else 1


if __name__ == "__main__":
    raise SystemExit(main())
