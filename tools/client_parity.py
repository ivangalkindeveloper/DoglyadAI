"""Check mobile contracts and record an explicitly reviewed source inventory.

This checks declarations, not runtime behavior. Behavioral coverage remains in
client/parity.json and test/android. It never rewrites application source.
"""

from __future__ import annotations

import argparse
import hashlib
import json
from pathlib import Path
import re
import sys

from android_dependencies import source_inventory as dependency_source_inventory

ROOT = Path(__file__).resolve().parents[1]
IOS = ROOT / "client/ios"
ANDROID = ROOT / "client/android"
DOMAIN = ANDROID / "doglyadai/src/main/kotlin/com/medical/doglyad/ai/domain"
BASELINE = ROOT / "client/parity-sources.json"
MATRIX = ROOT / "client/parity.json"
EXCLUDED_MODELS = {
    "DevelopmentPreviewData": "iOS preview fixtures",
    "Language": "platform locale selection",
    "UltrasoundExaminationScanPhoto": "UIImage versus encoded Android image; wire id/data checked by tests",
    "UltrasoundExaminationDraft": "flattened Android editable draft; merge semantics tested separately",
    "SubscriptionError": "platform-specific error implementation",
    "SubscriptionPurchaseOutcome": "associated-value outcome differs from platform payment adapter",
    "SubscriptionRestoreStrategy": "Android recovery uses the existing recovery endpoint",
    "SubscriptionTransactionUpdate": "Apple transaction observation has no Android StoreKit counterpart",
}


def source_inventory() -> dict[str, str]:
    result = {}
    for folder in (IOS, ANDROID):
        for path in sorted(folder.rglob("*")):
            relative = path.relative_to(ROOT)
            if path.is_symlink() or not path.is_file():
                continue
            if path.is_relative_to(ANDROID / "dependencies"):
                continue
            if any(part in {"build", ".gradle", ".cxx", ".externalNativeBuild", ".kotlin", ".idea", "Config", "Firebase", "config", "firebase", "VoiceFixtures"} for part in relative.parts):
                continue
            if path.name == "local.properties":
                continue
            if path.suffix not in {".swift", ".kt", ".kts", ".xcstrings", ".xml", ".png", ".svg", ".ttf", ".pbxproj", ".xcscheme", ".properties"} and not path.is_relative_to(ANDROID / "doglyadaispeech/native"):
                continue
            if path.is_relative_to(IOS / "DoglyadAINeuralModel/Resources"):
                continue
            result[str(relative)] = hashlib.sha256(path.read_bytes()).hexdigest()
    result.update(dependency_source_inventory(ROOT))
    return result


def swift_fields(source: str, name: str) -> list[str]:
    match = re.search(r"^struct " + re.escape(name) + r"[^\n]*\{", source, re.MULTILINE)
    if not match:
        return []
    body = source[match.end():].split("\n    init(", 1)[0]
    return re.findall(r"^    (?:(?:private|fileprivate|internal|package|public|open)(?:\(set\))? )*(?:let|var) (\w+):", body, re.MULTILINE)


def kotlin_fields(source: str) -> list[str]:
    start = source.find("constructor(")
    if start < 0:
        return []
    body = source[start:].split("\n)", 1)[0]
    return re.findall(r"\bval (\w+)\s*:", body)


def enum_cases(source: str, name: str, is_swift: bool) -> set[str]:
    if is_swift:
        match = re.search(r"enum " + re.escape(name) + r"[^\n]*\{(.*?)\n\}", source, re.S)
        if not match:
            return set()
        cases = set()
        for line in match[1].splitlines():
            value = re.match(r"    case (.+)", line)
            if value:
                for item in value[1].split(","):
                    case = re.match(r'(\w+)(?: = "([^"]+)")?', item.strip())
                    if case:
                        cases.add(case[2] or case[1])
        return cases
    match = re.search(r"enum class " + re.escape(name) + r"\s*\{(.*?)\}", source, re.S)
    if not match:
        return set()
    result = set()
    body = match[1].split(";", 1)[0].strip()
    entry = re.compile(r'\s*(?:@SerialName\(\s*"([^"]+)"\s*,?\s*\)\s*)?(\w+)\s*(?:,|$)')
    position = 0
    while position < len(body):
        value = entry.match(body, position)
        if value is None:
            raise ValueError(f"Unsupported Kotlin enum entry in {name}: {body[position:]}")
        result.add(value[1] if value[1] is not None else value[2])
        position = value.end()
    return result


