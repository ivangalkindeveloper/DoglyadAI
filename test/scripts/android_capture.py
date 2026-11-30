"""Run the complete native Android suite on a disposable emulator and capture previews."""

from __future__ import annotations

import argparse
from datetime import datetime, timezone
import fcntl
import hashlib
import json
import os
from pathlib import Path
import shutil
import signal
import socket
import subprocess
import time
import xml.etree.ElementTree as ET
from zipfile import ZipFile

from android_artifacts import android_publication
from android_catalog import ANDROID, ROOT, catalog, inventory
from artifacts import dimensions, sha


def save(path: Path, value: dict) -> None:
    path.write_text(json.dumps(value, ensure_ascii=False, indent=2) + "\n")


def configure_capture_status_bar(adb: list[str]) -> None:
    """Match the iOS capture clock and battery on the disposable device."""
    shell = [*adb, "shell"]
    broadcast = [
        *shell,
        "am",
        "broadcast",
        "-a",
        "com.android.systemui.demo",
        "-e",
        "command",
    ]
    settings = [
        [*shell, "settings", "put", "global", "sysui_demo_allowed", "1"],
        [*shell, "input", "keyevent", "KEYCODE_WAKEUP"],
        [*shell, "wm", "dismiss-keyguard"],
        [*broadcast, "enter"],
        [*broadcast, "clock", "-e", "hhmm", "0941"],
        [*broadcast, "battery", "-e", "level", "100", "-e", "plugged", "true"],
        [*broadcast, "notifications", "-e", "visible", "false"],
    ]
    for command in settings:
        try:
            result = subprocess.run(command, capture_output=True, timeout=15)
        except subprocess.TimeoutExpired:
            print(
                "System UI did not apply a capture preference before its timeout.",
                flush=True,
            )
        else:
            if result.returncode:
                print(
                    "System UI kept the device default for a capture preference.",
                    flush=True,
                )


def fingerprint(value: dict) -> str:
    return hashlib.sha256(json.dumps(value, sort_keys=True).encode()).hexdigest()


def execute(
    arguments: list[str],
    log: Path,
    environment: dict,
    timeout: int = 1800,
    input_text: str | None = None,
) -> int:
    with log.open("ab") as output:
        process = subprocess.Popen(
            arguments,
            cwd=ROOT,
            env=environment,
            stdout=output,
            stderr=subprocess.STDOUT,
            stdin=subprocess.PIPE if input_text else subprocess.DEVNULL,
            start_new_session=True,
        )
        if input_text:
            process.stdin.write(input_text.encode())
            process.stdin.close()
        started = time.monotonic()
        while process.poll() is None:
            if time.monotonic() - started > timeout:
                os.killpg(process.pid, signal.SIGTERM)
                try:
                    process.wait(timeout=20)
                except subprocess.TimeoutExpired:
                    os.killpg(process.pid, signal.SIGKILL)
                    process.wait()
                raise TimeoutError(f"{arguments[0]} exceeded {timeout}s; see {log}")
            print(f"{log.name}: {int(time.monotonic() - started)}s", flush=True)
            time.sleep(15)
        return process.returncode


def emulator_port() -> int:
    for port in range(5580, 5680, 2):
        with socket.socket() as console, socket.socket() as adb:
            try:
                console.bind(("127.0.0.1", port))
                adb.bind(("127.0.0.1", port + 1))
                return port
            except OSError:
                continue
    raise RuntimeError("No unused Android emulator port")


