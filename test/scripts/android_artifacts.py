"""Validate an entire isolated Android run before supplementing existing iOS frames."""

from __future__ import annotations

import json
import hashlib
from pathlib import Path
import xml.etree.ElementTree as ET

from artifacts import dimensions, sha
from preview_artifacts import local_file


def android_publication(run: Path) -> dict:
    data = json.loads((run / "android-report.json").read_text())
    if (
        data.get("scope") != "android"
        or data.get("platform") != "android"
        or data.get("status") != "passed"
        or data.get("cleanupStatus") != "passed"
        or data.get("nativeExitCode") != 0
        or not data.get("suiteHash")
        or data.get("sourceBefore") != data.get("sourceAfter")
        or not data.get("sourceBefore")
        or data.get("environment", {}).get("isIsolated") is not True
    ):
        raise ValueError(
            "Only an unchanged complete isolated Android run can be published"
        )
    if data["environment"].get("deviceProfile") != "pixel_7":
        raise ValueError("Android screen outline requires a recorded Pixel 7 profile")
    path = local_file(run, "catalog.json")
    if sha(path) != data.get("catalogSha256"):
        raise ValueError("Android catalog changed")
    catalog = json.loads(path.read_text())
    suite_hash = hashlib.sha256(
        json.dumps(catalog, sort_keys=True).encode()
    ).hexdigest()
    if data["suiteHash"] != suite_hash:
        raise ValueError("Android suite evidence does not match its catalog")
    source_hash = hashlib.sha256(
        json.dumps(catalog["sourceInventory"], sort_keys=True).encode()
    ).hexdigest()
    if data["sourceBefore"] != source_hash:
        raise ValueError("Android source evidence does not match its catalog")
    expected = catalog["nativeCases"]
    if (
        not expected
        or len(expected) != len(set(expected))
        or data.get("expectedCases") != expected
        or [result["id"] for result in data.get("results", [])] != expected
        or any(result["exitCode"] != 0 for result in data["results"])
    ):
        raise ValueError("Every registered Android case must pass")
    tests = []
    if not data.get("junitHashes"):
        raise ValueError("Missing Android JUnit")
    for name, digest in data["junitHashes"].items():
        path = local_file(run, name)
        if sha(path) != digest:
            raise ValueError("Android JUnit changed")
        root = ET.parse(path).getroot()
        if any(list(root.iter(tag)) for tag in ("failure", "error", "skipped")) or any(
            int(node.get(key, "0"))
            for node in root.iter()
            for key in ("failures", "errors", "skipped")
        ):
            raise ValueError("An Android case failed or was skipped")
        tests.extend(
            f"{case.get('classname')}#{case.get('name')}"
            for case in root.iter("testcase")
        )
    if sorted(tests) != sorted(expected):
        raise ValueError("Android JUnit does not contain the exact complete suite")
    required = catalog["images"]
    if (
        not required
        or data.get("expectedScreenshots") != len(required)
        or [image["id"] for image in data.get("images", [])]
        != [image["id"] for image in required]
        or len({image["id"] for image in required}) != len(required)
    ):
        raise ValueError("Incomplete Android screenshots")
    for image, registered in zip(data["images"], required, strict=True):
        path = local_file(run, image["path"])
        if (
            image["platform"] != "android"
            or image["locale"] != "ru"
            or image["nativeCase"] not in expected
            or any(
                image.get(key) != registered.get(key)
                for key in (
                    "kind",
                    "module",
                    "state",
                    "iosAnchor",
                    "nativeCase",
                    "platformVariant",
                )
            )
            or sha(path) != image["sha256"]
            or dimensions(path) != (image["width"], image["height"])
            or (image["width"], image["height"]) != (1080, 2400)
        ):
            raise ValueError("Android screenshot or semantic pair changed")
    (run / "android-publication.json").write_text(
        json.dumps(data, ensure_ascii=False, indent=2) + "\n"
    )
    return data


def android_preview_publication(run: Path) -> dict:
    """Publish all previews from a verified complete native run, retaining regression."""
    data = android_publication(run)
    images = [image for image in data["images"] if image["kind"] == "render"]
    if not images:
        raise ValueError("The Android run has no registered previews")
    return {
        **data,
        "isPreviewOnly": True,
        "images": images,
        "expectedScreenshots": len(images),
    }
