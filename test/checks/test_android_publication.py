from __future__ import annotations

import hashlib
import json
from pathlib import Path
import sys
import tempfile
import unittest
from PIL import Image

sys.path.insert(0, str(Path(__file__).resolve().parents[1] / "scripts"))
from android_artifacts import android_preview_publication, android_publication
from artifacts import sha


class AndroidPublicationTests(unittest.TestCase):
    def setUp(self):
        self.temporary = tempfile.TemporaryDirectory()
        self.addCleanup(self.temporary.cleanup)
        self.run = Path(self.temporary.name)
        self.case = "tests.ScanTest#retainedForm"
        self.image = {
            "id": "android-preview",
            "nativeCase": self.case,
            "platform": "android",
            "locale": "ru",
            "kind": "render",
            "module": "Scan",
            "state": "Initial",
            "iosAnchor": {"kind": "render", "module": "Scan", "state": "Initial"},
        }
        self.catalog = {
            "nativeCases": [self.case],
            "images": [self.image],
            "sourceInventory": {"source.kt": "digest"},
        }
        self.write("catalog.json", self.catalog)
        (self.run / "native.xml").write_text(
            '<testsuite tests="1" failures="0"><testcase classname="tests.ScanTest" name="retainedForm"/></testsuite>'
        )
        Image.new("RGB", (1080, 2400)).save(self.run / "screen.png")
        self.report = {
            "scope": "android",
            "platform": "android",
            "status": "passed",
            "cleanupStatus": "passed",
            "nativeExitCode": 0,
            "suiteHash": hashlib.sha256(
                json.dumps(self.catalog, sort_keys=True).encode()
            ).hexdigest(),
            "sourceBefore": hashlib.sha256(
                json.dumps(self.catalog["sourceInventory"], sort_keys=True).encode()
            ).hexdigest(),
            "environment": {"isIsolated": True, "deviceProfile": "pixel_7"},
            "catalogSha256": sha(self.run / "catalog.json"),
            "expectedCases": [self.case],
            "results": [{"id": self.case, "exitCode": 0}],
            "junitHashes": {"native.xml": sha(self.run / "native.xml")},
            "expectedScreenshots": 1,
            "images": [
                {
                    **self.image,
                    "path": "screen.png",
                    "sha256": sha(self.run / "screen.png"),
                    "width": 1080,
                    "height": 2400,
                }
            ],
        }
        self.report["sourceAfter"] = self.report["sourceBefore"]

    def write(self, name, value):
        (self.run / name).write_text(json.dumps(value))

    def validate(self):
        self.write("android-report.json", self.report)
        return android_publication(self.run)

    def test_complete_native_run_retains_platform_and_anchor(self):
        result = self.validate()
        self.assertEqual(result["images"][0]["iosAnchor"], self.image["iosAnchor"])
        self.assertEqual(result["scope"], "android")
        self.assertTrue((self.run / "android-publication.json").is_file())

    def test_preview_export_retains_full_suite_validation_and_original_report(self):
        functional = {
            **self.image,
            "id": "functional",
            "kind": "functional",
            "state": "Completed",
            "iosAnchor": {"kind": "functional", "module": "Scan", "state": "Completed"},
        }
        self.catalog["images"].append(functional)
        self.write("catalog.json", self.catalog)
        self.report["catalogSha256"] = sha(self.run / "catalog.json")
        self.report["suiteHash"] = hashlib.sha256(
            json.dumps(self.catalog, sort_keys=True).encode()
        ).hexdigest()
        self.report["images"].append({**self.report["images"][0], **functional})
        self.report["expectedScreenshots"] = 2
        self.write("android-report.json", self.report)
        original = (self.run / "android-report.json").read_bytes()
        result = android_preview_publication(self.run)
        self.assertEqual(
            [image["id"] for image in result["images"]], [self.image["id"]]
        )
        self.assertEqual(result["expectedScreenshots"], 1)
        self.assertEqual(result["results"], self.report["results"])
        self.assertTrue(result["isPreviewOnly"])
        self.assertEqual((self.run / "android-report.json").read_bytes(), original)
        self.report["images"][1]["sha256"] = "changed-functional-image"
        self.write("android-report.json", self.report)
        with self.assertRaises(ValueError):
            android_preview_publication(self.run)

    def test_filtered_or_skipped_native_suite_cannot_publish(self):
        for xml in [
            "<testsuite/>",
            '<testsuite><testcase classname="tests.ScanTest" name="retainedForm"><skipped/></testcase></testsuite>',
            '<testsuite><testcase classname="tests.ScanTest" name="retainedForm"/><testcase classname="tests.ScanTest" name="unregistered"/></testsuite>',
        ]:
            with self.subTest(xml=xml):
                (self.run / "native.xml").write_text(xml)
                self.report["junitHashes"]["native.xml"] = sha(self.run / "native.xml")
                with self.assertRaises(ValueError):
                    self.validate()

    def test_unknown_device_or_different_screen_size_cannot_use_pixel7_outline(self):
        self.report["environment"]["deviceProfile"] = "unknown"
        with self.assertRaises(ValueError):
            self.validate()
        self.report["environment"]["deviceProfile"] = "pixel_7"
        Image.new("RGB", (1080, 2424)).save(self.run / "screen.png")
        self.report["images"][0].update(
            height=2424, sha256=sha(self.run / "screen.png")
        )
        with self.assertRaises(ValueError):
            self.validate()

    def test_changed_sources_or_cleanup_failure_cannot_publish(self):
        for key, value in [
            ("sourceAfter", "changed"),
            ("suiteHash", "changed"),
            ("cleanupStatus", "failed"),
            ("nativeExitCode", 1),
            ("environment", {"isIsolated": False}),
        ]:
            with self.subTest(key=key):
                original = self.report[key]
                self.report[key] = value
                with self.assertRaises(ValueError):
                    self.validate()
                self.report[key] = original

    def test_missing_capture_changed_pair_and_changed_png_cannot_publish(self):
        image = self.report["images"][0]
        self.report["images"] = []
        with self.assertRaises(ValueError):
            self.validate()
        self.report["images"] = [image]
        image["iosAnchor"] = {**self.image["iosAnchor"], "state": "Wrong"}
        with self.assertRaises(ValueError):
            self.validate()
        image["iosAnchor"] = self.image["iosAnchor"]
        with (self.run / "screen.png").open("ab") as stream:
            stream.write(b"changed")
        with self.assertRaises(ValueError):
            self.validate()

    def test_unregistered_platform_variant_cannot_change_pairing(self):
        self.report["images"][0]["platformVariant"] = "unknownStore"
        with self.assertRaisesRegex(ValueError, "semantic pair changed"):
            self.validate()

    def test_evidence_outside_the_run_is_rejected(self):
        self.report["images"][0]["path"] = "../screen.png"
        with self.assertRaises(ValueError):
            self.validate()

    def test_changed_catalog_and_junit_are_rejected(self):
        (self.run / "native.xml").write_text("<testsuite/>")
        with self.assertRaises(ValueError):
            self.validate()
        self.write("catalog.json", {})
        with self.assertRaises(ValueError):
            self.validate()
