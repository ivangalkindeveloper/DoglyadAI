"""Render paired public evaluation responses for source fact review."""

from __future__ import annotations

import json
import re
from collections import defaultdict
from pathlib import Path
from typing import Any

ROOT = Path(__file__).resolve().parent
PATTERNS = {
    "side": r"\b(?:прав\w*|лев\w*|справа|слева|right|left|bilateral|both breasts|двусторонн\w*|обеих)\b",
    "nodes": r"лимф\w*|lymph\w*|\bnodes\b|adenopathy",
    "doppler": r"допплер\w*|кровоток\w*|васкуляр\w*|сосудист\w*|doppler|vascular\w*|blood flow",
    "measurement": r"\d\s*(?:мм|см|mm|cm)\b|\d\s*(?:час|o.clock)",
}


def _strings(value: Any, path: str = "") -> list[tuple[str, str]]:
    if isinstance(value, str):
        return [(path, value)]
    if isinstance(value, dict):
        return [
            item
            for key, child in value.items()
            if key != "photoId"
            for item in _strings(child, path + "." + key)
        ]
    if isinstance(value, list):
        return [
            item
            for index, child in enumerate(value)
            for item in _strings(child, path + f"[{index}]")
        ]
    return []


def main() -> int:
    cases = {
        item["id"]: item for item in json.loads((ROOT / "order-cases.json").read_text())
    }
    output = ROOT / "run-01"
    for path in sorted(output.glob("*-order.jsonl")):
        pairs: dict[str, dict[str, Any]] = defaultdict(dict)
        for line in path.read_text().splitlines():
            row = json.loads(line)
            case = cases[row["case"]]
            try:
                report = json.loads(row["content"])
            except ValueError:
                report = {"invalid": row["content"]}
            candidates = []
            for field, text in _strings(report):
                for sentence in re.split(r"(?<=[.!?])\s+|\n", text):
                    categories = [
                        name
                        for name, pattern in PATTERNS.items()
                        if re.search(pattern, sentence, re.IGNORECASE)
                    ]
                    if categories:
                        candidates.append(
                            {
                                "field": field,
                                "categories": categories,
                                "sentence": sentence,
                            }
                        )
            pairs[case["sourceCase"]][case["order"]] = {
                "case": row["case"],
                "finishReason": row.get("finishReason"),
                "report": report,
                "candidates": candidates,
            }
        lines = []
        for pair, values in pairs.items():
            case = cases[next(iter(values.values()))["case"]]
            lines += [
                "## " + pair,
                "",
                "Source: " + case["body"]["examinationData"]["examinationDescription"],
                "",
            ]
            for order, value in values.items():
                lines += [
                    "### " + order + " — " + str(value["finishReason"]),
                    "",
                    json.dumps(value["report"], ensure_ascii=False),
                    "",
                ]
        path.with_suffix(".review.md").write_text("\n".join(lines))
        path.with_suffix(".review.json").write_text(
            json.dumps(pairs, ensure_ascii=False, indent=2) + "\n"
        )
    print("Paired review artifacts updated")
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
