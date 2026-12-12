"""Verify the final DGX configuration without exposing credentials."""

from __future__ import annotations

import json
import subprocess
import sys
import urllib.error
import urllib.request
from pathlib import Path


def main() -> int:
    directory = Path("/opt/doglyad/inference")
    sys.path.insert(0, str(directory))
    from host_profile import HostProfile
    from compose_document import compose_document

    profile = HostProfile.load(directory / "profile.json")
    expected = compose_document(profile)
    assert json.loads((directory / "docker-compose.yml").read_text()) == expected
    assert profile.server_config["generation"]["max_concurrent_requests"] == 2
    ids = subprocess.check_output(
        [
            "docker",
            "ps",
            "-q",
            "--filter",
            "label=com.docker.compose.project=doglyad-dgx",
        ],
        text=True,
    ).split()
    rows = json.loads(subprocess.check_output(["docker", "inspect", *ids]))
    services = {r["Config"]["Labels"]["com.docker.compose.service"]: r for r in rows}
    assert set(services) == {*profile.models.values(), "backend_inference"}
    opener = urllib.request.build_opener(urllib.request.ProxyHandler({}))
    result = {"models": [], "isPassed": False}
    for model, service in profile.models.items():
        row = services[service]
        assert row["State"]["Health"]["Status"] == "healthy"
        assert row["Config"]["Cmd"] == expected["services"][service]["command"]
        assert not row["HostConfig"]["PortBindings"]
        ip = next(iter(row["NetworkSettings"]["Networks"].values()))["IPAddress"]
        with opener.open("http://" + ip + ":8000/health", timeout=10) as response:
            assert response.status == 200
        with opener.open("http://" + ip + ":8000/v1/models", timeout=10) as response:
            assert [r["id"] for r in json.load(response)["data"]] == [model]
        result["models"].append(
            {
                "id": model,
                "isHealthy": True,
                "restarts": row["RestartCount"],
                "image": row["Image"],
            }
        )
    for row in rows:
        assert not row["State"]["OOMKilled"]
        assert row["RestartCount"] == 0
        assert row["HostConfig"]["RestartPolicy"] == {
            "Name": "on-failure",
            "MaximumRetryCount": 3,
        }
    backend = services["backend_inference"]
    env = dict(item.split("=", 1) for item in backend["Config"]["Env"])
    assert json.loads(env["VLLM_ENDPOINTS"]) == profile.endpoints
    assert backend["Config"]["User"] == "10001:10001"
    bind = subprocess.check_output(["tailscale", "ip", "-4"], text=True).strip()
    ports = backend["HostConfig"]["PortBindings"]["8000/tcp"]
    assert len(ports) == 1 and ports[0]["HostIp"] == bind
    statuses = {}
    for endpoint in ["generation", "generation/stream"]:
        request = urllib.request.Request(
            "http://" + bind + ":" + ports[0]["HostPort"] + "/v1/" + endpoint,
            data=b"{}",
            headers={"Content-Type": "application/json"},
        )
        try:
            opener.open(request, timeout=10)
        except urllib.error.HTTPError as error:
            statuses[endpoint] = error.code
            assert error.code == 401
        else:
            raise AssertionError("App Check did not reject missing token")
    unit = subprocess.check_output(
        [
            "systemctl",
            "show",
            "doglyad-inference.service",
            "-p",
            "ActiveState",
            "-p",
            "SubState",
            "-p",
            "Result",
        ],
        text=True,
    )
    state = dict(line.split("=", 1) for line in unit.splitlines())
    assert state == {"Result": "success", "ActiveState": "active", "SubState": "exited"}
    assert (
        subprocess.check_output(
            ["systemctl", "is-enabled", "doglyad-inference.service"], text=True
        ).strip()
        == "enabled"
    )
    kernel = subprocess.check_output(
        [
            "journalctl",
            "-k",
            "--since",
            "2026-12-06 21:02:43 UTC",
            "--no-pager",
            "-o",
            "cat",
        ],
        text=True,
    )
    errors = [
        line
        for line in kernel.splitlines()
        if any(
            term in line
            for term in [
                "Out of memory",
                "oom-kill",
                "Killed process",
                "NV_ERR_NO_MEMORY",
            ]
        )
    ]
    assert not errors
    names = subprocess.check_output(
        ["docker", "ps", "-a", "--format", "{{.Names}} {{.Image}}"], text=True
    )
    assert "portainer" not in names.lower()
    assert "doglyad-dgx-vllm_medgemma_15_4b-1" not in names
    result.update(
        isPassed=True,
        backendImage=backend["Image"],
        appCheckStatuses=statuses,
        unit=state,
        isUnitEnabled=True,
        kernelMemoryErrors=len(errors),
        isMedGemma15ContainerAbsent=True,
        isPortainerContainerAbsent=True,
    )
    print(json.dumps(result, indent=2))
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