def capture(run: Path, sdk: Path, image: str, config: dict) -> dict:
    registered = catalog()
    save(run / "catalog.json", registered)
    before = fingerprint(registered["sourceInventory"])
    port = emulator_port()
    serial = f"emulator-{port}"
    name = "DoglyadAIRegression" + run.name
    home = run / "emulator-home"
    home.mkdir()
    environment = {
        **os.environ,
        "ANDROID_AVD_HOME": str(home),
        "ANDROID_SERIAL": serial,
        "ANDROID_HOME": str(sdk),
        "ANDROID_SDK_ROOT": str(sdk),
    }
    avdmanager = sdk / "cmdline-tools/latest/bin/avdmanager"
    adb = sdk / "platform-tools/adb"
    report = {
        "scope": "android",
        "platform": "android",
        "status": "failed",
        "runId": run.name,
        "suiteHash": fingerprint(registered),
        "catalogSha256": sha(run / "catalog.json"),
        "sourceBefore": before,
        "sourceAfter": "",
        "nativeExitCode": -1,
        "cleanupStatus": "failed",
        "cleanupErrors": [],
        "environment": {
            "isIsolated": True,
            "deviceProfile": "pixel_7",
            "serial": serial,
            "avd": name,
            "systemImage": image,
        },
        "figmaFileKey": config.get("figmaFileKey", ""),
        "figmaPageName": config.get("figmaPageName", "DoglyadAI"),
        "expectedCases": registered["nativeCases"],
        "expectedScreenshots": len(registered["images"]),
        "results": [],
        "images": [],
        "junitHashes": {},
        "coverageStatus": "incomplete",
        "coverage": {
            "modules": [{"module": name} for name in registered["moduleOrder"]],
            "scope": "Native offline behavior and full-module previews. Backend E2E, billing, physical microphone/camera and Gemini Nano quality are not verified.",
        },
    }
    emulator = None
    emulator_log = None
    try:
        if execute(
            [
                str(avdmanager),
                "create",
                "avd",
                "-n",
                name,
                "-k",
                image,
                "-d",
                "pixel_7",
            ],
            run / "environment.log",
            environment,
            120,
            "no\n",
        ):
            raise RuntimeError("Cannot create isolated Android emulator")
        ini = home / (name + ".avd/config.ini")
        values = dict(
            line.split("=", 1) for line in ini.read_text().splitlines() if "=" in line
        )
        values = {key.strip(): value.strip() for key, value in values.items()}
        values.update(
            {
                "hw.ramSize": "2048",
                "disk.dataPartition.size": "6G",
                "hw.camera.back": "emulated",
                "hw.camera.front": "none",
            }
        )
        ini.write_text(
            "\n".join(f"{key}={value}" for key, value in values.items()) + "\n"
        )
        emulator_log = (run / "emulator.log").open("wb")
        emulator = subprocess.Popen(
            [
                str(sdk / "emulator/emulator"),
                "-avd",
                name,
                "-port",
                str(port),
                "-no-window",
                "-no-audio",
                "-no-boot-anim",
                "-no-snapshot-load",
                "-no-snapshot-save",
            ],
            env=environment,
            stdout=emulator_log,
            stderr=subprocess.STDOUT,
        )
        deadline = time.monotonic() + 180
        while True:
            if emulator.poll() is not None:
                raise RuntimeError("Isolated emulator stopped before boot")
            boot = subprocess.run(
                [str(adb), "-s", serial, "shell", "getprop", "sys.boot_completed"],
                capture_output=True,
                text=True,
                timeout=10,
            )
            if boot.returncode == 0 and boot.stdout.strip() == "1":
                break
            if time.monotonic() > deadline:
                raise TimeoutError("Isolated emulator did not boot")
            time.sleep(2)
        for key in (
            "window_animation_scale",
            "transition_animation_scale",
            "animator_duration_scale",
        ):
            subprocess.run(
                [
                    str(adb),
                    "-s",
                    serial,
                    "shell",
                    "settings",
                    "put",
                    "global",
                    key,
                    "0",
                ],
                check=True,
                timeout=10,
            )
        configure_capture_status_bar([str(adb), "-s", serial])
        report["nativeExitCode"] = execute(
            [
                str(ANDROID / "gradlew"),
                "-p",
                str(ANDROID),
                "--no-daemon",
                "-Pandroid.injected.androidTest.leaveApksInstalledAfterRun=true",
                "-Pandroid.testInstrumentationRunnerArguments.doglyadCapturePixel7=true",
                "-Pandroid.testInstrumentationRunnerArguments.doglyadCaptureArchive=true",
                "-Pandroid.testInstrumentationRunnerArguments.listener=com.medical.doglyad.ai.tests.RegressionCaptureArchive",
                ":DoglyadAI:connectedLocalDebugAndroidTest",
            ],
            run / "native.log",
            environment,
        )
        outputs = ANDROID / "doglyadai/build/outputs"
        junit = sorted(
            (outputs / "androidTest-results/connected/debug/flavors/local").glob(
                "TEST-*.xml"
            )
        )
        if len(junit) != 1:
            raise ValueError(
                "Expected results from exactly one isolated Android device"
            )
        shutil.copy2(junit[0], run / "native.xml")
        report["junitHashes"] = {"native.xml": sha(run / "native.xml")}
        root = ET.parse(run / "native.xml").getroot()
        passed = {
            f"{case.get('classname')}#{case.get('name')}"
            for case in root.iter("testcase")
            if not any(
                case.find(tag) is not None for tag in ("failure", "error", "skipped")
            )
        }
        report["results"] = [
            {"id": identity, "exitCode": 0 if identity in passed else 1}
            for identity in registered["nativeCases"]
        ]
        destination = run / "screenshots"
        destination.mkdir()
        archives = list((outputs / "connected_android_test_additional_output").rglob("doglyad-captures.zip"))
        if len(archives) != 1:
            raise ValueError("Expected one completed capture archive from the disposable emulator")
        expected_files = [item["filename"] for item in registered["images"]]
        with ZipFile(archives[0]) as archive:
            if sorted(archive.namelist()) != sorted(expected_files):
                raise ValueError("The archive does not match the complete registered screenshot set")
            for image_metadata in registered["images"]:
                path = destination / (image_metadata["id"] + ".png")
                with archive.open(image_metadata["filename"]) as source, path.open("xb") as output:
                    shutil.copyfileobj(source, output)
                width, height = dimensions(path)
                report["images"].append(
                    {
                        **image_metadata,
                        "screen": image_metadata["module"],
                        "path": str(path.relative_to(run)),
                        "sha256": sha(path),
                        "width": width,
                        "height": height,
                    }
                )
        report["status"] = "passed" if report["nativeExitCode"] == 0 else "failed"
    finally:
        clean = True
        if emulator is not None and emulator.poll() is None:
            emulator.terminate()
            try:
                emulator.wait(timeout=45)
            except subprocess.TimeoutExpired:
                emulator.kill()
                emulator.wait()
                clean = False
                report["cleanupErrors"].append("Emulator required SIGKILL")
        if emulator_log:
            emulator_log.close()
        try:
            shutil.rmtree(home)
        except OSError as error:
            clean = False
            report["cleanupErrors"].append(
                f"AVD removal: {type(error).__name__}"
            )
        report["cleanupStatus"] = "passed" if clean else "failed"
        report["sourceAfter"] = fingerprint(inventory())
        if not clean or report["sourceBefore"] != report["sourceAfter"]:
            report["status"] = "failed"
        save(run / "android-report.json", report)
    return android_publication(run)


