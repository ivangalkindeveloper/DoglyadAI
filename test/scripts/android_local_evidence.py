"""Verify aggregate persisted state on the suite's disposable Pixel before and after a UI case."""

from __future__ import annotations

import json
import os
from pathlib import Path
import re
import subprocess
import uuid

from android_catalog import ANDROID
from android_e2e import PACKAGE
from artifacts import sha

TEST_CLASS = "com.medical.doglyad.ai.tests.LocalEvidenceInstrumentedTest#readsPersistedGroupsWithoutExportingFieldValues"
GROUPS = {"reports", "templates", "draft", "settings"}


def snapshot(serial, folder, phase, command, *, legal_date=None):
    if not re.fullmatch(r"emulator-\d+", serial) or phase not in {"before", "after"}:
        raise ValueError(
            "Expected the suite's disposable emulator and a local evidence phase"
        )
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
        raise ValueError("Local evidence is limited to the regression emulator")
    (test_apk,) = (
        ANDROID / "doglyadai/build/outputs/apk/androidTest/local/debug"
    ).glob("*.apk")
    command(
        adb + ["install", "-r", "-t", str(test_apk)],
        log=folder / f"local-{phase}-install.log",
    )
    app = shell + ["run-as", PACKAGE]
    nonce = str(uuid.uuid4())
    prefix = "cache/regression-local-" + nonce
    extra = []
    if legal_date:
        avd = subprocess.check_output(
            adb + ["emu", "avd", "name"], text=True, timeout=15
        ).splitlines()[0]
        if not re.fullmatch(r"DoglyadE2E[0-9a-f]{10}", avd):
            raise ValueError(
                "Changing legal consent requires the runner's disposable emulator"
            )
        extra = [
            "-e",
            "regressionConsentPhase",
            phase,
            "-e",
            "regressionConsentDate",
            legal_date,
        ]
    command(app + ["touch", prefix + ".request"])
    log = folder / ("local-" + phase + ".log")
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
            "regressionLocalEvidenceRun",
            nonce,
            *extra,
            PACKAGE + ".test/androidx.test.runner.AndroidJUnitRunner",
        ],
        log=log,
    )
    if (
        not re.search(r"^OK \(1 test\)\s*$", log.read_text(), re.M)
        or "FAILURES!!!" in log.read_text()
    ):
        raise ValueError("The local snapshot instrumentation did not pass")
    content = subprocess.check_output(app + ["cat", prefix + ".json"], timeout=15)
    snapshot_file = folder / f"local-{phase}.json"
    snapshot_file.write_bytes(content)
    checksum = sha(snapshot_file)
    validate_native_digest(log, checksum)
    value = json.loads(content)
    command(app + ["rm", prefix + ".json"])
    validate_snapshot(value)
    if legal_date:
        validate_consent(log, phase, legal_date)
    return value, {
        "snapshot": snapshot_file.name,
        "snapshotSha256": checksum,
        "log": log.name,
        "logSha256": sha(log),
        "testApkSha256": sha(test_apk),
        "class": TEST_CLASS,
    }


def validate_snapshot(value):
    if set(value) != GROUPS | {
        "presentPreferences",
        "settingsAIValues",
        "draftPhotoAspects",
    }:
        raise ValueError("Unexpected local snapshot groups")
    preferences = value["presentPreferences"]
    if (
        not isinstance(preferences, list)
        or sorted(set(preferences)) != preferences
        or set(preferences)
        - {
            "settingsAI",
            "userEmail",
            "isRecommendationsIncluded",
            "isPhotoRemarks",
            "isDescriptionRemarks",
            "isRemarksVisible",
            "isOnBoardingCompleted",
            "acceptedLegalDocumentDate",
            "selectedUltrasoundExaminationTemplateId",
        }
    ):
        raise ValueError("Unexpected preference key in local evidence")
    if (
        set(value["settingsAIValues"])
        != {"selectedNeuralModelId", "isMarkdown", "temperature", "maxTokens"}
        or not isinstance(value["draftPhotoAspects"], list)
        or set(value["draftPhotoAspects"]) - {"square", "landscape", "portrait"}
    ):
        raise ValueError("Invalid AI settings or draft photo inventory")
    for key in GROUPS:
        group = value[key]
        if (
            set(group) != {"count", "sha256"}
            or type(group["count"]) is not int
            or group["count"] < 0
            or not re.fullmatch(r"[0-9a-f]{64}", group["sha256"])
        ):
            raise ValueError("Invalid local snapshot count or digest")


def validate_native_digest(log, checksum):
    matches = re.findall(
        r"^INSTRUMENTATION_STATUS: regressionSnapshotSha256=([0-9a-f]{64})\s*$",
        log.read_text(),
        re.M,
    )
    if matches != [checksum]:
        raise ValueError(
            "Snapshot data differs from the Android instrumentation result"
        )


def validate_consent(log, phase, expected):
    from datetime import datetime, timedelta

    lines = re.findall(
        r"^INSTRUMENTATION_STATUS: regressionConsentEvidence=(.+)$",
        log.read_text(),
        re.M,
    )
    if len(lines) != 1 or phase not in {"before", "after"}:
        raise ValueError("Missing the device's legal version evidence")
    observed, original, resulting = lines[0].strip().split("|")
    date = datetime.fromisoformat(expected.replace("Z", "+00:00"))
    final = date - timedelta(days=1) if phase == "before" else date
    original_date = datetime.fromisoformat(original.replace("Z", "+00:00"))
    resulting_date = datetime.fromisoformat(resulting.replace("Z", "+00:00"))
    if (
        observed != phase
        or date.tzinfo is None
        or original_date != date
        or resulting_date != final
    ):
        raise ValueError(
            "The prior legal version or the saved reacceptance date is incorrect"
        )
