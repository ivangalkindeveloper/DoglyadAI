"""Record canceled OS mail actions on the disposable Android client, without sending mail."""

from __future__ import annotations

from contextlib import contextmanager
import json
import os
from pathlib import Path
import re
import subprocess
import uuid

from android_catalog import ANDROID
from android_e2e import PACKAGE
from android_delivery_evidence import receiver
from external_evidence import verify


@contextmanager
def armed_mail(serial, output, command):
    if not re.fullmatch(r"emulator-\d+", serial):
        raise ValueError("Mail evidence requires the disposable emulator")
    sdk = Path(os.environ.get("ANDROID_HOME", Path.home() / "Library/Android/sdk"))
    adb = [str(sdk / "platform-tools/adb"), "-s", serial]
    name = subprocess.check_output(
        adb + ["emu", "avd", "name"], text=True, timeout=15
    ).splitlines()[0]
    if not re.fullmatch("DoglyadE2E[0-9a-f]{10}", name):
        raise ValueError("Unexpected emulator for the regression mail receiver")
    package = PACKAGE + ".test"
    app = adb + ["shell", "run-as", package]
    nonce = str(uuid.uuid4())
    directory = "files/regression-mail/" + nonce
    (apk,) = (ANDROID / "doglyadai/build/outputs/apk/androidTest/local/debug").glob(
        "*.apk"
    )
    command(adb + ["install", "-r", "-t", str(apk)], log=output / "install.log")
    command(app + ["mkdir", "-p", directory])
    identity = subprocess.check_output(
        adb + ["shell", "dumpsys", "package", PACKAGE], text=True, timeout=20
    )
    match = re.search(r"^\s*versionName=([A-Za-z0-9.+-]+)\s*$", identity, re.M)
    if match is None:
        raise ValueError("Missing installed Android version")
    observed = {"session": nonce, "version": match[1], "events": {}}
    try:
        yield observed
    finally:
        files = subprocess.check_output(
            app + ["ls", "-1", directory], text=True, timeout=15
        ).splitlines()
        for name in sorted(files):
            if not re.fullmatch("[0-9]{20}\\.json", name):
                raise ValueError(
                    "Unexpected entry in the isolated mail receiver's session"
                )
            raw = subprocess.check_output(
                app + ["cat", directory + "/" + name], text=True, timeout=15
            )
            observed["events"][name] = json.loads(raw)
            command(app + ["rm", directory + "/" + name])
        command(app + ["rmdir", directory])


def checked(observed, expected):
    if not re.fullmatch(r"[A-Za-z0-9.+-]+", observed["version"]):
        raise ValueError("Missing checked installed Android version")
    session = str(uuid.UUID(observed["session"]))
    for key, event in observed["events"].items():
        if (
            not re.fullmatch(r"[0-9]{20}\.json", key)
            or event.get("session") != session
            or event.get("action")
            not in {"android.intent.action.VIEW", "android.intent.action.SENDTO"}
        ):
            raise ValueError(
                "The external client did not receive the expected Android mail intent"
            )
    return verify(
        {}, observed["events"], expected, delivered=observed.get("delivered", [])
    )


def delivered(project, expected):
    return (
        receiver(project, "status")["messages"]
        if any(x["kind"] == "report" for x in expected)
        else []
    )
