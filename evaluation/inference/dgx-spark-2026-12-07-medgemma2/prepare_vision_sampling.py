"""Prepare repeated six-image probes and a control with six distinct image hashes."""

from __future__ import annotations

import base64
import copy
import io
import json
from pathlib import Path

from PIL import Image


def main() -> int:
    root = Path(__file__).resolve().parent
    original = next(
        item
        for item in json.loads((root / "cases.json").read_text())
        if item["id"] == "vision-6"
    )
    cases = []
    for temperature in (0.3, 1.0):
        for seed in (7, 42, 99, 123, 2026):
            case = copy.deepcopy(original)
            case["id"] = f"vision-6-temperature-{temperature}-seed-{seed}"
            case["payload"].update(
                temperature=temperature,
                top_p=0.95 if temperature == 1 else 1,
                top_k=64 if temperature == 1 else 0,
                seed=seed,
                cache_salt=case["id"],
            )
            cases.append(case)
    images = []
    for colour in (
        (255, 0, 0),
        (0, 0, 255),
        (240, 0, 0),
        (0, 0, 240),
        (225, 0, 0),
        (0, 0, 225),
    ):
        buffer = io.BytesIO()
        Image.new("RGB", (896, 896), colour).save(buffer, format="JPEG", quality=95)
        images.append(
            {
                "type": "image_url",
                "image_url": {
                    "url": "data:image/jpeg;base64,"
                    + base64.b64encode(buffer.getvalue()).decode()
                },
            }
        )
    for order in ("text-first", "images-first"):
        case = copy.deepcopy(original)
        case["id"] = f"vision-6-distinct-images-{order}"
        text = case["payload"]["messages"][0]["content"][:1]
        case["payload"]["messages"][0]["content"] = (
            text + images if order == "text-first" else images + text
        )
        case["payload"]["cache_salt"] = case["id"]
        cases.append(case)
    (root / "cases-vision-sampling.json").write_text(
        json.dumps(cases, ensure_ascii=False, indent=2) + "\n"
    )
    print(
        json.dumps(
            {
                "cases": len(cases),
                "uniqueImages": len({image["image_url"]["url"] for image in images}),
            }
        )
    )
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
