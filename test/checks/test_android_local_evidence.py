"""Reject incomplete native snapshots and checksums that do not occur in the device log."""

from pathlib import Path
import sys
import tempfile
import unittest

sys.path.insert(0, str(Path(__file__).resolve().parents[1] / "scripts"))
from android_local_evidence import GROUPS, validate_native_digest, validate_snapshot


class AndroidLocalEvidenceTests(unittest.TestCase):
    def setUp(self):
        self.value = {name: {"count": 0, "sha256": "a" * 64} for name in GROUPS}
        self.value.update(
            presentPreferences=[],
            draftPhotoAspects=[],
            settingsAIValues={
                key: None
                for key in [
                    "selectedNeuralModelId",
                    "isMarkdown",
                    "temperature",
                    "maxTokens",
                ]
            },
        )

    def test_snapshot_accepts_only_the_declared_groups_and_aggregate_metadata(self):
        validate_snapshot(self.value)
        self.value["templates"]["content"] = "test"
        with self.assertRaises(ValueError):
            validate_snapshot(self.value)

    def test_snapshot_rejects_unexpected_preference_names_and_photo_shapes(self):
        for key, value in [
            ("presentPreferences", ["extraKey"]),
            ("draftPhotoAspects", ["invalid"]),
        ]:
            with self.subTest(key=key), self.assertRaises(ValueError):
                validate_snapshot({**self.value, key: value})

    def test_digest_must_occur_once_in_the_real_android_instrumentation_log(self):
        with tempfile.TemporaryDirectory() as temp:
            log = Path(temp) / "local-before.log"
            checksum = "b" * 64
            line = "INSTRUMENTATION_STATUS: regressionSnapshotSha256=" + checksum + "\n"
            log.write_text(line)
            validate_native_digest(log, checksum)
            for content in [
                line + line,
                "OK (1 test)\n",
                line.replace(checksum, "c" * 64),
            ]:
                log.write_text(content)
                with self.assertRaises(ValueError):
                    validate_native_digest(log, checksum)

    def test_legal_update_proves_one_expired_date_and_its_persisted_reacceptance(self):
        from android_local_evidence import validate_consent

        current = "2026-11-17T05:23:00Z"
        previous = "2026-11-16T05:23:00Z"
        with tempfile.TemporaryDirectory() as temp:
            log = Path(temp) / "device.log"
            for phase, expected in [("before", previous), ("after", current)]:
                line = f"INSTRUMENTATION_STATUS: regressionConsentEvidence={phase}|{current}|{expected}\n"
                log.write_text(line)
                validate_consent(log, phase, current)
                for invalid in [
                    line + line,
                    line.replace(expected, "2020-01-01T00:00:00Z"),
                    "OK (1 test)",
                ]:
                    log.write_text(invalid)
                    with self.assertRaises(ValueError):
                        validate_consent(log, phase, current)
