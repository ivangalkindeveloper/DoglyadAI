"""Run Android Maestro cases against a disposable emulator, API, worker and database."""

from __future__ import annotations

import argparse
import base64
from contextlib import ExitStack
from datetime import datetime, timezone
from functools import partial
from http.server import SimpleHTTPRequestHandler, ThreadingHTTPServer
from threading import Thread
import fcntl
import hashlib
import json
import os
from pathlib import Path
import socket
import subprocess
import tempfile
import time
import uuid

import yaml
from xml.etree import ElementTree
from android_capture import configure_capture_status_bar, emulator_port, save
from android_catalog import ANDROID, ROOT, TEST, validate_maestro
from artifacts import junit_passed
from backend_evidence import verify_requests
from mail_environment import prepare_mail_tls
from regression import wait_backend
from worker_evidence import arm_worker, verify_worker

PACKAGE = "com.medical.doglyad.ai.local"


def start_device(stack, work, output, sdk, env, command, apk):
    name = "DoglyadE2E" + uuid.uuid4().hex[:10]
    env["ANDROID_AVD_HOME"] = str(work / "avd")
    (work / "avd").mkdir()
    command(
        [
            str(sdk / "cmdline-tools/latest/bin/avdmanager"),
            "create",
            "avd",
            "-n",
            name,
            "-k",
            "system-images;android-36;google_apis_playstore;arm64-v8a",
            "-d",
            "pixel_7",
        ],
        data=b"no\n",
    )
    device_port = emulator_port()
    serial = f"emulator-{device_port}"
    adb = [str(sdk / "platform-tools/adb"), "-s", serial]
    stream = stack.enter_context((output / "emulator.log").open("wb"))
    device = subprocess.Popen(
        [
            str(sdk / "emulator/emulator"),
            "-avd",
            name,
            "-port",
            str(device_port),
            "-memory",
            "2048",
            "-no-window",
            "-no-audio",
            "-no-boot-anim",
            "-no-snapshot",
        ],
        env=env,
        stdout=stream,
        stderr=stream,
    )

    def shutdown():
        if device.poll() is not None:
            return
        try:
            command(adb + ["emu", "kill"], log="cleanup.log", timeout=15)
            device.wait(timeout=45)
        finally:
            if device.poll() is None:
                device.kill()
                device.wait()
                raise RuntimeError("Emulator required forced cleanup")

    stack.callback(shutdown)
    for _ in range(120):
        if device.poll() is not None:
            raise RuntimeError("Android emulator quit before boot")
        boot = subprocess.run(
            adb + ["shell", "getprop", "sys.boot_completed"],
            capture_output=True,
            text=True,
            timeout=10,
        )
        if boot.returncode == 0 and boot.stdout.strip() == "1":
            break
        time.sleep(1)
    else:
        raise TimeoutError("Android emulator did not boot")
    command(adb + ["install", "-r", str(apk)])
    command(
        adb
        + [
            "shell",
            "cmd",
            "locale",
            "set-app-locales",
            PACKAGE,
            "--user",
            "0",
            "--locales",
            "ru-RU",
        ]
    )
    command(adb + [
        "shell", "cmd", "locale", "set-app-locales", "com.android.settings",
        "--user", "0", "--locales", "ru-RU",
    ])
    for setting in (
        "window_animation_scale",
        "transition_animation_scale",
        "animator_duration_scale",
    ):
        command(adb + ["shell", "settings", "put", "global", setting, "0"])
    command(["maestro", "--device", serial, "hierarchy"], log="maestro-device-ready.log", timeout=90)
    configure_capture_status_bar(adb)

    return adb


