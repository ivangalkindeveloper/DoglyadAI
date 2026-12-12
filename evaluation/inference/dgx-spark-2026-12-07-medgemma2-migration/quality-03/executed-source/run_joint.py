"""Run the generated four-model candidate stack under load, then restore the original stack."""

from __future__ import annotations

import fcntl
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

from run_quantization import ENGINES, INFERENCE, _interrupt, _oom_count, _sha
from runtime import IMAGE, ROOT, _memory, _root, _run, _state

STACK = ROOT / "candidate-stack"
OUTPUT = ROOT / "joint-01"
STARTER = "doglyad-migration-joint-starter"
OBSERVATION = INFERENCE / "diagnostics/memory-20261207-after-medgemma2-joint-24h.jsonl"


def main() -> int:
    decision = json.loads((ROOT / "review-decision.json").read_text())
    if not decision["isApprovedForLoadTest"]:
        raise ValueError("Quality review has not approved the candidate load test")
    lock = (INFERENCE / "evaluation.lock").open("a")
    fcntl.flock(lock, fcntl.LOCK_EX | fcntl.LOCK_NB)
    OUTPUT.mkdir()
    if OBSERVATION.exists():
        raise FileExistsError(OBSERVATION)
    profile = json.loads((STACK / "profile.json").read_text())
    if _sha(STACK / "profile.json") != decision["profileSha256"]:
        raise ValueError("Candidate profile differs from the reviewed profile")
    project = profile["projectName"]
    if project != "doglyad-dgx-candidate":
        raise ValueError("Unexpected candidate project")
    compose = [
        "docker",
        "compose",
        "--project-directory",
        str(STACK),
        "--env-file",
        str(STACK / ".env"),
    ]
    _run([*compose, "config", "--quiet"])
    if _run(["systemctl", "is-active", "doglyad-inference.service"]) != "active":
        raise RuntimeError("Original managed stack must be active")
    state: dict[str, Any] = {
        "started": time.time(),
        "oomBefore": _oom_count(),
        "memoryBefore": _memory(),
        "profileSha256": _sha(STACK / "profile.json"),
        "reviewDecision": decision,
        "workingHashesBefore": {
            str(path): _sha(path)
            for path in [INFERENCE / "profile.json", INFERENCE / "config/server.json"]
        },
    }
    containers = [f"{project}-{model['service']}-1" for model in profile["models"]]
    backend = f"{project}-backend_inference-1"
    is_created = False
    process: subprocess.Popen[Any] | None = None
    samples = (OUTPUT / "memory.jsonl").open("x")
    low_samples = 0

    def save() -> None:
        path = OUTPUT / "runtime.tmp"
        path.write_text(json.dumps(state, indent=2) + "\n")
        path.replace(OUTPUT / "runtime.json")

    def sample(phase: str) -> None:
        nonlocal low_samples
        memory = _memory()
        samples.write(
            json.dumps({"time": time.time(), "phase": phase, "memory": memory}) + "\n"
        )
        samples.flush()
        low_samples = low_samples + 1 if memory["MemAvailable"] < 8 * 1024**2 else 0
        if low_samples >= 3:
            raise MemoryError("Available host RAM below 8 GiB for three samples")

    signal.signal(signal.SIGTERM, _interrupt)
    signal.signal(signal.SIGINT, _interrupt)
    save()
    try:
        for path in Path("/proc").glob("[0-9]*/cmdline"):
            try:
                command = path.read_bytes()
            except OSError:
                continue
            if (
                b"memory-observe.py" in command
                and b"after-medgemma2-quality-" in command
            ):
                values = command.decode().split("\0")
                source = Path(values[values.index("--output") + 1])
                os.kill(int(path.parent.name), signal.SIGTERM)
                if source.is_file():
                    shutil.copyfile(source, OUTPUT / source.name)
        _root("systemctl stop doglyad-inference.service")
        state["memoryStopped"] = _memory()
        _run(
            [
                "docker",
                "run",
                "--detach",
                "--name",
                STARTER,
                "--network",
                "none",
                "--privileged",
                "--pid=host",
                "--user",
                "0",
                "--entrypoint",
                "/usr/bin/nsenter",
                IMAGE,
                "--target",
                "1",
                "--mount",
                "--pid",
                "--",
                "/bin/sh",
                "-eu",
                "-c",
                f"cd {STACK} && exec bash start.sh",
            ]
        )
        is_created = True
        deadline = time.monotonic() + 3600
        while time.monotonic() < deadline:
            sample("startup")
            starter = _state(STARTER)
            if not starter["state"]["Running"]:
                if starter["state"]["ExitCode"] != 0:
                    raise RuntimeError("Candidate sequential start failed")
                break
            time.sleep(3)
        else:
            raise TimeoutError("Candidate startup exceeded one hour")
        state.update(
            ready=time.time(),
            memoryReady=_memory(),
            containersReady=[_state(name) for name in [*containers, backend]],
        )
        if any(
            item["restarts"] or item["state"]["OOMKilled"]
            for item in state["containersReady"]
        ):
            raise RuntimeError("Candidate startup had a restart or OOM")
        routes = {}
        for model, container in zip(profile["models"], containers, strict=True):
            value = json.loads(_run(["docker", "inspect", container]))[0]
            address = next(iter(value["NetworkSettings"]["Networks"].values()))[
                "IPAddress"
            ]
            routes[model["modelId"]] = f"http://{address}:8000"
            if value["HostConfig"]["PortBindings"]:
                raise RuntimeError("Candidate engine has published ports")
        (OUTPUT / "routes.json").write_text(json.dumps(routes, indent=2) + "\n")
        api = json.loads(_run(["docker", "inspect", backend]))[0]
        state["apiPortBindings"] = api["HostConfig"]["PortBindings"]
        binding = state["apiPortBindings"]["8000/tcp"][0]
        request = urllib.request.Request(
            f"http://{binding['HostIp']}:{binding['HostPort']}/v1/generation",
            data=b"{}",
            headers={"Content-Type": "application/json"},
        )
        try:
            with urllib.request.urlopen(request, timeout=10) as response:
                state["unauthenticatedStatus"] = response.status
        except urllib.error.HTTPError as error:
            state["unauthenticatedStatus"] = error.code
        if state["unauthenticatedStatus"] != 401:
            raise RuntimeError("Candidate API did not reject missing App Check")
        save()
        print(
            json.dumps({"event": "joint_stack_ready", "memory": _memory()}), flush=True
        )
        with (OUTPUT / "stress.log").open("x") as output:
            process = subprocess.Popen(
                [
                    sys.executable,
                    str(ROOT / "stress.py"),
                    "--routes",
                    str(OUTPUT / "routes.json"),
                    "--output",
                    str(OUTPUT / "stress.jsonl"),
                ],
                stdout=output,
                stderr=subprocess.STDOUT,
            )
            deadline = time.monotonic() + 3600
            while process.poll() is None and time.monotonic() < deadline:
                sample("load")
                time.sleep(1)
            if process.poll() != 0:
                raise RuntimeError(
                    "Candidate load test failed or exceeded its deadline"
                )
        state["loadCompleted"] = time.time()
        save()
        deadline = time.monotonic() + 300
        while time.monotonic() < deadline:
            sample("five-minute-idle")
            time.sleep(3)
        state.update(
            completed=time.time(),
            containersAfter=[_state(name) for name in [*containers, backend]],
            memoryAfter=_memory(),
        )
        if any(
            item["restarts"]
            or item["state"]["OOMKilled"]
            or not item["state"]["Running"]
            for item in state["containersAfter"]
        ):
            raise RuntimeError("Candidate had a restart, OOM or exit under load")
    except BaseException as error:
        state["error"] = type(error).__name__ + ": " + str(error)
        raise
    finally:
        signal.signal(signal.SIGTERM, signal.SIG_IGN)
        signal.signal(signal.SIGINT, signal.SIG_IGN)
        try:
            if process is not None and process.poll() is None:
                process.terminate()
                try:
                    process.wait(timeout=30)
                except subprocess.TimeoutExpired:
                    process.kill()
                    process.wait(timeout=10)
            if is_created:
                subprocess.run(
                    ["docker", "stop", "--time", "10", STARTER],
                    capture_output=True,
                    timeout=60,
                )
                for container in [STARTER, *containers, backend]:
                    logs = subprocess.run(
                        ["docker", "logs", container],
                        capture_output=True,
                        text=True,
                        timeout=60,
                    )
                    (OUTPUT / f"{container}.log").write_text(logs.stdout + logs.stderr)
                subprocess.run(
                    ["docker", "rm", STARTER], capture_output=True, timeout=60
                )
            cleanup = subprocess.run(
                [*compose, "down", "--timeout", "60"],
                capture_output=True,
                text=True,
                timeout=240,
            )
            (OUTPUT / "cleanup.log").write_text(cleanup.stdout + cleanup.stderr)
            remaining = _run(
                [
                    "docker",
                    "ps",
                    "--filter",
                    f"label=com.docker.compose.project={project}",
                    "--format",
                    "{{.Names}}",
                ]
            )
            if remaining:
                _run(
                    ["docker", "stop", "--time", "30", *remaining.splitlines()],
                    timeout=180,
                )
            if _run(
                [
                    "docker",
                    "ps",
                    "--filter",
                    f"label=com.docker.compose.project={project}",
                    "--format",
                    "{{.Names}}",
                ]
            ):
                raise RuntimeError(
                    "Candidate containers remain running; original startup withheld"
                )
            state["oomAfter"] = _oom_count()
            save()
            _root("systemctl start doglyad-inference.service", timeout=3600)
            state.update(
                restored=time.time(),
                memoryRestored=_memory(),
                workingContainersAfter=[
                    _state(name)
                    for name in [*ENGINES, "doglyad-dgx-backend_inference-1"]
                ],
            )
            state["workingHashesAfter"] = {
                path: _sha(Path(path)) for path in state["workingHashesBefore"]
            }
            if state["workingHashesAfter"] != state["workingHashesBefore"]:
                raise RuntimeError("Original configuration hashes changed")
            signal.signal(signal.SIGTERM, _interrupt)
            signal.signal(signal.SIGINT, _interrupt)
            with (OUTPUT / "new-observer.log").open("x") as output:
                observer = subprocess.Popen(
                    [
                        sys.executable,
                        str(INFERENCE / "memory-observe.py"),
                        "--output",
                        str(OBSERVATION),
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
                "pid": observer.pid,
                "output": str(OBSERVATION),
            }
            print(json.dumps({"event": "working_stack_restored"}), flush=True)
        except BaseException as error:
            state["restorationError"] = type(error).__name__ + ": " + str(error)
            raise
        finally:
            save()
            samples.close()
            lock.close()
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
