from __future__ import annotations

import json
from pathlib import Path
import sys
import tempfile
import unittest

import yaml

sys.path.insert(0, str(Path(__file__).resolve().parents[1] / "scripts"))
from android_e2e import ROOT, is_driver_startup_failure, is_offline_before_first_launch


class AndroidLaunchTransportTests(unittest.TestCase):
    def setUp(self):
        temporary = tempfile.TemporaryDirectory()
        self.addCleanup(temporary.cleanup)
        self.folder = Path(temporary.name)
        _, commands = yaml.safe_load_all((ROOT / "test/maestro/support/main.yaml").read_text())
        self.arguments = {k: v for k, v in commands[0]["launchApp"]["arguments"].items() if v}
        self.serial = "emulator-5580"

    def ledger(self, actions=(), message=None):
        launch = {"launchArguments": self.arguments, "optional": False, "appId": "${APP_ID}"}
        error = message or f"Command failed (host:transport:{self.serial}): device offline"
        rows = [
            {"command": {action: {}}, "metadata": {"status": "COMPLETED"}}
            for action in actions
        ]
        rows.append({
            "command": {"launchAppCommand": launch},
            "metadata": {"status": "FAILED", "error": {"message": error}},
        })
        (self.folder / "commands.json").write_text(json.dumps(rows))

    def test_only_an_offline_ordinary_launch_before_the_first_action_can_restart(self):
        self.ledger(["defineVariablesCommand", "applyConfigurationCommand", "runFlowCommand"])
        self.assertTrue(is_offline_before_first_launch(self.folder, self.serial))
        self.assertFalse(is_offline_before_first_launch(self.folder, "emulator-5582"))
        self.ledger(message="Assertion failed")
        self.assertFalse(is_offline_before_first_launch(self.folder, self.serial))
        self.ledger(["tapOnElement", "runFlowCommand"])
        self.assertFalse(is_offline_before_first_launch(self.folder, self.serial))
        self.arguments["regressionNewBillingOwner"] = "true"
        self.ledger()
        self.assertFalse(is_offline_before_first_launch(self.folder, self.serial))

    def test_bootstrap_can_retry_only_its_first_plain_launch(self):
        self.folder = self.folder / "android-bootstrap"
        self.folder.mkdir()
        self.arguments = {}
        self.ledger(["applyConfigurationCommand"])
        path = self.folder / "commands.json"
        rows = json.loads(path.read_text())
        launch = rows[-1]["command"]["launchAppCommand"]
        launch["appId"] = "com.medical.doglyad.ai.local"
        path.write_text(json.dumps(rows))
        self.assertTrue(is_offline_before_first_launch(self.folder, self.serial))
        launch["launchArguments"] = {"regressionNewBillingOwner": "true"}
        path.write_text(json.dumps(rows))
        self.assertFalse(is_offline_before_first_launch(self.folder, self.serial))

    def test_a_driver_handshake_can_retry_before_any_ui_command(self):
        from xml.etree import ElementTree

        suite = ElementTree.Element("testsuite")
        failure = ElementTree.SubElement(ElementTree.SubElement(suite, "testcase"), "failure")
        failure.text = (
            f"Device server died during 'deviceInfo' on {self.serial} (100ms)"
            "\n at maestro.orchestra.Orchestra.initJsEngine(Orchestra.kt:419)"
        )
        ElementTree.ElementTree(suite).write(self.folder / "junit.xml")
        self.assertTrue(is_driver_startup_failure(self.folder, self.serial))
        self.assertFalse(is_driver_startup_failure(self.folder, "emulator-5592"))
        self.ledger(["tapOnElement"])
        self.assertFalse(is_driver_startup_failure(self.folder, self.serial))

    def test_missing_or_ambiguous_command_evidence_forbids_a_retry(self):
        self.assertFalse(is_offline_before_first_launch(self.folder, self.serial))
        self.ledger()
        other = self.folder / "older"
        other.mkdir()
        (other / "commands.json").write_text("[]")
        self.assertFalse(is_offline_before_first_launch(self.folder, self.serial))