def contract_errors() -> tuple[list[str], dict[str, int]]:
    errors = []
    counts = {"models": 0, "enums": 0, "localizationKeys": 0, "routes": 0}
    kotlin = {path.stem: path for path in DOMAIN.rglob("*.kt")}
    for path in sorted((IOS / "DoglyadAI/Domain").rglob("*.swift")):
        name = path.stem
        if name in EXCLUDED_MODELS or name == "UltrasoundExaminationRecentTypes":
            continue
        source = path.read_text()
        if not re.search(r"^(struct|enum) " + re.escape(name) + r"\b", source, re.M):
            continue
        if name not in kotlin:
            errors.append(f"Missing Android domain type: {name}")
            continue
        android = kotlin[name].read_text()
        if "enum " + name in source:
            left, right = enum_cases(source, name, True), enum_cases(android, name, False)
            if name == "TranscriberType":
                apple_engines = {"sfSpeechRecognizer", "speechAnalyzer"}
                if not apple_engines.issubset(left) or "speechRecognizer" not in right:
                    errors.append("TranscriberType: missing declared platform engines")
                left = left - apple_engines
                right = right - {"speechRecognizer"}
            if name == "TranscriptParserType":
                if "foundationModels" not in left or "geminiNano" not in right:
                    errors.append("TranscriptParserType: missing declared platform parser")
                left = left - {"foundationModels"}
                right = right - {"geminiNano"}
            if left != right:
                errors.append(f"Enum {name}: iOS-only={sorted(left-right)}, Android-only={sorted(right-left)}")
            counts["enums"] += 1
        else:
            left = swift_fields(source, name)
            right = kotlin_fields(android)
            if name == "UpdateConfig":
                if left != ["appleUpdateUrl"] or right != ["ruStoreUpdateUrl", "googlePlayUpdateUrl"]:
                    errors.append(f"Platform update fields: iOS={left}, Android={right}")
                counts["models"] += 1
                continue
            if name == "UltrasoundExaminationModelReport":
                left.append("generation")
            if name == "UltrasoundReportGeneration":
                left = ["status", "id", "requestData", "sequence"]
            if name == "TranscriberType":
                apple_engines = {"sfSpeechRecognizer", "speechAnalyzer"}
                if not apple_engines.issubset(left) or "speechRecognizer" not in right:
                    errors.append("TranscriberType: missing declared platform engines")
                left = left - apple_engines
                right = right - {"speechRecognizer"}
            if name == "TranscriptParserType":
                if "foundationModels" not in left or "geminiNano" not in right:
                    errors.append("TranscriptParserType: missing declared platform parser")
                left = left - {"foundationModels"}
                right = right - {"geminiNano"}
            if left != right:
                errors.append(f"Fields {name}: iOS={left}, Android={right}")
            counts["models"] += 1

    swift_keys = set(re.findall(r"^    case (\w+)", (IOS / "DoglyadAI/Application/Application/L10N/L10NKey.swift").read_text(), re.M))
    android_keys = enum_cases((ANDROID / "doglyadai/src/main/kotlin/com/medical/doglyad/ai/application/application/l10n/L10NKey.kt").read_text(), "L10NKey", False)
    if swift_keys != android_keys:
        errors.append(f"L10N mismatch: iOS-only={sorted(swift_keys-android_keys)}, Android-only={sorted(android_keys-swift_keys)}")
    counts["localizationKeys"] = len(swift_keys)
    name = "L10NParameter"
    swift_parameters = enum_cases((IOS / f"DoglyadAI/Application/Application/L10N/{name}.swift").read_text(), name, True)
    android_parameters = enum_cases((ANDROID / f"doglyadai/src/main/kotlin/com/medical/doglyad/ai/application/application/l10n/{name}.kt").read_text(), name, False)
    if swift_parameters != android_parameters:
        errors.append(f"L10N parameters: iOS-only={sorted(swift_parameters-android_parameters)}, Android-only={sorted(android_parameters-swift_parameters)}")
    counts["enums"] += 1
    for name in ("ScreenType", "SheetType", "FullScreenCoverType"):
        routes = (IOS / f"DoglyadAI/Application/Application/Router/{name}.swift").read_text()
        android = (ANDROID / f"doglyadai/src/main/kotlin/com/medical/doglyad/ai/application/application/router/{name}.kt").read_text()
        left, right = enum_cases(routes, name, True), enum_cases(android, name, False)
        if left != right:
            errors.append(f"Routes {name}: iOS-only={sorted(left-right)}, Android-only={sorted(right-left)}")
        counts["routes"] += len(left)
    for path in (ANDROID / "doglyadai/src/main/kotlin/com/medical/doglyad/ai/application/module").rglob("*Arguments.kt"):
        source = path.read_text()
        shared = {"common", "container", "router", "messager"} & set(kotlin_fields(source))
        if shared or re.search(r"\b(?:ModuleArguments|\w+RootViewModel)\b", source):
            errors.append(f"{path.stem}: route arguments must contain only module inputs; inject shared dependencies at the entry view")
    matrix = json.loads(MATRIX.read_text())
    modules = {path.stem.removesuffix("Arguments") for path in (IOS / "DoglyadAI/Application/Module").rglob("*Arguments.swift")}
    declared = {entry["iosModule"] for entry in matrix["features"]}
    if modules != declared:
        errors.append(f"Module matrix mismatch: missing={sorted(modules-declared)}, obsolete={sorted(declared-modules)}")
    for entry in matrix["features"]:
        if not entry.get("difference") or not entry.get("verification"):
            errors.append(f"Missing explicit parity/verification statement: {entry['iosModule']}")
        for path in entry["androidSources"]:
            if not (ROOT / path).is_file():
                errors.append(f"Missing Android source in matrix: {path}")
    return errors, counts


def main() -> int:
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--check", action="store_true", help="check contracts and reviewed source fingerprints")
    parser.add_argument("--record-review", action="store_true", help="record source hashes after an actual semantic review; never marks E2E passed")
    parser.add_argument("--contracts-only", action="store_true", help="check declarations while a semantic review is in progress")
    args = parser.parse_args()
    errors, counts = contract_errors()
    current = source_inventory()
    if args.record_review and not errors:
        BASELINE.write_text(json.dumps({"schemaVersion": 1, "scope": "Source review baseline; no runtime parity claim", "sources": current}, indent=2, ensure_ascii=False) + "\n")
    elif not args.contracts_only:
        previous = json.loads(BASELINE.read_text())["sources"] if BASELINE.exists() else {}
        changed = sorted(path for path in current.keys() | previous.keys() if current.get(path) != previous.get(path))
        if changed:
            errors.append(f"Semantic review required for {len(changed)} changed mobile source files:\n" + "\n".join(changed[:30]))
    print(json.dumps(counts, ensure_ascii=False))
    print("Declaration checks do not prove behavioral, visual, payment or E2E parity.")
    if errors:
        print("\n".join(errors), file=sys.stderr)
        return 1
    print("Mobile contract and requested source checks passed.")
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
