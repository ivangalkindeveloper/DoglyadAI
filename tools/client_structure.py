"""Inventory native source counterparts without claiming behavioral equivalence."""

from __future__ import annotations

import argparse
import json
from pathlib import Path
import re

ROOT = Path(__file__).resolve().parents[1]
MODULES = {
    "DoglyadAI": ("DoglyadAI", "com/medical/doglyad/ai"),
    "DoglyadAIUI": ("DoglyadAIUI", "com/medical/doglyad/ai/ui"),
    "DoglyadAIDatabase": ("DoglyadAIDatabase", "com/medical/doglyad/ai/database"),
    "DoglyadAINetwork": ("DoglyadAINetwork", "com/medical/doglyad/ai/network"),
    "DoglyadAICamera": ("DoglyadAICamera", "com/medical/doglyad/ai/camera"),
    "DoglyadAISpeech": ("DoglyadAISpeech", "com/medical/doglyad/ai/speech"),
    "DoglyadAINeuralModel": ("DoglyadAINeuralModel", "com/medical/doglyad/ai/neuralmodel"),
}


def kotlin_method_names(source: str) -> set[str]:
    """Include extension receivers; this remains a name inventory, not a parser."""
    return set(re.findall(
        r"\bfun\s+(?:<[^>]*>\s*)?(?:[\w.<>,? \t]+\.)?(\w+)\s*\(",
        source,
    ))


def _inventory() -> dict:
    modules = {}
    for name, (android_module, package) in MODULES.items():
        ios = ROOT / "client/ios" / name
        android_source = ROOT / "client/android" / android_module.lower() / "src"
        android_roots = [android_source / source_set / "kotlin" / package for source_set in ("main", "debug")]
        swift_files = sorted(p for p in ios.rglob("*.swift") if "Resources" not in p.relative_to(ios).parts)
        kotlin_files = sorted(path for root in android_roots for path in root.rglob("*.kt"))
        logical_paths = {path: path.relative_to(root) for root in android_roots for path in root.rglob("*.kt")}
        by_name = {}
        for path in kotlin_files:
            by_name.setdefault(path.stem, []).append(path)
        missing = []
        misplaced = []
        methods = []
        for source in swift_files:
            relative = source.relative_to(ios)
            counterpart_name = source.stem.removesuffix("Protocol") + "Interface" if source.stem.endswith("Protocol") else source.stem
            expected = Path(*(part.lower() for part in relative.parent.parts)) / (counterpart_name + ".kt")
            counterparts = by_name.get(counterpart_name, [])
            if not counterparts:
                missing.append(str(relative))
                continue
            if not any(logical_paths[path] == expected for path in counterparts):
                misplaced.append({"ios": str(relative), "android": [str(p.relative_to(android_source)) for p in counterparts]})
            if len(counterparts) != 1:
                continue
            ios_methods = set(re.findall(r"\bfunc\s+(\w+)\s*(?:<[^>]*>)?\s*\(", source.read_text()))
            android_methods = kotlin_method_names(counterparts[0].read_text())
            if ios_methods - android_methods:
                methods.append({"ios": str(relative), "missingNames": sorted(ios_methods - android_methods)})
        modules[name] = {
            "iosFiles": len(swift_files),
            "androidFiles": len(kotlin_files),
            "androidSourceSets": {root.relative_to(android_source).parts[0]: len(list(root.rglob("*.kt"))) for root in android_roots},
            "missingCounterparts": missing,
            "differentPaths": misplaced,
            "methodNamesToReview": methods,
            "androidOnlyFiles": [str(p.relative_to(android_source)) for p in kotlin_files if p.stem not in {s.stem.removesuffix("Protocol") + "Interface" if s.stem.endswith("Protocol") else s.stem for s in swift_files}],
        }
    return {"schemaVersion": 1, "scope": "Source inventory only; platform differences require individual review; behavior is unverified", "modules": modules}


def main() -> int:
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--report", type=Path, help="write the complete inventory as JSON")
    parser.add_argument("--check", action="store_true", help="fail when counterparts or matching paths are missing")
    args = parser.parse_args()
    report = _inventory()
    if args.report:
        args.report.parent.mkdir(parents=True, exist_ok=True)
        args.report.write_text(json.dumps(report, ensure_ascii=False, indent=2) + "\n")
    is_incomplete = False
    for name, module in report["modules"].items():
        missing = len(module["missingCounterparts"])
        misplaced = len(module["differentPaths"])
        method_reviews = len(module["methodNamesToReview"])
        is_incomplete |= missing > 0 or misplaced > 0
        print(f"{name}: iOS={module['iosFiles']}, Android={module['androidFiles']}, missing={missing}, differentPaths={misplaced}, methodReviews={method_reviews}")
    print("Matching names and paths do not establish equivalent implementations.")
    return int(args.check and is_incomplete)


if __name__ == "__main__":
    raise SystemExit(main())
