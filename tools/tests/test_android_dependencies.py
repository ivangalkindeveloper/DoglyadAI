from pathlib import Path
import subprocess
import sys
import tempfile
import unittest

sys.path.insert(0, str(Path(__file__).resolve().parents[1]))
from android_dependencies import source_inventory


class AndroidDependencyInventoryTests(unittest.TestCase):
    def setUp(self):
        self.temporary = tempfile.TemporaryDirectory()
        self.addCleanup(self.temporary.cleanup)
        root = Path(self.temporary.name)
        self.upstream = root / "upstream"
        self.repository = root / "application"
        self.relative = Path("client/android/dependencies/library")
        self.checkout = self.repository / self.relative
        self.git(root, "init", "--quiet", str(self.upstream))
        (self.upstream / ".gitignore").write_text("build/\n.gradle/\nlocal.properties\n")
        (self.upstream / "Library.kt").write_text("class Library\n")
        self.git(self.upstream, "add", ".")
        self.git(self.upstream, "commit", "--quiet", "-m", "Fixture")
        self.git(root, "init", "--quiet", str(self.repository))
        self.git(self.repository, "-c", "protocol.file.allow=always", "submodule", "add", "--quiet", str(self.upstream), str(self.relative))

    def git(self, root, *arguments):
        return subprocess.check_output(
            ["git", "-c", "user.name=Fixture", "-c", "user.email=fixture@example.invalid", "-c", "commit.gpgsign=false", "-C", str(root), *arguments],
            stderr=subprocess.PIPE,
            text=True,
        ).strip()

    def test_inventory_records_revision_manifest_and_actual_sources(self):
        before = source_inventory(self.repository)
        self.assertIn(".gitmodules", before)
        self.assertIn(f"gitlink:{self.relative}", before)
        self.assertIn(str(self.relative / "Library.kt"), before)
        self.assertFalse(any(key.endswith("/.git") for key in before))
        (self.checkout / "Library.kt").write_text("class ChangedLibrary\n")
        after = source_inventory(self.repository)
        self.assertNotEqual(before[str(self.relative / "Library.kt")], after[str(self.relative / "Library.kt")])
        self.assertEqual(before[f"gitlink:{self.relative}"], after[f"gitlink:{self.relative}"])

    def test_ignored_build_outputs_and_machine_paths_do_not_change_inventory(self):
        before = source_inventory(self.repository)
        for name in ("build/generated.kt", ".gradle/cache.bin", "local.properties"):
            path = self.checkout / name
            path.parent.mkdir(parents=True, exist_ok=True)
            path.write_text("machine-specific value")
        self.assertEqual(before, source_inventory(self.repository))

    def test_revision_change_is_detected_even_when_sources_are_identical(self):
        before = source_inventory(self.repository)
        self.git(self.checkout, "commit", "--quiet", "--allow-empty", "-m", "New revision")
        after = source_inventory(self.repository)
        self.assertNotEqual(before[f"gitlink:{self.relative}"], after[f"gitlink:{self.relative}"])

    def test_uninitialized_dependency_fails_with_setup_command(self):
        self.git(self.repository, "submodule", "deinit", "--force", "--all")
        with self.assertRaisesRegex(ValueError, "git submodule update --init --recursive"):
            source_inventory(self.repository)

    def test_new_source_and_deleted_source_change_inventory(self):
        before = source_inventory(self.repository)
        (self.checkout / "New.kt").write_text("class New\n")
        (self.checkout / "Library.kt").unlink()
        after = source_inventory(self.repository)
        self.assertNotEqual(before, after)
        self.assertIn(str(self.relative / "New.kt"), after)
        self.assertNotIn(str(self.relative / "Library.kt"), after)
