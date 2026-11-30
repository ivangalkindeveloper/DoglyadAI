"""Read native Android test registrations and semantic iOS Preview counterparts."""

from __future__ import annotations

import hashlib
import json
from pathlib import Path
import re
import sys

import yaml
from artifacts import flow_commands, screenshot_module

ROOT = Path(__file__).resolve().parents[2]
sys.path.insert(0, str(ROOT))
from tools.android_dependencies import source_inventory as dependency_source_inventory

ANDROID = ROOT / "client/android"
TEST = ROOT / "test/android"


def validate_maestro() -> int:
    entries = json.loads((TEST / "catalog.json").read_text())["maestro"]
    ids = [entry["id"] for entry in entries]
    paths = [TEST / entry["flow"] for entry in entries]
    if (
        not entries
        or len(set(ids)) != len(entries)
        or len(set(paths)) != len(entries)
        or set(paths) != set((TEST / "maestro").rglob("*.yaml"))
    ):
        raise ValueError("Android Maestro registrations must match the suite exactly")
    phases = []
    for entry, path in zip(entries, paths):
        if (
            entry.get("referenceCase")
            and entry["referenceCase"] not in ids[: ids.index(entry["id"])]
        ):
            raise ValueError(
                f"Missing earlier Android reference case for {entry['id']}"
            )
        shots = []
        files = [(path, entry["id"])]
        for stage in entry.get("continuations", []):
            if stage["action"] not in {"disconnect", "reconnect", "stopProcess"}:
                raise ValueError(f"Unknown Android E2E action: {stage}")
            phase = TEST / stage["flow"]
            phases.append(phase)
            files.append((phase, "android-" + phase.stem))
        for flow, name in files:
            commands = flow_commands(flow)
            header, _ = yaml.safe_load_all(flow.read_text())
            if (
                header.get("name") != name
                or header.get("appId") != "com.medical.doglyad.ai.local"
            ):
                raise ValueError(f"Invalid Android Maestro identity or target: {flow}")
            shots.extend(
                c["takeScreenshot"]
                for c in commands
                if isinstance(c, dict) and "takeScreenshot" in c
            )
        if shots != entry["screenshots"] or len(set(shots)) != len(shots):
            raise ValueError(
                f"Android Maestro screenshots differ from the catalog: {path}"
            )
    if len(phases) != len(set(phases)) or set(phases) != set(
        (TEST / "phases").rglob("*.yaml")
    ):
        raise ValueError("Android Maestro continuations must match the suite exactly")
    return len(entries)


def inventory() -> dict[str, str]:
    result = {}
    for folder in (
        ANDROID,
        TEST,
        ROOT / "test/fixtures",
        ROOT / "docs/legal",
        ROOT / "backend/main/mock/ru",
    ):
        for path in sorted(folder.rglob("*")):
            relative = path.relative_to(ROOT)
            if (
                not path.is_file()
                or path.is_relative_to(ANDROID / "dependencies")
                or set(relative.parts)
                & {
                    "build",
                    ".gradle",
                    ".kotlin",
                    ".cxx",
                    ".externalNativeBuild",
                    "Config",
                    "Firebase",
                    "config",
                    "firebase",
                    "secrets",
                    "__pycache__",
                }
                or path.name == "local.properties"
            ):
                continue
            result[str(relative)] = hashlib.sha256(path.read_bytes()).hexdigest()
    result.update(dependency_source_inventory(ROOT))
    dependency_tool = ROOT / "tools/android_dependencies.py"
    result[str(dependency_tool.relative_to(ROOT))] = hashlib.sha256(
        dependency_tool.read_bytes()
    ).hexdigest()
    for path in sorted((ROOT / "test/scripts").glob("android_*.py")):
        result[str(path.relative_to(ROOT))] = hashlib.sha256(
            path.read_bytes()
        ).hexdigest()
    for path in [
        ROOT / "test/functional.json",
        *sorted((ROOT / "client/ios/DoglyadAI").rglob("*Preview.swift")),
    ]:
        result[str(path.relative_to(ROOT))] = hashlib.sha256(
            path.read_bytes()
        ).hexdigest()
    return result


def validate_functional_anchors(functional: dict, captures: list[dict]) -> None:
    ios_shots = {}
    for case in [functional["bootstrap"], *functional["cases"]]:
        for step in case["screenshots"]:
            if step in ios_shots:
                raise ValueError(f"Ambiguous iOS screenshot step: {step}")
            ios_shots[step] = {
                "kind": "functional",
                "caseId": case["id"],
                "module": screenshot_module(case, step),
                "state": step,
            }
    seen = set()
    for capture in captures:
        step = capture["state"]
        anchor = capture["iosAnchor"]
        if (
            step in seen
            or ios_shots.get(step) != anchor
            or capture["module"] != anchor["module"]
        ):
            raise ValueError(f"Invalid or duplicated Android functional anchor: {step}")
        seen.add(step)


