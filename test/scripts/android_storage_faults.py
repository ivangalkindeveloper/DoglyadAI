"""Apply a real storage failure only across the registered UI actions on our disposable Pixel."""

from __future__ import annotations

from contextlib import contextmanager
import json
import os
from pathlib import Path
import re
import subprocess

import yaml
from android_capture import save
from android_e2e import PACKAGE, run_maestro
from artifacts import sha

STORE = "no_backup/clinical.db"
FAULTS = {
    "e2e-legalupdate-accept-retry": [
        ("write", {"tapOn": {"id": "legalUpdate.accept"}}, "LegalUpdate-save-failed")
    ],
    "e2e-menu-history-summary-retry": [
        ("read", {"tapOn": {"id": "scan.settings"}}, "Menu-history-summary-unavailable")
    ],
    "e2e-selecttemplate-type-filter-failure": [
        ("read", {"tapOn": {"id": "scan.template"}}, "Scan-template-list-read-failed")
    ],
    "e2e-worksettings-save-failure": [
        ("write", {"tapOn": {"text": "^Сохранить$"}}, "WorkSettings-save-failed")
    ],
    "e2e-settingsai-save-failure": [
        ("write", {"tapOn": {"text": "^Сохранить$"}}, "SettingsAI-save-failed")
    ],
    "e2e-templateadd-save-failure": [
        ("write", {"tapOn": {"text": "^Сохранить$"}}, "TemplateAdd-save-failed")
    ],
    "e2e-templatelist-load-failure": [
        (
            "read",
            {"tapOn": {"text": "^Шаблоны протоколов$"}},
            "TemplateList-load-failed",
        )
    ],
    "e2e-templateedit-failures": [
        ("read", {"tapOn": "^Retry template$"}, "TemplateEdit-load-failed"),
        ("write", {"tapOn": "^Сохранить$"}, "TemplateEdit-save-failed"),
    ],
}


def phase_plan(name, steps):
    plan = []
    start = 0
    for mode, action, screenshot in FAULTS[name]:
        stop = steps.index({"takeScreenshot": screenshot}, start) + 1
        begin = max(i for i in range(start, stop) if steps[i] == action)
        if begin > start:
            plan.append(("normal", steps[start:begin]))
        plan.append((mode, steps[begin:stop]))
        start = stop
    if start < len(steps):
        plan.append(("normal", steps[start:]))
    return plan


def relocate(value, parent, *, must_exist=True):
    if isinstance(value, list):
        return [relocate(item, parent, must_exist=must_exist) for item in value]
    if not isinstance(value, dict):
        return value
    translated = {
        k: relocate(v, parent, must_exist=must_exist) for k, v in value.items()
    }
    tap = translated.get("tapOn")
    if isinstance(tap, (dict, str)) and any(
        tap == action["tapOn"] for cases in FAULTS.values() for _, action, _ in cases
    ):
        selector = {"text": tap} if isinstance(tap, str) else tap
        translated["tapOn"] = {**selector, "waitToSettleTimeoutMs": 100}
    if isinstance(target := translated.get("runFlow"), str):
        translated["runFlow"] = str((parent / target).resolve(strict=must_exist))
    elif isinstance(target, dict) and "file" in target:
        target["file"] = str((parent / target["file"]).resolve(strict=must_exist))
    return translated


