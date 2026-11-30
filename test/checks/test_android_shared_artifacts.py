"""The Figma importer requires the complete shared run, its command ledger, and its real images."""

import json
from pathlib import Path
import sys
import tempfile
import unittest

from PIL import Image

sys.path.insert(0, str(Path(__file__).resolve().parents[1] / "scripts"))
from android_shared_artifacts import shared_publication
from artifacts import sha


class AndroidSharedArtifactTests(unittest.TestCase):
    def setUp(self):
        temporary = tempfile.TemporaryDirectory()
        self.addCleanup(temporary.cleanup)
        self.run = Path(temporary.name)
        self.bootstrap = {"id": "android-bootstrap", "screenshots": ["welcome"]}
        self.case = {
            "id": "e2e-history-empty",
            "flow": "modules/History/e2e/empty.yaml",
            "screen": "History",
            "screenshots": ["010-History-empty"],
        }
        source = "2" * 64
        self.catalog = {
            "bootstrap": self.bootstrap,
            "common": [self.case],
            "sourceBefore": source,
        }
        self.write("catalog.json", self.catalog)
        results = []
        for case in (self.bootstrap, self.case):
            name = case["id"]
            folder = self.run / name
            (folder / "takeScreenshot").mkdir(parents=True)
            (shot,) = case["screenshots"]
            junit = folder / "junit.xml"
            junit.write_text('<testsuite><testcase name="' + name + '"/></testsuite>')
            image = folder / "takeScreenshot" / (shot + ".png")
            Image.new("RGB", (1080, 2400)).save(image)
            ledger = folder / "commands.json"
            ledger.write_text(
                json.dumps(
                    [
                        {
                            "command": {"takeScreenshotCommand": {"path": shot}},
                            "metadata": {
                                "status": "COMPLETED",
                                "artifacts": [
                                    {
                                        "type": "TAKE_SCREENSHOT",
                                        "path": "takeScreenshot/" + image.name,
                                    }
                                ],
                            },
                        }
                    ]
                )
            )
            results.append(
                {
                    "id": name,
                    "status": "passed",
                    "phases": [
                        {
                            "id": name,
                            "junit": str(junit.relative_to(self.run)),
                            "junitSha256": sha(junit),
                            "commands": str(ledger.relative_to(self.run)),
                            "commandsSha256": sha(ledger),
                        }
                    ],
                    "images": {
                        shot: {
                            "image": str(image.relative_to(self.run)),
                            "sha256": sha(image),
                        }
                    },
                }
            )
        results[1].update(
            {
                "sharedFlow": self.case["flow"],
                "backend": {
                    "profile": "pro",
                    "fixtureSha256": "a" * 64,
                    "countsBefore": "0|0",
                    "countsAfter": "0|0",
                },
            }
        )
        self.report = {
            "scope": "android-e2e",
            "status": "passed",
            "cleanupStatus": "passed",
            "runId": self.run.name,
            "figmaFileKey": "test",
            "environment": {
                "deviceProfile": "pixel_7",
                "isIsolated": True,
                "applicationId": "com.medical.doglyad.ai.local",
            },
            "sourceBefore": source,
            "sourceAfter": source,
            "catalogSha256": sha(self.run / "catalog.json"),
            "expectedCases": [self.bootstrap["id"], self.case["id"]],
            "results": results,
        }
        self.write("report.json", self.report)

    def write(self, file, obj):
        (self.run / file).write_text(json.dumps(obj))

    def test_uses_exact_shared_case_and_publishes_only_its_checkpoints(self):
        manifest = shared_publication(self.run)
        self.assertEqual(manifest["expectedScreenshots"], 1)
        self.assertEqual(
            manifest["images"][0]["iosAnchor"],
            {
                "caseId": self.case["id"],
                "kind": "functional",
                "state": "010-History-empty",
                "module": "History",
            },
        )

    def test_omitted_case_or_changed_backend_count_cannot_publish(self):
        self.report["results"][1]["backend"]["countsAfter"] = "0|1"
        self.write("report.json", self.report)
        with self.assertRaises(ValueError):
            shared_publication(self.run)
        self.report["results"].pop()
        self.write("report.json", self.report)
        with self.assertRaises(ValueError):
            shared_publication(self.run)

    def test_generated_report_requires_an_immutable_matching_backend_receipt(self):
        expected = {"examinationData": {"isPatientPreparedForExamination": True}}
        self.case["backendAssertions"] = expected
        self.write("catalog.json", self.catalog)
        self.report["catalogSha256"] = sha(self.run / "catalog.json")
        backend = self.report["results"][1]["backend"]
        path = self.run / "backend-evidence.json"
        receipt = {
            "status": "passed",
            "expected": expected,
            "generationRequests": 1,
            "requestId": "request",
            "generationId": "job",
            "modelId": "fixture",
            "requestSha256": "1" * 64,
        }
        self.write(path.name, receipt)
        backend.update(
            countsAfter="0|1", evidencePath=path.name, evidenceSha256=sha(path)
        )
        self.write("report.json", self.report)
        self.assertEqual(shared_publication(self.run)["expectedScreenshots"], 1)
        receipt["generationRequests"] = 0
        self.write(path.name, receipt)
        with self.assertRaises(ValueError):
            shared_publication(self.run)
        backend["evidenceSha256"] = sha(path)
        self.write("report.json", self.report)
        with self.assertRaises(ValueError):
            shared_publication(self.run)

    def test_original_junit_ledger_png_and_cleanup_are_required(self):
        self.report["cleanupStatus"] = "failed"
        self.write("report.json", self.report)
        with self.assertRaises(ValueError):
            shared_publication(self.run)
        self.report["cleanupStatus"] = "passed"
        self.write("report.json", self.report)
        phase = self.report["results"][1]["phases"][0]
        for path in (
            phase["commands"],
            phase["junit"],
            next(iter(self.report["results"][1]["images"].values()))["image"],
        ):
            file = self.run / path
            original = file.read_bytes()
            file.write_bytes(original + b"changed")
            with self.assertRaises(ValueError):
                shared_publication(self.run)
            file.write_bytes(original)
