from __future__ import annotations

from pathlib import Path
import tempfile
import unittest

from tools.init_client_local import initialize


class InitClientLocalTests(unittest.TestCase):
    def setUp(self) -> None:
        temporary = tempfile.TemporaryDirectory(prefix="doglyad local config ")
        self.addCleanup(temporary.cleanup)
        self.root = Path(temporary.name)
        self.paths = [
            self.root / "client/ios/Config/Config.Local.xcconfig",
            self.root / "client/android/config/local.properties",
        ]
        self.source = "# fixture\nENVIRONMENT = development\nBASE_URL = old\nAPP_CHECK_DEBUG_TOKEN = fixture-token\n"
        for path in self.paths:
            path.parent.mkdir(parents=True)
            path.write_text(self.source)
            path.chmod(0o600)

    def test_both_urls_use_native_syntax_and_preserve_other_settings(self) -> None:
        initialize(self.root, "192.0.2.5")
        for path, url in zip(self.paths, ["http:/$()/192.0.2.5:8000", "http://192.0.2.5:8000"]):
            self.assertEqual(path.read_text(), self.source.replace("old", url))
            self.assertEqual(path.stat().st_mode & 0o777, 0o600)
        before = [path.read_bytes() for path in self.paths]
        initialize(self.root, "192.0.2.5")
        self.assertEqual(before, [path.read_bytes() for path in self.paths])

    def test_missing_second_file_preserves_first(self) -> None:
        self.paths[1].unlink()
        with self.assertRaises(FileNotFoundError):
            initialize(self.root, "192.0.2.5")
        self.assertEqual(self.paths[0].read_text(), self.source)

    def test_duplicate_or_missing_assignment_prevents_both_writes(self) -> None:
        for source in [self.source + "BASE_URL=duplicate\n", "ENVIRONMENT=development\n"]:
            self.paths[1].write_text(source)
            with self.assertRaises(ValueError):
                initialize(self.root, "192.0.2.5")
            self.assertEqual(self.paths[0].read_text(), self.source)
            self.assertEqual(self.paths[1].read_text(), source)

    def test_invalid_address_preserves_both_files(self) -> None:
        for address in ["", "not-an-address", "192.0.2.999"]:
            with self.assertRaises(ValueError):
                initialize(self.root, address)
            self.assertTrue(all(path.read_text() == self.source for path in self.paths))
