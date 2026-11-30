from __future__ import annotations

from contextlib import redirect_stdout
from http.client import HTTPConnection
from http.server import ThreadingHTTPServer
import io
import json
from pathlib import Path
import sys
import tempfile
import threading
import unittest
from unittest.mock import patch

sys.path.insert(0, str(Path(__file__).resolve().parents[1] / "scripts"))
import figma_bridge


class FigmaBridgeTests(unittest.TestCase):
    def test_android_receipt_requires_distinct_preserved_ios_pairs_and_exact_gap(self):
        receipt = {
            "scope": "android",
            "screenShape": "pixel7",
            "preservedIOS": True,
            "placementMeasurement": "figma-node-bounds",
            "pairs": [
                {
                    "imageId": "one",
                    "iosNodeId": "1:1",
                    "androidNodeId": "2:1",
                    "previousNodeId": "1:1",
                    "iosBottom": 844,
                    "previousBottom": 844,
                    "androidTop": 864,
                    "androidBottom": 1730,
                    "gap": 20,
                },
                {
                    "imageId": "two",
                    "iosNodeId": "1:2",
                    "androidNodeId": "2:2",
                    "previousNodeId": "1:2",
                    "iosBottom": 844,
                    "previousBottom": 844,
                    "androidTop": 864,
                    "androidBottom": 1730,
                    "gap": 20,
                },
            ],
        }
        images = [
            dict(id=name, kind="render", iosAnchor={"state": name})
            for name in ("one", "two")
        ]
        self.assertTrue(figma_bridge.valid_android_pairs(receipt, images))
        for pairs in (
            None,
            {},
            [None],
            [],
            list(reversed(receipt["pairs"])),
            [receipt["pairs"][0]] * 2,
            [{**receipt["pairs"][0], "gap": 19}, receipt["pairs"][1]],
            [{**receipt["pairs"][0], "androidNodeId": "1:2"}, receipt["pairs"][1]],
        ):
            with self.subTest(pairs=pairs):
                self.assertFalse(
                    figma_bridge.valid_android_pairs(
                        {**receipt, "pairs": pairs}, images
                    )
                )
        self.assertFalse(
            figma_bridge.valid_android_pairs({**receipt, "preservedIOS": False}, images)
        )

    def test_preview_variants_require_the_same_anchor_and_measured_predecessor(self):
        images = [
            dict(id="known", kind="render", iosAnchor={"state": "MandatoryUpdate"}),
            dict(
                id="unknown",
                kind="render",
                iosAnchor={"state": "MandatoryUpdate"},
                platformVariant="unknownStore",
            ),
        ]
        base = dict(
            imageId="known",
            iosNodeId="ios",
            androidNodeId="known",
            previousNodeId="ios",
            iosBottom=844,
            previousBottom=844,
            androidTop=864,
            androidBottom=1730,
            androidRight=390,
            gap=20,
        )
        variant = dict(
            imageId="unknown",
            iosNodeId="ios",
            androidNodeId="unknown",
            previousNodeId="known",
            iosBottom=844,
            previousBottom=1730,
            androidTop=864,
            androidBottom=1730,
            axis="horizontal",
            androidLeft=410,
            androidRight=800,
            previousRight=390,
            gap=20,
        )
        receipt = dict(
            scope="android",
            screenShape="pixel7",
            preservedIOS=True,
            placementMeasurement="figma-node-bounds",
            pairs=[base, variant],
        )
        self.assertTrue(figma_bridge.valid_android_pairs(receipt, images))
        for changes in [
            {"iosNodeId": "other"},
            {"previousNodeId": "ios"},
            {"previousBottom": 844},
            {"androidNodeId": "known"},
            {"androidTop": 1751},
            {"iosBottom": 840},
            {"androidBottom": 860},
            {"androidLeft": 430},
            {"previousRight": 380},
            {"axis": "vertical"},
            {"androidTop": float("nan")},
        ]:
            with self.subTest(changes=changes):
                self.assertFalse(
                    figma_bridge.valid_android_pairs(
                        {**receipt, "pairs": [base, {**variant, **changes}]}, images
                    )
                )
        for changes in [
            {"platformVariant": None},
            {"kind": "functional"},
            {"iosAnchor": {"state": "Other"}},
        ]:
            self.assertFalse(
                figma_bridge.valid_android_pairs(
                    receipt, [images[0], {**images[1], **changes}]
                )
            )
        self.assertFalse(
            figma_bridge.valid_android_pairs(
                {**receipt, "placementMeasurement": None}, images
            )
        )
        self.assertFalse(
            figma_bridge.valid_android_pairs(
                {**receipt, "scope": "android-e2e"}, images, "android-e2e"
            )
        )

    def test_local_authentication_is_required_and_only_valid_receipt_completes_transfer(
        self,
    ):
        with tempfile.TemporaryDirectory() as directory:
            run = Path(directory)
            data = {"figmaFileKey": "file", "runId": "run", "images": [{"id": "one"}]}
            ready = threading.Event()
            servers = []
            result = []
            output = io.StringIO()

            def server_factory(address, handler):
                self.assertEqual(address, ("127.0.0.1", 8765))
                server = ThreadingHTTPServer((address[0], 0), handler)
                servers.append(server)
                ready.set()
                return server

            with (
                patch.object(
                    figma_bridge, "configure", return_value=run / "manifest.json"
                ),
                patch.object(
                    figma_bridge, "bridge_key", return_value="private-local-key"
                ),
                patch.object(figma_bridge, "publication", return_value=data),
                patch.object(
                    figma_bridge, "ThreadingHTTPServer", side_effect=server_factory
                ),
                redirect_stdout(output),
            ):
                worker = threading.Thread(
                    target=lambda: result.append(figma_bridge.serve(run, timeout=5))
                )
                worker.start()
                try:
                    self.assertTrue(ready.wait(2))
                    connection = HTTPConnection(*servers[0].server_address, timeout=2)
                    self.addCleanup(connection.close)
                    for credential in (None, "wrong"):
                        headers = (
                            {}
                            if credential is None
                            else {"Authorization": "Bearer " + credential}
                        )
                        connection.request("GET", "/manifest", headers=headers)
                        response = connection.getresponse()
                        self.assertEqual(response.status, 401)
                        response.read()
                    headers = {"Authorization": "Bearer private-local-key"}
                    connection.request("GET", "/manifest", headers=headers)
                    response = connection.getresponse()
                    self.assertEqual(response.status, 426)
                    response.read()
                    headers["X-DoglyadAI-Regression-Protocol"] = "4"
                    connection.request("GET", "/manifest", headers=headers)
                    response = connection.getresponse()
                    self.assertEqual(response.status, 426)
                    response.read()
                    headers["X-DoglyadAI-Regression-Protocol"] = "12"
                    connection.request("GET", "/manifest", headers=headers)
                    response = connection.getresponse()
                    self.assertEqual(response.status, 200)
                    self.assertEqual(json.loads(response.read()), data)
                    receipt = {
                        "runId": "wrong",
                        "fileKey": "file",
                        "imageCount": 1,
                        "nodeId": "1:2",
                        "layoutVersion": "mobile-pairs-v16",
                        "collectionBounds": {"x": -60000, "y": -120000, "width": 2000, "height": 150000},
                    }
                    connection.request("POST", "/ack", json.dumps(receipt), headers)
                    response = connection.getresponse()
                    self.assertEqual(response.status, 400)
                    response.read()
                    self.assertFalse((run / "figma-receipt.json").exists())
                    receipt["runId"] = "run"
                    receipt["layoutVersion"] = "ordered-white-text-v4"
                    connection.request("POST", "/ack", json.dumps(receipt), headers)
                    response = connection.getresponse()
                    self.assertEqual(response.status, 400)
                    response.read()
                    self.assertFalse((run / "figma-receipt.json").exists())
                    receipt["layoutVersion"] = "mobile-pairs-v16"
                    connection.request("POST", "/ack", json.dumps(receipt), headers)
                    response = connection.getresponse()
                    self.assertEqual(response.status, 200)
                    response.read()
                finally:
                    worker.join(6)
                self.assertFalse(worker.is_alive())
                self.assertEqual(result, [True])
                self.assertEqual(
                    json.loads((run / "figma-receipt.json").read_text()), receipt
                )
            self.assertNotIn("private-local-key", output.getvalue())


