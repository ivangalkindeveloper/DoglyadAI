from __future__ import annotations

from contextlib import redirect_stdout
import io
from pathlib import Path
import subprocess
import sys
import unittest
from unittest.mock import patch

sys.path.insert(0, str(Path(__file__).resolve().parents[1] / "scripts"))
from android_capture import configure_capture_status_bar


class CaptureStatusBarTests(unittest.TestCase):
    def test_device_clock_stays_real_and_a_missing_demo_preference_allows_capture(self):
        calls = []
        adb = ["/sdk/platform-tools/adb", "-s", "emulator-5580"]

        def execute(command, **kwargs):
            self.assertEqual(command[:4], [*adb, "shell"])
            calls.append(command[4:])
            if "dismiss-keyguard" in command:
                raise subprocess.TimeoutExpired(command, kwargs["timeout"])
            return subprocess.CompletedProcess(command, 1 if "clock" in command else 0)

        with (
            patch("android_capture.subprocess.run", side_effect=execute),
            redirect_stdout(io.StringIO()),
        ):
            configure_capture_status_bar(adb)
        self.assertTrue(any(cmd[-3:] == ["-e", "hhmm", "0941"] for cmd in calls))
        self.assertTrue(any("notifications" in cmd for cmd in calls))
        self.assertTrue(
            all(cmd[0] in {"am", "input", "settings", "wm"} for cmd in calls)
        )
