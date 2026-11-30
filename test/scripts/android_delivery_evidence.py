"""Compare the copied report on the disposable Pixel with the actual isolated SMTP message."""

from __future__ import annotations

import hashlib
import json
import os
from pathlib import Path
import re
import subprocess
import uuid

from android_catalog import ANDROID
from android_e2e import PACKAGE
from artifacts import sha
from delivery_evidence import verify_delivery_digest

TEST_CLASS = "com.medical.doglyad.ai.tests.ClipboardEvidenceInstrumentedTest#readsOnlyTheDoglyadReportOnTheDisposableDevice"


def clipboard(serial, folder, phase, command, *, include_report=False):
    if not re.fullmatch(r"emulator-\d+", serial) or phase not in {"before", "after"}:
        raise ValueError("Expected the disposable emulator and clipboard phase")
    sdk = Path(os.environ.get("ANDROID_HOME", Path.home() / "Library/Android/sdk"))
    adb = [str(sdk / "platform-tools/adb"), "-s", serial]
    shell = adb + ["shell"]
    if not any(
        subprocess.check_output(
            shell + ["getprop", prop], text=True, timeout=15
        ).strip()
        == "1"
        for prop in ("ro.boot.qemu", "ro.kernel.qemu")
    ):
        raise ValueError("Clipboard checks require the isolated regression emulator")
    (apk,) = (ANDROID / "doglyadai/build/outputs/apk/androidTest/local/debug").glob(
        "*.apk"
    )
    command(
        adb + ["install", "-r", "-t", str(apk)], log=folder / (phase + "-install.log")
    )
    nonce = str(uuid.uuid4())
    command(
        shell
        + [
            "run-as",
            PACKAGE,
            "touch",
            "cache/regression-clipboard-" + nonce + ".request",
        ]
    )
    log = folder / (phase + "-clipboard.log")
    command(
        shell
        + [
            "am",
            "instrument",
            "-w",
            "-r",
            "-e",
            "class",
            TEST_CLASS,
            "-e",
            "regressionClipboardRun",
            nonce,
            "-e",
            "regressionClipboardPhase",
            phase,
            "-e",
            "regressionReportVersions",
            "true" if include_report else "false",
            PACKAGE + ".test/androidx.test.runner.AndroidJUnitRunner",
        ],
        log=log,
    )
    digest = clipboard_digest(log)
    if phase == "before" and digest != hashlib.sha256(nonce.encode()).hexdigest():
        raise ValueError("The isolated clipboard did not receive the fresh case marker")
    proof = {
        "path": log.name,
        "sha256": sha(log),
        "clipboardSha256": digest,
        "phase": phase,
        "nonce": nonce,
    }
    if include_report:
        relative = "cache/regression-report-" + nonce + ".json"
        output = folder / (phase + "-report.json")
        output.write_bytes(
            subprocess.check_output(
                shell + ["run-as", PACKAGE, "cat", relative], timeout=15
            )
        )
        if sha(output) != clipboard_digest(log, "regressionReportSha256"):
            raise ValueError("Stored report changed after instrumentation")
        command(shell + ["run-as", PACKAGE, "rm", relative])
        proof.update(
            report=output.name,
            reportSha256=sha(output),
            exactClipboardSha256=clipboard_digest(
                log, "regressionClipboardExactSha256"
            ),
        )
    return proof


def clipboard_digest(log, field="regressionClipboardSha256"):
    text = log.read_text()
    matches = re.findall(
        r"^INSTRUMENTATION_STATUS: " + re.escape(field) + r"=([0-9a-f]{64})\s*$",
        text,
        re.M,
    )
    if (
        len(matches) != 1
        or not re.search(r"^OK \(1 test\)\s*$", text, re.M)
        or "FAILURES!!!" in text
    ):
        raise ValueError("Missing successful emulator clipboard observation")
    return matches[0]


def receiver(project, action):
    if not re.fullmatch(
        "doglyad-regression-android-[0-9a-f]{12}", project
    ) or action not in {"status", "fail-next"}:
        raise ValueError("Expected the isolated regression SMTP receiver")
    containers = subprocess.check_output(
        [
            "docker",
            "ps",
            "-q",
            "--filter",
            "label=com.docker.compose.project=" + project,
            "--filter",
            "label=com.docker.compose.service=mail",
        ],
        text=True,
        timeout=15,
    ).split()
    if len(containers) != 1:
        raise ValueError("Expected exactly one SMTP receiver for this run")
    output = subprocess.check_output(
        ["docker", "exec", containers[0], "python", "receiver.py", action],
        text=True,
        timeout=20,
    )
    return json.loads(output) if action == "status" else None


def check_saved(directory, expected):
    value = json.loads((directory / "smtp.json").read_text())
    for phase in ("before", "after"):
        item = value["clipboard"][phase]
        file = directory / (phase + "-clipboard.log")
        if (
            item.get("phase") != phase
            or item.get("path") != file.name
            or sha(file) != item["sha256"]
            or clipboard_digest(file) != item["clipboardSha256"]
        ):
            raise ValueError("Clipboard evidence changed after capture")
    before, after = value["clipboard"]["before"], value["clipboard"]["after"]
    if (
        before["clipboardSha256"]
        != hashlib.sha256(str(uuid.UUID(before["nonce"])).encode()).hexdigest()
        or before["clipboardSha256"] == after["clipboardSha256"]
    ):
        raise ValueError(
            "The app failed to replace the unique device marker with the report"
        )
    return verify_delivery_digest(
        value["smtpBefore"], value["smtpAfter"], after["clipboardSha256"], expected
    )


def check_versions(folder, expected):
    from report_evidence import verify_digest

    observations = json.loads((folder / "versions.json").read_text())
    snapshots = {}
    for phase in ("before", "after"):
        proof = observations[phase]
        log = folder / (phase + "-clipboard.log")
        source = folder / (phase + "-report.json")
        if (
            proof["path"] != log.name
            or proof["report"] != source.name
            or proof["phase"] != phase
            or sha(log) != proof["sha256"]
        ):
            raise ValueError("Wrong stored report observation")
        if clipboard_digest(log, "regressionReportSha256") != sha(source) or proof[
            "reportSha256"
        ] != sha(source):
            raise ValueError(
                "Version snapshot differs from its original Android observation"
            )
        if (
            clipboard_digest(log, "regressionClipboardExactSha256")
            != proof["exactClipboardSha256"]
        ):
            raise ValueError("Version clipboard observation changed")
        snapshots[phase] = json.loads(source.read_text())["report"]
    before = observations["before"]
    if (
        before["exactClipboardSha256"]
        != hashlib.sha256(str(uuid.UUID(before["nonce"])).encode()).hexdigest()
    ):
        raise ValueError(
            "The exact version check did not initialize a new clipboard marker"
        )
    return verify_digest(
        snapshots["before"],
        snapshots["after"],
        expected,
        observations["after"]["exactClipboardSha256"],
    )
