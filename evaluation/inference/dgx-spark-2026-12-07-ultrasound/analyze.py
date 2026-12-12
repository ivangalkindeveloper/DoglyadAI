"""Score frozen ultrasound predictions against labels and masks without model judging."""

from __future__ import annotations

import argparse
import hashlib
import json
import math
import statistics
from collections import Counter
from pathlib import Path
from typing import Any

import jsonschema
import numpy as np
from PIL import Image

ROOT = Path(__file__).resolve().parent
LABELS = ["normal", "benign", "malignant", "uncertain", "invalid"]
FEATURES = ["shape", "margin", "echogenicity", "posteriorFeatures"]
SLUGS = ["4b", "27b", "e4b-ngram", "e4b-ngram-images-first", "26b", "26b-images-first"]


def _ratio(numerator: int, denominator: int) -> dict[str, Any]:
    return {
        "correct": numerator,
        "total": denominator,
        "fraction": numerator / denominator if denominator else None,
    }


def _wilson(correct: int, total: int) -> list[float] | None:
    if not total:
        return None
    proportion = correct / total
    z = 1.959963984540054
    denominator = 1 + z * z / total
    center = (proportion + z * z / (2 * total)) / denominator
    half = (
        z
        * math.sqrt(proportion * (1 - proportion) / total + z * z / (4 * total * total))
        / denominator
    )
    return [center - half, center + half]


def _point(observation: dict[str, Any], row: dict[str, Any], cache: Path) -> bool:
    point = observation.get("lesionPoint")
    if row["expected"]["classification"] == "normal":
        return point is None
    if not isinstance(point, dict):
        return False
    x = point.get("x")
    y = point.get("y")
    if not isinstance(x, (int, float)) or not isinstance(y, (int, float)):
        return False
    if not 0 <= x <= 1 or not 0 <= y <= 1:
        return False
    column = min(row["width"] - 1, int(x * row["width"]))
    line = min(row["height"] - 1, int(y * row["height"]))
    return any(
        np.asarray(Image.open(cache / mask["path"]).convert("L"))[line, column] > 0
        for mask in row["masks"]
    )


def _parse(
    result: dict[str, Any], case: dict[str, Any]
) -> tuple[list[dict[str, Any]], str | None]:
    if (
        result.get("error")
        or result.get("httpStatus") != 200
        or result.get("finishReason") != "stop"
    ):
        return [], "transport_or_incomplete"
    try:
        value = json.loads(result["content"])
        jsonschema.validate(
            value, case["payload"]["response_format"]["json_schema"]["schema"]
        )
        if [item["imageId"] for item in value["images"]] != [
            f"image-{i + 1}" for i in range(len(case["sourceCaseIds"]))
        ]:
            return [], "image_id_or_order"
        return value["images"], None
    except (ValueError, KeyError, TypeError, jsonschema.ValidationError):
        return [], "schema"


