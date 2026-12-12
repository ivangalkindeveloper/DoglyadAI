"""Score the corrected image-only ultrasound classification protocol."""

from __future__ import annotations

import hashlib
import json
import math
import statistics
from collections import Counter
from pathlib import Path
from typing import Any

import jsonschema
import numpy as np

ROOT = Path(__file__).resolve().parent
LABELS = ["normal", "benign", "malignant", "uncertain", "invalid"]
SLUGS = ["4b", "27b", "e4b-ngram", "26b"]


def _score(
    slug: str, cases: dict[str, Any], dataset: dict[int, Any]
) -> tuple[dict[str, Any], dict[int, Any]]:
    results = [
        json.loads(line) for line in (ROOT / f"{slug}.jsonl").read_text().splitlines()
    ]
    if len({item["case"] for item in results}) != len(results):
        raise ValueError("Duplicate response case IDs")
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
            expected = dataset[source_id]["expected"]["classification"]
            prediction = (
                observations[index]["classification"] if observations else "invalid"
            )
            evaluated.append(
                {
                    "caseId": source_id,
                    "expected": expected,
                    "prediction": prediction,
                    "isCorrect": prediction == expected,
                    "protocolError": error,
                }
            )
        if case["kind"] == "single":
            singles[case["sourceCaseIds"][0]] = {
                **evaluated[0],
                "seconds": result["seconds"],
                "ttftSeconds": result.get("ttftSeconds"),
                "usage": result.get("usage"),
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
            item["prediction"] == label and item["expected"] != label for item in lesion
        )
        fn = sum(confusion[label].values()) - tp
        f1[label] = 2 * tp / (2 * tp + fp + fn) if 2 * tp + fp + fn else None
    multi_images = [image for group in multis for image in group["images"]]
    by_name = {group["case"]: group for group in multis}
    order_comparisons = []
    for name, group in by_name.items():
        reverse = by_name.get(name.replace("-forward", "-reverse"))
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
        "singleLatency": {
            "medianSeconds": statistics.median(latencies),
            "p95Seconds": float(np.percentile(latencies, 95)),
            "medianTtftSeconds": statistics.median(ttfts) if ttfts else None,
        },
        "singleTokens": {
            "medianPrompt": statistics.median(
                item["usage"]["prompt_tokens"]
                for item in singles.values()
                if item["usage"]
            ),
            "medianCompletion": statistics.median(
                item["usage"]["completion_tokens"]
                for item in singles.values()
                if item["usage"]
            ),
        },
        "multi": {
            "requests": len(multis),
            "protocolValid": sum(item["protocolError"] is None for item in multis),
            "classification": _ratio(
                sum(item["isCorrect"] for item in multi_images), len(multi_images)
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
    memory = ROOT / f"{slug}.memory.jsonl"
    if memory.exists():
        samples = [
            json.loads(line)["memory"] for line in memory.read_text().splitlines()
        ]
        summary["memory"] = {
            "minAvailableGiB": min(item["MemAvailable"] for item in samples) / 1024**2,
            "maxSwapUsedGiB": max(
                item["SwapTotal"] - item["SwapFree"] for item in samples
            )
            / 1024**2,
        }
    return summary, singles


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


def _controls() -> dict[str, Any]:
    experiments = json.loads((ROOT / "experiments.json").read_text())
    controls = {}
    for suite in experiments["secondarySuites"]:
        if suite["id"] not in {"sanity", "counterfactual"}:
            continue
        path = ROOT / suite["cases"]
        if hashlib.sha256(path.read_bytes()).hexdigest() != suite["sha256"]:
            raise ValueError("Frozen control checksum mismatch: " + path.name)
        cases = {item["id"]: item for item in json.loads(path.read_text())}
        for slug in SLUGS:
            output = ROOT / f"{slug}-{suite['id']}.jsonl"
            if not output.exists():
                continue
            responses = [json.loads(line) for line in output.read_text().splitlines()]
            if len({item["case"] for item in responses}) != len(responses):
                raise ValueError("Duplicate visual control response IDs")
            details = []
            for response in responses:
                case = cases[response["case"]]
                prediction = None
                is_valid = (
                    not response.get("error")
                    and response.get("httpStatus") == 200
                    and response.get("finishReason") == "stop"
                )
                if is_valid:
                    try:
                        value = json.loads(response["content"])
                        jsonschema.validate(
                            value,
                            case["payload"]["response_format"]["json_schema"]["schema"],
                        )
                        prediction = value["answer"]
                    except (
                        ValueError,
                        KeyError,
                        TypeError,
                        jsonschema.ValidationError,
                    ):
                        is_valid = False
                details.append(
                    {
                        "case": case["id"],
                        "expected": case["expected"],
                        "prediction": prediction,
                        "isProtocolValid": is_valid,
                        "isCorrect": is_valid and prediction == case["expected"],
                    }
                )
            controls.setdefault(slug, {})[suite["id"]] = {
                "isComplete": len(responses) == len(cases),
                "requests": len(responses),
                "accuracy": _ratio(
                    sum(item["isCorrect"] for item in details), len(cases)
                ),
                "cases": details,
            }
    return controls


def main() -> int:
    provenance = json.loads((ROOT / "provenance.json").read_text())
    for name, key in [("cases.json", "casesSha256"), ("dataset.json", "datasetSha256")]:
        if hashlib.sha256((ROOT / name).read_bytes()).hexdigest() != provenance[key]:
            raise ValueError("Frozen input checksum mismatch: " + name)
    cases = {item["id"]: item for item in json.loads((ROOT / "cases.json").read_text())}
    dataset = {
        item["caseId"]: item for item in json.loads((ROOT / "dataset.json").read_text())
    }
    summaries = {}
    details = {}
    for slug in SLUGS:
        path = ROOT / f"{slug}.jsonl"
        if path.exists() and path.stat().st_size:
            summaries[slug], details[slug] = _score(slug, cases, dataset)
    comparisons = {}
    for old, new in [
        ("4b", "e4b-ngram"),
        ("27b", "26b"),
        ("27b", "e4b-ngram"),
        ("e4b-ngram", "26b"),
    ]:
        if all(
            slug in summaries and summaries[slug]["isComplete"] for slug in [old, new]
        ):
            comparisons[f"{new}_minus_{old}"] = _comparison(details[old], details[new])
    runtime_path = ROOT / "runtime.json"
    if runtime_path.exists():
        runtime = json.loads(runtime_path.read_text())
        startup_path = ROOT / "startup-memory.jsonl"
        startup_samples = (
            [json.loads(line) for line in startup_path.read_text().splitlines()]
            if startup_path.exists()
            else []
        )
        for entry in runtime["models"]:
            if entry["slug"] in summaries and "memoryReady" in entry:
                memory = summaries[entry["slug"]]["memory"]
                memory["readyIncrementGiB"] = (
                    entry["memoryStopped"]["MemAvailable"]
                    - entry["memoryReady"]["MemAvailable"]
                ) / 1024**2
                memory["inferenceIncrementGiB"] = (
                    entry["memoryStopped"]["MemAvailable"] / 1024**2
                    - memory["minAvailableGiB"]
                )
                samples = [
                    item["memory"]
                    for item in startup_samples
                    if item["container"] == entry["containerBefore"]["name"]
                ]
                if samples:
                    memory["startupSeconds"] = entry["startupSeconds"]
                    memory["startupMinAvailableGiB"] = (
                        min(item["MemAvailable"] for item in samples) / 1024**2
                    )
                    memory["startupMaxSwapUsedGiB"] = (
                        max(item["SwapTotal"] - item["SwapFree"] for item in samples)
                        / 1024**2
                    )
    summary = {
        "models": summaries,
        "pairedComparisons": comparisons,
        "visualControls": _controls(),
        "baselines": {
            "alwaysBenignLesionAccuracy": 154 / 252,
            "constantBinaryBalancedAccuracy": 0.5,
        },
        "scoring": "All frozen cases retained. Invalid/incomplete responses and abstentions count as errors. Primary lesion cohort has 154 benign and 98 malignant cases; four normal cases are reported separately. Paired bootstrap is class-stratified with 10000 replicates and seed 42. Dataset training overlap is unknown.",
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