def is_driver_startup_failure(dest: Path, serial: str) -> bool:
    if list(dest.rglob("commands.json")) or list(dest.rglob("*.png")):
        return False
    junit = dest / "junit.xml"
    if not junit.is_file():
        log = dest / "maestro.log"
        if not log.is_file():
            return False
        text = log.read_text()
        return (
            f"Maestro Android driver did not start up in time on emulator [ {serial} ]" in text
            and "maestro.Maestro$Companion.android(" in text
            and "MaestroSessionManager.newSession(" in text
        )
    try:
        failures = ElementTree.parse(junit).findall(".//failure")
    except (OSError, ElementTree.ParseError):
        return False
    if len(failures) != 1:
        return False
    trace = failures[0].text or ""
    return (
        f"Device server died during 'deviceInfo' on {serial} " in trace
        and "maestro.orchestra.Orchestra.initJsEngine(" in trace
    )


def is_offline_before_first_launch(dest: Path, serial: str) -> bool:
    ledgers = list(dest.rglob("commands.json"))
    if len(ledgers) != 1:
        return False
    try:
        rows = json.loads(ledgers[0].read_text())
        launches = [
            row for row in rows if "launchAppCommand" in row["command"]
        ]
        if len(launches) != 1 or any(
            set(row["command"]) - {
                "applyConfigurationCommand", "defineVariablesCommand",
                "runFlowCommand", "launchAppCommand",
            }
            for row in rows
        ):
            return False
        launch = launches[0]["command"]["launchAppCommand"]
        meta = launches[0]["metadata"]
        if (
            set(launch) - {"appId", "launchArguments", "optional"}
            or launch.get("optional")
            or meta.get("status") != "FAILED"
            or meta.get("error", {}).get("message") !=
                f"Command failed (host:transport:{serial}): device offline"
        ):
            return False
        if dest.name == "android-bootstrap" and launch.get("appId") == PACKAGE:
            args = launch.get("launchArguments", {})
            return args in ({}, {"regressionCaptureSplash": "true"})
        _, main = yaml.safe_load_all((ROOT / "test/maestro/support/main.yaml").read_text())
        expected = main[0]["launchApp"]["arguments"]
        return {k: v for k, v in launch.get("launchArguments", {}).items() if v} == {
            k: v for k, v in expected.items() if v
        }
    except (ValueError, KeyError, TypeError, OSError):
        return False


def run_maestro(maestro_file, folder, serial, variables, command):
    name = next(yaml.safe_load_all(maestro_file.read_text()))["name"]
    dest = folder / name
    dest.mkdir()
    args = [
        "maestro",
        "--device",
        serial,
        "test",
        "--format",
        "junit",
        "--output",
        str(dest / "junit.xml"),
        "--test-output-dir",
        str(dest),
        "--debug-output",
        str(dest),
    ]
    for key, value in variables.items():
        args.extend(["-e", f"{key}={value}"])
    invocation = args + [str(maestro_file)]
    for attempt in range(3):
        try:
            command(invocation, log=dest / "maestro.log", timeout=360)
            break
        except subprocess.CalledProcessError:
            if attempt == 2 or not (
                is_driver_startup_failure(dest, serial)
                or is_offline_before_first_launch(dest, serial)
            ):
                raise
            previous = folder.parent / "transport-diagnostics" / folder.name / f"{name}-{attempt + 1}"
            previous.parent.mkdir(parents=True, exist_ok=True)
            dest.rename(previous)
            dest.mkdir()
            sdk = Path(os.environ.get("ANDROID_HOME", Path.home() / "Library/Android/sdk"))
            command([str(sdk / "platform-tools/adb"), "-s", serial, "wait-for-device"],
                    log=previous / "reconnect.log", timeout=25)
    if not junit_passed(dest / "junit.xml", name):
        raise ValueError(f"Missing passing JUnit for {name}")
    return name