class SharedScopeCompatibilityTests(unittest.TestCase):
    def test_identical_name_from_another_ios_case_is_rejected(self):
        with tempfile.TemporaryDirectory() as folder:
            run = Path(folder)
            (run / "figma-receipt.json").write_text(
                json.dumps(
                    {
                        "runId": "ios",
                        "fileKey": "file",
                        "nodeId": "2:12",
                        "imageCount": 1,
                    }
                )
            )
            ios = {
                "runId": "ios",
                "figmaFileKey": "file",
                "images": [
                    {
                        "kind": "functional",
                        "module": "Scan",
                        "caseId": "exam",
                        "id": "exam--scan-ready",
                    }
                ],
            }
            anchor = {"module": "Scan", "caseId": "exam", "state": "scan-ready"}
            value = {"figmaFileKey": "file", "images": [{"iosAnchor": anchor}]}
            with patch.object(figma_bridge, "publication", return_value=ios):
                result = figma_bridge.bind_ios_regression(value, run)
                self.assertEqual(result["iosRunId"], "ios")
                self.assertEqual(result["iosCollectionId"], "2:12")
                anchor["caseId"] = "another-exam"
                with self.assertRaises(ValueError):
                    figma_bridge.bind_ios_regression(value, run)

    def test_legacy_plugin_cannot_read_or_acknowledge_the_e2e_manifest(self):
        with tempfile.TemporaryDirectory() as directory:
            run = Path(directory)
            attached = threading.Event()
            servers = []

            def create(address, handler):
                server = ThreadingHTTPServer((address[0], 0), handler)
                servers.append(server)
                attached.set()
                return server

            data = {
                "scope": "android-e2e",
                "figmaFileKey": "file",
                "runId": "run",
                "images": [
                    {
                        "id": "shot",
                        "kind": "functional",
                        "iosAnchor": {"state": "checkpoint"},
                    }
                ],
            }
            with (
                patch.object(
                    figma_bridge, "configure", return_value=run / "manifest.json"
                ),
                patch.object(figma_bridge, "bridge_key", return_value="scope-test"),
                patch.object(figma_bridge, "shared_publication", return_value=data),
                patch.object(figma_bridge, "bind_ios_regression", return_value=data),
                patch.object(figma_bridge, "ThreadingHTTPServer", side_effect=create),
                redirect_stdout(io.StringIO()),
            ):
                worker = threading.Thread(
                    target=lambda: figma_bridge.serve(
                        run, timeout=3, android_e2e=True, ios_run=run
                    )
                )
                worker.start()
                try:
                    self.assertTrue(attached.wait(3))
                    conn = HTTPConnection(*servers[0].server_address, timeout=3)
                    headers = {
                        "Authorization": "Bearer scope-test",
                        "X-DoglyadAI-Regression-Protocol": "12",
                    }
                    for method, url, body in [
                        ("GET", "/manifest", None),
                        ("POST", "/ack", "{}"),
                    ]:
                        conn.request(method, url, body, headers)
                        res = conn.getresponse()
                        self.assertEqual(res.status, 426)
                        res.read()
                    headers["X-DoglyadAI-Regression-Protocol"] = "13"
                    conn.request("GET", "/manifest", headers=headers)
                    res = conn.getresponse()
                    self.assertEqual(res.status, 200)
                    self.assertEqual(json.loads(res.read()), data)
                    receipt = {
                        "runId": "run",
                        "fileKey": "file",
                        "imageCount": 1,
                        "nodeId": "1:1",
                        "scope": "android-e2e",
                        "layoutVersion": figma_bridge.LAYOUT_VERSION,
                        "collectionBounds": {"x": -60000, "y": -120000, "width": 2000, "height": 150000},
                        "screenShape": "pixel7",
                        "preservedIOS": True,
                        "placementMeasurement": "figma-node-bounds",
                        "pairs": [
                            {
                                "imageId": "shot",
                                "iosNodeId": "1:2",
                                "androidNodeId": "1:3",
                                "previousNodeId": "1:2",
                                "iosBottom": 844,
                                "previousBottom": 844,
                                "androidTop": 864,
                                "androidBottom": 1730,
                                "gap": 20,
                            }
                        ],
                    }
                    conn.request("POST", "/ack", json.dumps(receipt), headers)
                    res = conn.getresponse()
                    self.assertEqual(res.status, 200)
                    res.read()
                    conn.close()
                finally:
                    worker.join(5)
                self.assertFalse(worker.is_alive())
                self.assertEqual(
                    json.loads((run / "figma-receipt.json").read_text()), receipt
                )