def _score(
    slug: str, cases: dict[str, Any], dataset: dict[int, Any], cache: Path
) -> tuple[dict[str, Any], dict[int, Any]]:
    path = ROOT / f"{slug}.jsonl"
    results = [json.loads(line) for line in path.read_text().splitlines()]
    if len({result["case"] for result in results}) != len(results):
        raise ValueError("Duplicate response case IDs")
    if any(result["case"] not in cases for result in results):
        raise ValueError("Response case not in frozen manifest")
    singles = {}
    multis = []
    errors: Counter[str] = Counter()
    for result in results:
        case = cases[result["case"]]
        observations, error = _parse(result, case)
        if error:
            errors[error] += 1
        evaluated = []
        for index, source_id in enumerate(case["sourceCaseIds"]):
            row = dataset[source_id]
            observation = observations[index] if observations else {}
            prediction = observation.get("classification", "invalid")
            evaluated.append(
                {
                    "caseId": source_id,
                    "expected": row["expected"]["classification"],
                    "prediction": prediction,
                    "isCorrect": prediction == row["expected"]["classification"],
                    "isPointInMask": bool(observations)
                    and _point(observation, row, cache),
                    "features": {
                        name: observation.get(name) == row["expected"][name]
                        for name in FEATURES
                    },
                    "observation": observation,
                    "protocolError": error,
                }
            )
        if case["kind"] == "single":
            singles[case["sourceCaseIds"][0]] = {
                **evaluated[0],
                "seconds": result["seconds"],
                "ttftSeconds": result.get("ttftSeconds"),
            }
        else:
            multis.append(
                {
                    "case": case["id"],
                    "protocolError": error,
                    "seconds": result["seconds"],
                    "images": evaluated,
                }
            )
    confusion = {
        actual: {predicted: 0 for predicted in LABELS} for actual in LABELS[:3]
    }
    for item in singles.values():
        confusion[item["expected"]][item["prediction"]] += 1
    lesion = [item for item in singles.values() if item["expected"] != "normal"]
    recalls = {}
    for label in LABELS[:3]:
        total = sum(confusion[label].values())
        recalls[label] = {
            **_ratio(confusion[label][label], total),
            "wilson95": _wilson(confusion[label][label], total),
        }
    f1 = {}
    for label in ["benign", "malignant"]:
        tp = confusion[label][label]
        fp = sum(
            1
            for item in lesion
            if item["prediction"] == label and item["expected"] != label
        )
        fn = sum(confusion[label].values()) - tp
        f1[label] = 2 * tp / (2 * tp + fp + fn) if 2 * tp + fp + fn else None
    multi_images = [image for group in multis for image in group["images"]]
    points = Counter(
        (round(point["x"], 3), round(point["y"], 3))
        for item in lesion
        if isinstance(point := item["observation"].get("lesionPoint"), dict)
    )
    multi_by_name = {group["case"]: group for group in multis}
    order_comparisons = []
    for name, group in multi_by_name.items():
        reverse = multi_by_name.get(name.replace("-forward", "-reverse"))
        if not name.endswith("-forward") or reverse is None:
            continue
        reverse_predictions = {
            item["caseId"]: item["prediction"] for item in reverse["images"]
        }
        order_comparisons.extend(
            item["prediction"] == reverse_predictions[item["caseId"]]
            for item in group["images"]
        )
    latencies = [item["seconds"] for item in singles.values()]
    ttfts = [
        item["ttftSeconds"]
        for item in singles.values()
        if item["ttftSeconds"] is not None
    ]
    summary = {
        "requests": len(results),
        "isComplete": len(results) == len(cases),
        "protocolValid": _ratio(len(results) - sum(errors.values()), len(results)),
        "protocolErrors": dict(errors),
        "singleCount": len(singles),
        "confusion": confusion,
        "recall": recalls,
        "accuracy": _ratio(
            sum(item["isCorrect"] for item in singles.values()), len(singles)
        ),
        "lesionAccuracy": _ratio(
            sum(item["isCorrect"] for item in lesion), len(lesion)
        ),
        "balancedLesionAccuracy": statistics.mean(
            recalls[label]["fraction"]
            for label in ["benign", "malignant"]
            if recalls[label]["fraction"] is not None
        ),
        "macroLesionF1": statistics.mean(
            value for value in f1.values() if value is not None
        ),
        "abstentions": sum(
            item["prediction"] == "uncertain" for item in singles.values()
        ),
        "lesionPointInMask": _ratio(
            sum(item["isPointInMask"] for item in lesion), len(lesion)
        ),
        "pointDistribution": {
            "uniqueCoordinatesRoundedTo001": len(points),
            "mostCommon": [
                {"x": point[0], "y": point[1], "count": count}
                for point, count in points.most_common(5)
            ],
        },
        "features": {
            name: _ratio(sum(item["features"][name] for item in lesion), len(lesion))
            for name in FEATURES
        },
        "singleLatency": {
            "medianSeconds": statistics.median(latencies),
            "p95Seconds": float(np.percentile(latencies, 95)),
            "medianTtftSeconds": statistics.median(ttfts) if ttfts else None,
        },
        "multi": {
            "requests": len(multis),
            "protocolValid": sum(item["protocolError"] is None for item in multis),
            "classification": _ratio(
                sum(item["isCorrect"] for item in multi_images), len(multi_images)
            ),
            "pointInMask": _ratio(
                sum(item["isPointInMask"] for item in multi_images), len(multi_images)
            ),
            "agreementWithSingle": _ratio(
                sum(
                    item["prediction"]
                    == singles.get(item["caseId"], {}).get("prediction")
                    for item in multi_images
                ),
                len(multi_images),
            ),
            "forwardReverseClassAgreement": _ratio(
                sum(order_comparisons), len(order_comparisons)
            ),
            "cases": multis,
        },
    }
    memory_path = path.with_suffix(".memory.jsonl")
    if memory_path.exists():
        samples = [
            json.loads(line)["memory"] for line in memory_path.read_text().splitlines()
        ]
        summary["memory"] = {
            "minAvailableGiB": min(item["MemAvailable"] for item in samples) / 1024**2,
            "maxSwapUsedGiB": max(
                item["SwapTotal"] - item["SwapFree"] for item in samples
            )
            / 1024**2,
        }
    return summary, singles


