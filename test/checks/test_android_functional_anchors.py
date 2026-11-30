from pathlib import Path
import sys
import unittest

sys.path.insert(0, str(Path(__file__).resolve().parents[1] / "scripts"))
from android_catalog import validate_functional_anchors


class AndroidFunctionalAnchorTests(unittest.TestCase):
    def setUp(self):
        self.step = "010-ReportDetail-opened"
        self.case = {"id": "history-open", "screen": "History", "screenshots": [self.step]}
        self.catalog = {"bootstrap": self.case, "cases": []}
        self.anchor = {
            "kind": "functional",
            "module": "ReportDetail",
            "caseId": self.case["id"],
            "state": self.step,
        }
        self.capture = {"module": "ReportDetail", "state": self.step, "iosAnchor": self.anchor}

    def test_step_on_a_different_screen_keeps_the_owning_case(self):
        validate_functional_anchors(self.catalog, [self.capture])

    def test_other_case_screen_or_checkpoint_cannot_be_used_for_the_same_picture(self):
        for key, value in (("caseId", "history-retry"), ("module", "History"), ("state", "other")):
            with self.subTest(key=key), self.assertRaises(ValueError):
                validate_functional_anchors(
                    self.catalog, [{**self.capture, "iosAnchor": {**self.anchor, key: value}}]
                )

    def test_same_checkpoint_cannot_be_paired_twice(self):
        with self.assertRaises(ValueError):
            validate_functional_anchors(self.catalog, [self.capture, self.capture])
        duplicate = {**self.case, "id": "another-case"}
        with self.assertRaises(ValueError):
            validate_functional_anchors({"bootstrap": self.case, "cases": [duplicate]}, [self.capture])
