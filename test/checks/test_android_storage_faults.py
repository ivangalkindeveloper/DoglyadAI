"""A simulated read/write failure must prove the exact UI step and restore clinical data."""

from pathlib import Path
import sys
import unittest

import yaml

TEST = Path(__file__).resolve().parents[1]
sys.path.insert(0, str(TEST / "scripts"))
from android_shared_e2e import common_cases
from android_storage_faults import FAULTS, STORE, phase_plan, verify_fault


class AndroidStorageFaultTests(unittest.TestCase):
    def test_all_registered_faults_surround_the_exact_action_and_checkpoint(self):
        cases = {case["id"]: case for case in common_cases()}
        for name, faults in FAULTS.items():
            with self.subTest(name=name):
                _, actions = yaml.safe_load_all(
                    (TEST / cases[name]["flow"]).read_text()
                )
                phases = phase_plan(name, actions)
                self.assertEqual(
                    [step for _, group in phases for step in group], actions
                )
                failures = [(mode, group) for mode, group in phases if mode != "normal"]
                self.assertEqual(len(failures), len(faults))
                for (mode, group), (expected_mode, action, checkpoint) in zip(
                    failures, faults
                ):
                    self.assertEqual(mode, expected_mode)
                    self.assertEqual(group[0], action)
                    self.assertEqual(group[-1], {"takeScreenshot": checkpoint})

    def test_data_and_original_access_must_survive_each_failure(self):
        for mode, target, original, restricted in [
            ("read", STORE, "600", "200"),
            ("write", "no_backup", "700", "500"),
        ]:
            receipt = dict(
                mode=mode,
                target=target,
                original=original,
                restricted=restricted,
                restored=original,
                before="a" * 64,
                after="a" * 64,
            )
            verify_fault(receipt, mode)
            for change in [
                {"target": "another.db"},
                {"restricted": original},
                {"restricted": "0"},
                {"restricted": "80"},
                {"restored": restricted},
                {"after": "b" * 64},
                {"before": "invalid", "after": "invalid"},
            ]:
                with (
                    self.subTest(mode=mode, change=change),
                    self.assertRaises(ValueError),
                ):
                    verify_fault({**receipt, **change}, mode)
            with self.assertRaises(ValueError):
                verify_fault({**receipt, "mode": "other"}, "other")