def run_suite(output: Path, results: list, entries: list, *, after_bootstrap=None):
    validate_maestro()
    config = json.loads((ROOT / "test/secrets/config.local.json").read_text())
    sdk = Path(os.environ.get("ANDROID_HOME", Path.home() / "Library/Android/sdk"))
    project = "doglyad-regression-android-" + uuid.uuid4().hex[:12]
    env = {
        **os.environ,
        "ANDROID_HOME": str(sdk),
        "ANDROID_SDK_ROOT": str(sdk),
        "PATH": os.pathsep.join([str(sdk / "platform-tools"), os.environ.get("PATH", "")]),
    }

    def command(args, *, log="setup.log", data=None, timeout=180):
        with (output / log).open("ab") as stream:
            subprocess.run(
                args,
                env=env,
                stdout=stream,
                stderr=stream,
                input=data,
                timeout=timeout,
                check=True,
            )

    def read(args):
        return subprocess.check_output(args, env=env, text=True, timeout=15).strip()

    with ExitStack() as stack:
        work = Path(
            stack.enter_context(
                tempfile.TemporaryDirectory(prefix="doglyad-android-e2e-")
            )
        )
        events_dir = work / "events"
        events_dir.mkdir()
        events_dir.chmod(
            0o777
        )
        worker = events_dir / "worker"
        env.update(
            REGRESSION_FIREBASE_CREDENTIALS=str(
                Path(config["firebaseCredentials"]).expanduser().resolve()
            ),
            REGRESSION_ENCRYPTION_KEY=base64.urlsafe_b64encode(os.urandom(32)).decode(),
            REGRESSION_BACKEND_EVIDENCE_DIR=str(events_dir),
            REGRESSION_SMTP_TLS_DIR=prepare_mail_tls(work / "smtp"),
        )
        spec = yaml.safe_load((ROOT / "test/compose.yaml").read_text())
        from urllib.parse import urlsplit

        configured = json.loads(
            (ROOT / "backend/main/config/development/application.json").read_text()
        )
        legal_root_path = ROOT / "docs/legal"
        snapshot = output / "fixtures/legal"
        snapshot.mkdir(parents=True)
        origins = {
            configured["legal"][key].rstrip("/").rsplit("/", 1)[0]
            for key in ("privacyPolicyUrl", "termsAndConditionsUrl")
        }
        if len(origins) != 1 or urlsplit(next(iter(origins))).scheme != "https":
            raise ValueError("Expected a shared HTTPS origin for both public documents")
        origin = origins.pop()
        for asset in sorted(legal_root_path.rglob("*")):
            if not asset.is_file() or asset.suffix not in {".html", ".css", ".js", ".woff2"}:
                continue
            relative = asset.relative_to(legal_root_path)
            content = subprocess.check_output(
                ["curl", "--fail", "--silent", "--show-error", "--location",
                 "--proto", "=https", "--proto-redir", "=https", "--max-time", "25",
                 "--retry", "1", "--max-filesize", "2000000", origin + "/" + relative.as_posix()],
                timeout=60,
            )
            if not 0 < len(content) <= 2_000_000:
                raise ValueError("Unexpected published legal asset size")
            destination = snapshot / relative
            destination.parent.mkdir(parents=True, exist_ok=True)
            destination.write_bytes(content)
        class LegalPageHandler(SimpleHTTPRequestHandler):
            def log_message(self, *_):
                pass

        legal = ThreadingHTTPServer(
            ("127.0.0.1", 0),
            partial(LegalPageHandler, directory=str(snapshot)),
        )
        stack.callback(legal.server_close)
        legal_thread = Thread(target=legal.serve_forever, daemon=True)
        legal_thread.start()
        stack.callback(legal_thread.join)
        stack.callback(legal.shutdown)
        legal_root = f"http://10.0.2.2:{legal.server_port}"
        configured["legal"]["privacyPolicyUrl"] = legal_root + "/privacy-policy/"
        configured["legal"]["termsAndConditionsUrl"] = legal_root + "/terms-and-conditions/"
        legal_config = work / "application.json"
        legal_config.write_text(json.dumps(configured, ensure_ascii=False))
        legal_config.chmod(0o644)
        spec["services"]["backend"]["volumes"].append({
            "type": "bind", "source": str(legal_config),
            "target": "/app/config/development/application.json", "read_only": True,
        })

        with socket.socket() as listener:
            listener.bind(("127.0.0.1", 0))
            port = listener.getsockname()[1]
        spec["services"]["backend"]["ports"] = [f"127.0.0.1:{port}:8000"]
        path = work / "compose.yaml"
        path.write_text(yaml.safe_dump(spec))
        compose = [
            "docker",
            "compose",
            "--project-directory",
            str(ROOT / "test"),
            "-p",
            project,
            "-f",
            str(path),
        ]
        stack.callback(
            command,
            compose + ["down", "--volumes", "--remove-orphans", "--rmi", "local"],
            log="cleanup.log",
        )
        command(compose + ["up", "--build", "-d"], timeout=3600)
        wait_backend(port=port)
        gradle = [
            str(ANDROID / "gradlew"),
            "-p",
            str(ANDROID),
            ":DoglyadAI:assembleLocalDebug",
        ]
        stack.callback(command, gradle, log="cleanup.log", timeout=900)
        command(gradle + [f"-Plocal.BASE_URL=http://10.0.2.2:{port}/"], timeout=900)
        (apk,) = (ANDROID / "doglyadai/build/outputs/apk/local/debug").glob("*.apk")
        adb = start_device(stack, work, output, sdk, env, command, apk)
        serial = adb[-1]

        config_path = ROOT / "backend/main/config/development/application.json"
        daily_allowance = json.loads(config_path.read_text())["entitlements"]["pro"]["requestCountPerDay"]
        sql = compose + [
            "exec",
            "-T",
            "database",
            "psql",
            "-v",
            "ON_ERROR_STOP=1",
            "-v",
            f"regression_daily_allowance={daily_allowance}",
            "-U",
            "regression",
            "-d",
            "regression",
            "-tA",
        ]

        def job_status(identity):
            return read(
                sql
                + [
                    "-c",
                    f"SELECT status FROM report_generations WHERE id = '{uuid.UUID(identity)}'",
                ]
            )

        inputs_by_case = {}
        for entry in entries:
            case = entry["id"]
            print(case, flush=True)
            folder = output / case
            folder.mkdir()
            case_result = {"id": case, "status": "running", "phases": []}
            results.append(case_result)
            if case != "android-bootstrap":
                command(
                    sql,
                    data=(ROOT / "test/fixtures/subscriptions/pro.sql").read_bytes(),
                )
            count = int(read(sql + ["-c", "SELECT count(*) FROM report_generations"]))
            header = next(yaml.safe_load_all((TEST / entry["flow"]).read_text()))
            variables = {
                **header.get("env", {}),
                **entry.get("environment", {}),
                "COUNT": str(count + 1),
            }
            inputs_by_case[case] = variables
            if reference := entry.get("referenceCase"):
                for field in ("NUMBER", "PATIENT", "DESCRIPTION"):
                    variables[f"OTHER_{field}"] = inputs_by_case[reference][field]
            baseline = set(events_dir.glob("*.json"))
            worker_before = (
                arm_worker(worker, entry["worker"]) if entry.get("worker") else None
            )
            phases = [{"flow": entry["flow"]}, *entry.get("continuations", [])]

            def observed():
                return [
                    json.loads(p.read_text())
                    for p in sorted(set(events_dir.glob("*.json")) - baseline)
                ]

            for phase in phases:
                action = phase.get("action")
                if action:
                    posts = [
                        e
                        for e in observed()
                        if e["method"] == "POST"
                        and e["path"] == "/v1/ultrasound/report_generations"
                    ]
                    if len(posts) != 1:
                        raise ValueError(
                            "Expected exactly one original generation before the interruption"
                        )
                    identity = posts[0]["response"]["generationId"]
                    case_result["worker"] = verify_worker(
                        worker, worker_before, entry["worker"], identity
                    )
                    if job_status(identity) != "generating":
                        raise ValueError(
                            "Server job must still be generating at the checkpoint"
                        )
                    if action == "disconnect":
                        command(compose + ["stop", "-t", "0", "backend"])
                    elif action == "reconnect":
                        command(compose + ["start", "backend"])
                        (worker / f"release-{identity}").touch(exist_ok=False)
                        wait_backend(port=port)
                    elif action == "stopProcess":
                        pid = read(adb + ["shell", "pidof", PACKAGE])
                        command(adb + ["shell", "am", "force-stop", PACKAGE])
                        if not pid or read(adb + ["shell", f"pidof {PACKAGE} || true"]):
                            raise ValueError("App process did not stop")
                        (worker / f"release-{identity}").touch(exist_ok=False)
                        for _ in range(40):
                            if job_status(identity) == "completed":
                                break
                            time.sleep(0.25)
                        else:
                            raise ValueError(
                                "Original job did not complete while the app was stopped"
                            )
                        case_result["stoppedPid"] = pid
                        case_result["jobCompletedWhileStopped"] = identity
                case_result["activeFlow"] = phase["flow"]
                name = run_maestro(
                    TEST / phase["flow"], folder, serial, variables, command
                )
                case_result["phases"].append(name)
                del case_result["activeFlow"]
            captures = sorted(
                path.stem for path in folder.glob("**/takeScreenshot/*.png")
            )
            if captures != sorted(entry["screenshots"]):
                raise ValueError(f"Android E2E screenshots do not match {case}")
            if case != "android-bootstrap":
                expected = {
                    "examinationData": {
                        "examinationNumber": variables["NUMBER"],
                        "patientName": variables["PATIENT"],
                        "descriptionSha256": hashlib.sha256(
                            variables["DESCRIPTION"].encode()
                        ).hexdigest(),
                    },
                    "reportSections": {"conclusion": True},
                }
                evidence = verify_requests(observed(), expected, project)
                if (
                    worker_before is not None
                    and evidence["generationId"]
                    != case_result["worker"]["generationId"]
                ):
                    raise ValueError("Completed job differs from the interrupted job")
                if (
                    int(read(sql + ["-c", "SELECT count(*) FROM report_generations"]))
                    != count + 1
                ):
                    raise ValueError("Unexpected additional server job")
                save(folder / "backend-evidence.json", evidence)
            if "stoppedPid" in case_result:
                new_pid = read(adb + ["shell", "pidof", PACKAGE])
                if new_pid == case_result["stoppedPid"]:
                    raise ValueError("App process did not change after cold launch")
                case_result["restartedPid"] = new_pid
            case_result["status"] = "passed"
            print(f"{case} passed", flush=True)
            if case == "android-bootstrap" and after_bootstrap is not None:
                after_bootstrap(output, serial, command, sql, events_dir, project)


