import hashlib
from pathlib import Path
import sys
import tempfile
import unittest
from uuid import uuid4

sys.path.insert(0, str(Path(__file__).resolve().parents[1] / "scripts"))
from android_delivery_evidence import clipboard_digest
from delivery_evidence import verify_delivery_digest
import test_delivery_evidence as delivery_fixtures


class AndroidDeliveryEvidenceTests(unittest.TestCase):
    def test_clipboard_digest_requires_one_successful_device_observation(self):
        digest = hashlib.sha256(str(uuid4()).encode()).hexdigest()
        status = f"INSTRUMENTATION_STATUS: regressionClipboardSha256={digest}\n"
        with tempfile.TemporaryDirectory() as folder:
            log = Path(folder) / "device.log"
            log.write_text(status + "OK (1 test)\n")
            self.assertEqual(clipboard_digest(log), digest)
            for invalid in (
                status,
                status * 2 + "OK (1 test)\n",
                status + "FAILURES!!!\n",
            ):
                log.write_text(invalid)
                with self.assertRaises(ValueError):
                    clipboard_digest(log)

    def test_wrong_device_digest_rejects_an_otherwise_valid_message(self):
        mail = delivery_fixtures.DeliveryEvidenceTests(
            "test_actual_body_matches_clipboard_and_backend_fixture"
        )
        mail.setUp()
        digest = hashlib.sha256(mail.body.encode()).hexdigest()
        correct = verify_delivery_digest(mail.before, mail.after, digest, mail.expected)
        self.assertEqual(correct["messagesAccepted"], 1)
        with self.assertRaises(ValueError):
            verify_delivery_digest(mail.before, mail.after, "0" * 64, mail.expected)