@contextmanager
def storage_fault(serial, mode, command, path):
    sdk = Path(os.environ.get("ANDROID_HOME", Path.home() / "Library/Android/sdk"))
    if not re.fullmatch(r"emulator-\d+", serial) or mode not in {"read", "write"}:
        raise ValueError(
            "Expected a local regression emulator and a registered storage fault"
        )
    adb = [str(sdk / "platform-tools/adb"), "-s", serial]

    def read(argv):
        return subprocess.check_output(argv, text=True, timeout=15).strip()

    if not re.fullmatch(
        r"DoglyadE2E[0-9a-f]{10}", read(adb + ["emu", "avd", "name"]).splitlines()[0]
    ):
        raise ValueError("Storage faults are limited to the owned Android E2E device")
    app = adb + ["shell", "run-as", PACKAGE]
    target = STORE if mode == "read" else "no_backup"

    def stat():
        return read(app + ["stat", "-c", "%a", target])

    def digest():
        return read(app + ["sha256sum", STORE]).split()[0]

    previous = stat()
    if not re.fullmatch("[0-7]{3,4}", previous):
        raise ValueError("Unknown original storage mode")
    masked = format(int(previous, 8) & ~(0o444 if mode == "read" else 0o222), "o")
    before = digest()
    if not re.fullmatch("[0-9a-f]{64}", before) or int(masked, 8) == int(previous, 8):
        raise ValueError("The requested Android I/O fault would have no effect")
    proof = {"mode": mode, "target": target, "original": previous, "before": before}
    try:
        command(app + ["chmod", masked, target])
        proof["restricted"] = stat()
        if int(proof["restricted"], 8) != int(masked, 8):
            raise ValueError("The application storage restriction was not applied")
        yield
    finally:
        command(app + ["chmod", previous, target])
        proof.update(restored=stat(), after=digest())
        save(path, proof)
        verify_fault(proof, mode)


def verify_fault(value, mode):
    if mode not in {"read", "write"}:
        raise ValueError("Unknown Android storage operation")
    required = STORE if mode == "read" else "no_backup"
    if (
        value["mode"] != mode
        or value["target"] != required
        or not re.fullmatch("[0-7]{3,4}", value["original"])
        or not re.fullmatch("[0-7]{1,4}", value["restricted"])
        or value["restored"] != value["original"]
        or int(value["original"], 8) == int(value["restricted"], 8)
        or int(value["restricted"], 8)
        != (int(value["original"], 8) & ~(0o444 if mode == "read" else 0o222))
        or not re.fullmatch("[0-9a-f]{64}", value["before"])
        or value["before"] != value["after"]
    ):
        raise ValueError(
            "The failed Android I/O changed clinical data or left the wrong file mode"
        )


def conduct(test_root, case, output, serial, command, local_before):
    from android_shared_e2e import phase_files, image_files

    name = case["id"]
    variables = {"APP_ID": PACKAGE}
    if name == "e2e-menu-history-summary-retry":
        catalog = json.loads((test_root / "fixtures/development/ru.json").read_text())
        strings = (
            catalog["localization"]["strings"]
            if "localization" in catalog
            else catalog["strings"]
        )
        variables["EXPECTED_HISTORY_SUMMARY"] = strings[
            "menuHistoryDescription"
        ].replace("{count}", str(local_before["reports"]["count"]))

    folder = output / name
    folder.mkdir(exist_ok=True)
    flow = test_root / case["flow"]
    original = folder / "original-flow.yaml"
    original.write_bytes(flow.read_bytes())
    header, steps = yaml.safe_load_all(original.read_text())
    phases = []
    faults = []
    photos = {}
    for number, (mode, actions) in enumerate(phase_plan(name, steps), 1):
        label = f"{name}-{number}-{mode}"
        path = folder / (label + ".yaml")
        path.write_text(
            yaml.safe_dump_all(
                [{**header, "name": label}, relocate(actions, flow.parent)],
                allow_unicode=True,
                sort_keys=False,
            )
        )

        def execute():
            if run_maestro(path, folder, serial, variables, command) != label:
                raise ValueError("Incorrect Android fault-phase name")

        if mode == "normal":
            execute()
        else:
            receipt = folder / (label + "-storage.json")
            with storage_fault(serial, mode, command, receipt):
                execute()
            faults.append(
                {
                    "phase": label,
                    "mode": mode,
                    "path": str(receipt.relative_to(output)),
                    "sha256": sha(receipt),
                }
            )
        phase = phase_files(folder / label, label, output)
        phase.update(flow=str(path.relative_to(output)), flowSha256=sha(path))
        phases.append(phase)
        steps_here = [a["takeScreenshot"] for a in actions if "takeScreenshot" in a]
        photos.update(image_files(folder / label, steps_here, output))
    return {
        "id": name,
        "status": "passed",
        "sharedFlow": case["flow"],
        "phases": phases,
        "images": photos,
        "originalFlow": {
            "path": str(original.relative_to(output)),
            "sha256": sha(original),
            "parent": str(flow.parent.resolve()),
        },
        "storageFaults": faults,
    }