def main():
    entries = json.loads((TEST / "catalog.json").read_text())["maestro"]
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument(
        "--case",
        choices=[entry["id"] for entry in entries],
        help="Run a single case on a fresh owner after bootstrap",
    )
    selected = parser.parse_args().case
    if selected:
        required = {"android-bootstrap", selected}
        for entry in reversed(entries):
            if entry["id"] in required and entry.get("referenceCase"):
                required.add(entry["referenceCase"])
        entries = [entry for entry in entries if entry["id"] in required]
    output = (
        ROOT
        / "build/android/e2e"
        / datetime.now(timezone.utc).strftime("%Y%m%dT%H%M%S%fZ")
    )
    output.mkdir(parents=True)
    print(f"Android E2E: {output}", flush=True)
    report = {
        "status": "failed",
        "expectedCases": [entry["id"] for entry in entries],
        "cases": [],
    }
    lock = ROOT / "test/cache/android-e2e.lock"
    lock.parent.mkdir(exist_ok=True)
    try:
        with lock.open("a") as handle:
            fcntl.flock(handle, fcntl.LOCK_EX | fcntl.LOCK_NB)
            run_suite(output, report["cases"], entries)
        report["status"] = "passed"
    except (ValueError, RuntimeError, OSError, subprocess.SubprocessError) as error:
        report["error"] = str(error)
        raise
    finally:
        for case in report["cases"]:
            if case["status"] == "running":
                case["status"] = "failed"
        save(output / "report.json", report)


if __name__ == "__main__":
    main()