def main() -> None:
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument(
        "--sdk",
        type=Path,
        default=Path(
            os.environ.get("ANDROID_HOME", str(Path.home() / "Library/Android/sdk"))
        ),
    )
    parser.add_argument(
        "--system-image",
        default="system-images;android-36;google_apis_playstore;arm64-v8a",
    )
    parser.add_argument("--publish", action="store_true")
    args = parser.parse_args()
    config = json.loads((ROOT / "test/secrets/config.local.json").read_text())
    (ROOT / "test/cache").mkdir(exist_ok=True)
    with (ROOT / "test/cache/android-run.lock").open("w") as lock:
        fcntl.flock(lock, fcntl.LOCK_EX | fcntl.LOCK_NB)
        run = (
            ROOT
            / "build/android/runs"
            / datetime.now(timezone.utc).strftime("%Y%m%dT%H%M%SZ")
        )
        run.mkdir(parents=True, exist_ok=False)
        result = capture(run, args.sdk.resolve(), args.system_image, config)
    print(
        f"Android native suite passed: {len(result['results'])} cases, {len(result['images'])} screenshots. {run}",
        flush=True,
    )
    if args.publish:
        from figma_bridge import serve

        if not serve(run, android=True):
            raise RuntimeError(f"Figma transfer timed out; reuse {run} with --android")


if __name__ == "__main__":
    main()
