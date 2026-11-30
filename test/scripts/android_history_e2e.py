"""Exercise each registered History pagination checkpoint across a real cold process start."""

from __future__ import annotations

from contextlib import contextmanager
import os
import re
import subprocess
import uuid
from pathlib import Path

import yaml
from android_catalog import ANDROID
from android_e2e import PACKAGE, run_maestro
from artifacts import dimensions, junit_passed, sha


@contextmanager
def preserved_clinical_store(shell, command):
    store = "no_backup/clinical.db"
    backup = "cache/clinical-before-" + str(uuid.uuid4())
    app = shell + ["run-as", PACKAGE]

    def checksum():
        value = subprocess.check_output(app + ["sha256sum", store], text=True, timeout=15).split()[0]
        if not re.fullmatch("[0-9a-f]{64}", value):
            raise ValueError("Invalid isolated database checksum")
        return value

    command(shell + ["am", "force-stop", PACKAGE])
    before = checksum()
    command(app + ["cp", store, backup])
    try:
        yield
    finally:
        command(shell + ["am", "force-stop", PACKAGE])
        command(app + ["mv", backup, store])
        if checksum() != before:
            raise ValueError("History did not restore the original encrypted database")


def conduct(test_root, case, output, serial, command):
    if (
        not re.fullmatch(r"emulator-[0-9]+", serial)
        or case["id"] != "e2e-history-pagination"
    ):
        raise ValueError(
            "History seed requires the isolated emulator and registered pagination case"
        )
    sdk = Path(os.environ.get("ANDROID_HOME", Path.home() / "Library/Android/sdk"))
    adb = [str(sdk / "platform-tools/adb"), "-s", serial]
    folder = output / case["id"]
    folder.mkdir()
    (test_apk,) = (
        ANDROID / "doglyadai/build/outputs/apk/androidTest/local/debug"
    ).glob("*.apk")
    command(
        adb + ["install", "-r", "-t", str(test_apk)], log=folder / "installation.log"
    )
    shell = adb + ["shell"]

    with preserved_clinical_store(shell, command):
        return capture_pages(test_root, case, output, serial, command, shell, folder, test_apk)


def capture_pages(test_root, case, output, serial, command, shell, folder, test_apk):
    def read(arguments):
        return subprocess.check_output(shell + arguments, text=True, timeout=15).strip()

    component = PACKAGE + ".test/androidx.test.runner.AndroidJUnitRunner"
    if (
        f"instrumentation:{component} (target={PACKAGE})"
        not in read(["pm", "list", "instrumentation"]).splitlines()
    ):
        raise ValueError("Unexpected instrumentation target")
    nonce = str(uuid.uuid4())
    command(shell + ["run-as", PACKAGE, "touch", "cache/regression-history-" + nonce])
    seed = folder / "seed.log"
    klass = "com.medical.doglyad.ai.tests.HistoryStoreRegressionInstrumentedTest#aFreshStoreReadsAllSeededHistoryPages"
    command(
        shell
        + [
            "am",
            "instrument",
            "-w",
            "-r",
            "-e",
            "class",
            klass,
            "-e",
            "regressionHistoryRun",
            nonce,
            component,
        ],
        log=seed,
    )
    text = seed.read_text()
    if not re.search(r"^OK \(1 test\)\s*$", text, re.M) or "FAILURES!!!" in text:
        raise ValueError("The encrypted database fixture did not pass")
    flow = test_root / case["flow"]
    header, commands = yaml.safe_load_all(flow.read_text())
    menu = "../../../maestro/support/menu.yaml"
    (split,) = [i for i, item in enumerate(commands) if item == {"runFlow": menu}]
    phases = [commands[:split], commands[split:]]
    old_pid = new_pid = None
    files = []
    images = {}
    for n, steps in enumerate(phases):
        if n:
            old_pid = read(["pidof", PACKAGE])
            if not old_pid.isdigit():
                raise ValueError("The running application has no unique PID")
            command(shell + ["am", "force-stop", PACKAGE])
            stopped = subprocess.run(
                shell + ["pidof", PACKAGE], capture_output=True, text=True, timeout=15
            )
            if stopped.returncode != 1 or stopped.stdout.strip():
                raise ValueError("The original Android process is still running")
        name = header["name"] + ("-cold" if n else "-pages")
        path = folder / (name + ".yaml")
        relocated = [
            {"runFlow": str((flow.parent / menu).resolve())}
            if item == {"runFlow": menu}
            else item
            for item in steps
        ]
        path.write_text(
            yaml.safe_dump_all(
                [{**header, "name": name}, relocated],
                allow_unicode=True,
                sort_keys=False,
            )
        )
        result = run_maestro(path, folder, serial, {"APP_ID": PACKAGE}, command)
        junit = folder / result / "junit.xml"
        (ledger,) = (folder / result).rglob("commands.json")
        if not junit_passed(junit, name):
            raise ValueError("History phase did not pass")
        files.append(
            {
                "id": name,
                "junit": str(junit.relative_to(output)),
                "junitSha256": sha(junit),
                "commands": str(ledger.relative_to(output)),
                "commandsSha256": sha(ledger),
                "flow": str(path.relative_to(output)),
                "flowSha256": sha(path),
            }
        )
        for image in (folder / result).glob("**/takeScreenshot/*.png"):
            if dimensions(image) != (1080, 2400) or image.stem in images:
                raise ValueError("Invalid or duplicate Pixel 7 capture")
            images[image.stem] = {
                "image": str(image.relative_to(output)),
                "sha256": sha(image),
            }
        if n:
            new_pid = read(["pidof", PACKAGE])
            if not new_pid.isdigit() or old_pid == new_pid:
                raise ValueError("History recovery requires a new Android process")
    if set(images) != set(case["screenshots"]):
        raise ValueError("Missing a registered pagination checkpoint")
    return {
        "id": case["id"],
        "sharedFlow": case["flow"],
        "phases": files,
        "images": images,
        "status": "passed",
        "seed": {
            "class": klass,
            "testApkSha256": sha(test_apk),
            "log": str(seed.relative_to(output)),
            "sha256": sha(seed),
        },
        "coldStart": {
            "stoppedPid": old_pid,
            "isStoppedBeforeRelaunch": True,
            "restartedPid": new_pid,
        },
    }
