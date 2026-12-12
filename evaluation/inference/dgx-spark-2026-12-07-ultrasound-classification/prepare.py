"""Freeze an unambiguous image-only breast ultrasound classification benchmark."""

from __future__ import annotations

import hashlib
import json
import time
from pathlib import Path
from typing import Any

ROOT = Path(__file__).resolve().parent
PILOT = ROOT.with_name("dgx-spark-2026-12-07-ultrasound")
LABELS = ["normal", "benign", "malignant", "uncertain"]


def _case(original: dict[str, Any]) -> dict[str, Any]:
    identifiers = original["sourceCaseIds"]
    images = [
        item
        for item in original["payload"]["messages"][0]["content"]
        if item["type"] == "image_url"
    ]
    count = len(images)
    image_ids = [f"image-{index + 1}" for index in range(count)]
    instruction = (
        "Classify each breast ultrasound image independently using visible image evidence. "
        "Choose your best image-based estimate from exactly these four labels: "
        "benign = a visible focal lesion most likely has benign characteristics; "
        "malignant = a visible focal lesion most likely has malignant characteristics; "
        "normal = no focal lesion is visible; "
        "uncertain = the image cannot support an estimate. "
        "These labels describe image-based estimates, not histological confirmation. "
        "Use normal only when you judge that no focal lesion is visible. "
        f"There are {count} images. Their imageId values in the supplied order are: "
        + ", ".join(image_ids)
        + ". Return JSON with an images array containing exactly one entry per image, "
        "in that order. Each entry must contain imageId and classification. "
        "The classification must be normal, benign, malignant, or uncertain."
    )
    schema = {
        "type": "object",
        "properties": {
            "images": {
                "type": "array",
                "minItems": count,
                "maxItems": count,
                "items": {
                    "type": "object",
                    "properties": {
                        "imageId": {"type": "string", "enum": image_ids},
                        "classification": {"type": "string", "enum": LABELS},
                    },
                    "required": ["imageId", "classification"],
                    "additionalProperties": False,
                },
            }
        },
        "required": ["images"],
        "additionalProperties": False,
    }
    return {
        "id": original["id"],
        "kind": original["kind"],
        "sourceCaseIds": identifiers,
        "payload": {
            "messages": [
                {
                    "role": "user",
                    "content": images + [{"type": "text", "text": instruction}],
                }
            ],
            "response_format": {
                "type": "json_schema",
                "json_schema": {"name": "ultrasound_classification", "schema": schema},
            },
            "temperature": 0,
            "top_p": 1,
            "top_k": 0,
            "repetition_penalty": 1,
            "seed": 42,
            "max_tokens": 48 * count + 32,
        },
    }


def main() -> int:
    if (ROOT / "cases.json").exists():
        raise FileExistsError("Frozen cases already exist; use a new study directory")
    original = json.loads((PILOT / "cases.json").read_text())
    cases = [_case(item) for item in original]
    dataset = [
        {
            key: value
            for key, value in item.items()
            if key
            in [
                "caseId",
                "image",
                "sha256",
                "width",
                "height",
                "expected",
                "verification",
            ]
        }
        for item in json.loads((PILOT / "dataset.json").read_text())
    ]
    for row in dataset:
        row["expected"] = {"classification": row["expected"]["classification"]}
    (ROOT / "cases.json").write_text(json.dumps(cases, indent=2) + "\n")
    (ROOT / "dataset.json").write_text(json.dumps(dataset, indent=2) + "\n")
    provenance = json.loads((PILOT / "provenance.json").read_text())
    provenance.update(
        frozenAt=time.time(),
        casesSha256=hashlib.sha256((ROOT / "cases.json").read_bytes()).hexdigest(),
        datasetSha256=hashlib.sha256((ROOT / "dataset.json").read_bytes()).hexdigest(),
        caseCount=len(cases),
        protocol="Image-first, classification only, all four permitted labels explicitly defined. All 256 cases retained. Same fixed eight multi-image requests. No descriptor or localization task, no prohibition on pathology inference. Same prompt and settings for all four models.",
        pilot="../dgx-spark-2026-12-07-ultrasound/protocol-review.json",
        pilotUse="The earlier multi-field protocol was interrupted after a potentially conflicting instruction was identified. Its scores are exploratory and are not pooled with this classification comparison.",
        visualBudget="Both MedGemma 2 snapshots already configure max_soft_tokens and default_output_length as 1120. Existing MedGemma engines keep their deployed processors.",
    )
    (ROOT / "provenance.json").write_text(json.dumps(provenance, indent=2) + "\n")
    print(
        json.dumps(
            {
                "cases": len(cases),
                "images": len(dataset),
                "plannedRequests": len(cases) * 4,
            }
        )
    )
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