def _comparison(old: dict[int, Any], new: dict[int, Any]) -> dict[str, Any]:
    common = [
        identifier
        for identifier in old
        if identifier in new and old[identifier]["expected"] != "normal"
    ]
    is_old_correct = np.array([old[identifier]["isCorrect"] for identifier in common])
    is_new_correct = np.array([new[identifier]["isCorrect"] for identifier in common])
    improved = int((~is_old_correct & is_new_correct).sum())
    regressed = int((is_old_correct & ~is_new_correct).sum())
    discordant = improved + regressed
    exact_p = (
        min(
            1.0,
            2
            * sum(math.comb(discordant, i) for i in range(min(improved, regressed) + 1))
            / 2**discordant,
        )
        if discordant
        else 1.0
    )
    rng = np.random.default_rng(42)
    difference = is_new_correct.astype(float) - is_old_correct.astype(float)
    samples = []
    for label in ["benign", "malignant"]:
        positions = np.array(
            [
                i
                for i, identifier in enumerate(common)
                if old[identifier]["expected"] == label
            ]
        )
        samples.append(
            difference[
                rng.choice(positions, size=(10000, len(positions)), replace=True)
            ].mean(axis=1)
        )
    bootstrap = (samples[0] + samples[1]) / 2
    return {
        "pairedLesionCases": len(common),
        "improved": improved,
        "regressed": regressed,
        "mcnemarExactP": exact_p,
        "balancedAccuracyDifference95": [
            float(value) for value in np.quantile(bootstrap, [0.025, 0.975])
        ],
        "bootstrap": "10000 paired, class-stratified replicates, seed 42",
    }


def main() -> int:
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument(
        "--cache",
        type=Path,
        default=ROOT.parents[2] / "build/evaluation/ultrasound/breast-v1",
    )
    args = parser.parse_args()
    provenance = json.loads((ROOT / "provenance.json").read_text())
    for name, field in [
        ("cases.json", "casesSha256"),
        ("dataset.json", "datasetSha256"),
    ]:
        if hashlib.sha256((ROOT / name).read_bytes()).hexdigest() != provenance[field]:
            raise ValueError("Frozen evaluation input changed: " + name)
    cases = {item["id"]: item for item in json.loads((ROOT / "cases.json").read_text())}
    dataset = {
        item["caseId"]: item for item in json.loads((ROOT / "dataset.json").read_text())
    }
    for row in dataset.values():
        for mask in row["masks"]:
            if (
                hashlib.sha256((args.cache / mask["path"]).read_bytes()).hexdigest()
                != mask["sha256"]
            ):
                raise ValueError("Ground-truth mask checksum mismatch")
    summaries = {}
    details = {}
    for slug in SLUGS:
        if (ROOT / f"{slug}.jsonl").exists():
            summaries[slug], details[slug] = _score(slug, cases, dataset, args.cache)
    diagnostics = {}
    diagnostic_path = ROOT / "cases-descriptor-diagnostic.json"
    if diagnostic_path.exists():
        diagnostic_cases = {
            item["id"]: item for item in json.loads(diagnostic_path.read_text())
        }
        diagnostic_ids = [
            item["sourceCaseIds"][0] for item in diagnostic_cases.values()
        ]
        for slug in ["4b", "27b", "e4b-ngram", "26b"]:
            if not (ROOT / f"{slug}-descriptors.jsonl").exists():
                continue
            diagnostics[slug], _ = _score(
                slug + "-descriptors", diagnostic_cases, dataset, args.cache
            )
            diagnostics[slug]["primaryFeaturesOnSameCases"] = {
                field: _ratio(
                    sum(
                        details.get(slug, {})
                        .get(identifier, {})
                        .get("features", {})
                        .get(field, False)
                        for identifier in diagnostic_ids
                    ),
                    len(diagnostic_ids),
                )
                for field in FEATURES
            }
    comparisons = {}
    for old, new in [
        ("4b", "e4b-ngram"),
        ("27b", "26b"),
        ("27b", "e4b-ngram"),
        ("4b", "e4b-ngram-images-first"),
        ("27b", "26b-images-first"),
        ("e4b-ngram", "e4b-ngram-images-first"),
        ("26b", "26b-images-first"),
    ]:
        if (
            old in details
            and new in details
            and summaries[old]["isComplete"]
            and summaries[new]["isComplete"]
        ):
            comparisons[f"{new}_minus_{old}"] = _comparison(details[old], details[new])
    lesions = [
        item
        for item in dataset.values()
        if item["expected"]["classification"] != "normal"
    ]
    summary = {
        "models": summaries,
        "pairedComparisons": comparisons,
        "descriptorDiagnostics": diagnostics,
        "pointBaselines": {
            "imageCenter": _ratio(
                sum(item["isImageCenterInMask"] for item in lesions), len(lesions)
            ),
            "uniformRandomExpectedFraction": statistics.mean(
                item["maskAreaFraction"] for item in lesions
            ),
        },
        "scoring": "All frozen cases retained. Invalid/incomplete responses and abstentions count as errors. Feature and point metrics use all 252 lesion images, not only predicted positives. Normal cases reported separately. Point hit is not segmentation quality. Multi-image items retain their source image identity.",
    }
    (ROOT / "summary.json").write_text(json.dumps(summary, indent=2) + "\n")
    (ROOT / "scored-singles.json").write_text(json.dumps(details, indent=2) + "\n")
    for slug, result in summaries.items():
        print(
            slug,
            "requests",
            result["requests"],
            "lesion accuracy",
            result["lesionAccuracy"],
            "balanced",
            round(result["balancedLesionAccuracy"], 4),
        )
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