def catalog() -> dict:
    previews = {}
    for path in sorted((ANDROID / "doglyadai/src/debug").rglob("*Preview.kt")):
        for title, function in re.findall(
            r'@Preview\(\s*name\s*=\s*"([^"]+)"[\s\S]*?fun (\w+)\(', path.read_text()
        ):
            if function in previews:
                raise ValueError(f"Duplicate Preview function: {function}")
            previews[function] = {
                "module": path.stem.removesuffix("Preview"),
                "state": title,
                "source": str(path.relative_to(ROOT)),
            }
    registry = (TEST / "instrumented/ScanPreviewInstrumentedTest.kt").read_text()
    registered = re.findall(r"(\d+) -> (\w+Preview\d+)\(\)", registry)
    if not registered or len({number for number, _ in registered}) != len(registered):
        raise ValueError("Preview registrations must be nonempty and unique")
    ios = {}
    for path in (ROOT / "client/ios/DoglyadAI").rglob("*Preview.swift"):
        module = path.stem.removesuffix("Preview")
        ios[module] = {
            re.sub(r"^\d+\s+", "", title)
            for title in re.findall(r'#Preview\(\s*"([^"]+)"', path.read_text())
        }
    images = []
    for number, function in registered:
        entry = previews[function]
        state = re.sub(r"^\d+\s+", "", entry["state"])
        if entry["module"] == "SubscriptionPaywall":
            state = re.sub(r"\bPurchasing\b", "PurchasingOrRestoring", state)
        anchor_state = state
        variant = {}
        if (
            entry["module"] == "NewVersion"
            and state == "NewVersionDefaultState UnknownStore"
        ):
            anchor_state = "NewVersionDefaultState MandatoryUpdate"
            variant = {"platformVariant": "unknownStore"}
        if entry["module"] == "SelectTranscriber":
            if "WhisperKitUnavailable" in state:
                anchor_state = state.replace("WhisperKitUnavailable", "AvailableTranscribers")
                variant = {"platformVariant": "whisperKitUnavailable"}
            elif "LocalEnginesUnavailable" in state:
                anchor_state = state.replace("LocalEnginesUnavailable", "LocalEngineUnavailable")
                variant = {"platformVariant": "localEnginesUnavailable"}
        if anchor_state not in ios.get(entry["module"], set()):
            raise ValueError(
                f"No semantic iOS Preview: {entry['module']} / {anchor_state}"
            )
        images.append(
            {
                **entry,
                **variant,
                "id": f"android-preview-{entry['module']}-{hashlib.sha256(state.encode()).hexdigest()[:10]}",
                "number": int(number),
                "filename": f"scan-select-{number}.png",
                "kind": "render",
                "platform": "android",
                "locale": "ru",
                "previewScope": "module",
                "function": function,
                "nativeCase": "com.medical.doglyad.ai.tests.ScanPreviewInstrumentedTest#fixedPreviewRendersAndScrollEndReachesItsActualBottom[case "
                + number
                + "]",
                "iosAnchor": {
                    "kind": "render",
                    "module": entry["module"],
                    "state": anchor_state,
                },
            }
        )
    native = []
    for path in sorted((TEST / "instrumented").glob("*Test.kt")):
        if path.stem == "ScanPreviewInstrumentedTest":
            native.extend(image["nativeCase"] for image in images)
            continue
        source = path.read_text()
        package = re.search(r"^package (\S+)", source, re.MULTILINE)
        if not package:
            raise ValueError(f"Missing test package: {path}")
        for method in re.findall(r"@Test\s+fun (\w+)\(", source):
            native.append(f"{package[1]}.{path.stem}#{method}")
    if not native or len(native) != len(set(native)):
        raise ValueError("Native registrations must be nonempty and unique")
    functional = json.loads((ROOT / "test/functional.json").read_text())
    captures = json.loads((TEST / "screenshots.json").read_text())["images"]
    validate_functional_anchors(functional, captures)
    registered_captures = {}
    for path in sorted((TEST / "instrumented").glob("*Test.kt")):
        for method, body in re.findall(
            r"@Test\s+fun (\w+)\(\)(.*?)(?=@Test|\Z)", path.read_text(), re.DOTALL
        ):
            for name in re.findall(
                r'RegressionCapture\.save\(\s*compose\s*,\s*"([^"]+)"\s*,?\s*\)', body
            ):
                if name in registered_captures:
                    raise ValueError(f"Duplicate functional capture: {name}")
                registered_captures[name] = (
                    f"com.medical.doglyad.ai.tests.{path.stem}#{method}"
                )
    if set(registered_captures) != {entry["state"] for entry in captures}:
        raise ValueError(
            "Functional screenshot inventory differs from native assertions"
        )
    for entry in captures:
        if (
            registered_captures[entry["state"]] != entry["nativeCase"]
            or entry["nativeCase"] not in native
        ):
            raise ValueError(
                f"Functional screenshot has no registered native/iOS counterpart: {entry['id']}"
            )
        images.append(
            {**entry, "kind": "functional", "platform": "android", "locale": "ru"}
        )
    return {
        "schemaVersion": 1,
        "platform": "android",
        "nativeCases": sorted(native),
        "images": images,
        "sourceInventory": inventory(),
        "moduleOrder": functional["moduleOrder"],
    }


if __name__ == "__main__":
    flows = validate_maestro()
    value = catalog()
    print(
        f"Android: {flows} Maestro definitions, {len(value['nativeCases'])} native cases, {sum(image['kind'] == 'render' for image in value['images'])} full-module previews, {sum(image['kind'] == 'functional' for image in value['images'])} functional captures"
    )
