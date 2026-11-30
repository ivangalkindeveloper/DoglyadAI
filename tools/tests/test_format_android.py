from pathlib import Path
import subprocess
import sys
import tempfile
import unittest
from unittest.mock import patch

sys.path.insert(0, str(Path(__file__).resolve().parents[1]))
import format_android


class KotlinArgumentFormattingTests(unittest.TestCase):
    def test_parameters_calls_nested_arguments_and_single_items(self):
        result = format_android.format_source('class Item constructor(val value: String) { fun copy(prefix: String, suffix: String) = Item(prefix + value + suffix) }\nfun make() = Item(listOf("a", "b").joinToString(","))\n')
        self.assertIn('constructor(\n    val value: String,\n)', result)
        self.assertIn('fun copy(\n        prefix: String,\n        suffix: String,\n    )', result)
        self.assertIn('listOf(\n                "a",\n                "b",\n            )', result)
        self.assertIn('joinToString(\n                ",",\n            )', result)
        self.assertEqual(format_android.format_source(result), result)

    def test_comments_raw_strings_interpolations_and_lambdas_are_preserved(self):
        source = '''fun example(value: String, action: (String, Int) -> Unit) {
    call(/* opening */ value, // keep this explanation
        { name -> action(name, 1) }, /* closing */
    )
    val literal = "a, (b), ${call(value, value)}"
    val raw = """first
        second, (third)
    """
    consume(raw)
}
'''
        result = format_android.format_source(source)
        for text in ['/* opening */', '// keep this explanation', '/* closing */', '"a, (b), ${call(value, value)}"', '"""first\n        second, (third)\n    """', '(String, Int) -> Unit']:
            self.assertIn(text, result)
        self.assertEqual(format_android.format_source(result), result)

    def test_empty_calls_types_and_trailing_lambda_syntax(self):
        result = format_android.format_source('fun run() { listOf(1).map { it + 1 }; empty() }\n')
        self.assertIn('fun run()', result)
        self.assertIn('empty()', result)
        self.assertIn(')\n        .map { it + 1 }', result)
        self.assertNotIn('__DOGLYAD_ARGUMENT_BREAK', result)

    def test_annotations_and_default_values(self):
        result = format_android.format_source('@Example(name = "screen", flag = true)\nfun run(value: String = make("x")) = value\n')
        self.assertIn('@Example(\n    name = "screen",\n    flag = true,\n)', result)
        self.assertIn('make(\n            "x",\n        ),', result)
        self.assertEqual(format_android.format_source(result), result)

    def test_invalid_file_prevents_partial_batch_writes(self):
        with tempfile.TemporaryDirectory() as directory:
            first = Path(directory) / 'First.kt'
            second = Path(directory) / 'Invalid.kt'
            first.write_text('fun run(value: Int) = value\n')
            second.write_text('fun broken(\n')
            before = first.read_bytes()
            result = subprocess.run(format_android.formatter_command() + [str(first), str(second)], capture_output=True)
            self.assertNotEqual(result.returncode, 0)
            self.assertEqual(first.read_bytes(), before)

    def test_check_mode_never_writes(self):
        with tempfile.TemporaryDirectory() as directory:
            path = Path(directory) / 'Check.kt'
            path.write_text('fun run(value: Int) = value\n')
            before = path.read_bytes()
            command = format_android.formatter_command()
            result = subprocess.run(command + ['--check', str(path)], capture_output=True)
            self.assertEqual(result.returncode, 1)
            self.assertEqual(path.read_bytes(), before)
            subprocess.run(command + [str(path)], check=True, capture_output=True)
            subprocess.run(command + ['--check', str(path)], check=True, capture_output=True)

    def test_dependencies_configuration_builds_and_links_are_excluded(self):
        with tempfile.TemporaryDirectory() as directory:
            root = Path(directory)
            names = ['client/android/app/src/main/Owned.kt', 'test/android/unit/OwnedTest.kt', 'client/android/dependencies/lib/Upstream.kt', 'client/android/dependencies/lib/kotlin/build.gradle.kts', 'client/android/dependencies/lib/kotlin/settings.gradle.kts', 'client/android/config/Secret.kt', 'client/android/app/build/Generated.kt']
            for name in names:
                path = root / name
                path.parent.mkdir(parents=True, exist_ok=True)
                path.write_text('fun run() {}\n')
            (root / 'client/android/Link.kt').symlink_to(root / names[0])
            with patch.object(format_android, 'ROOT', root):
                actual = {str(path.relative_to(root)) for path in format_android.sources()}
            self.assertEqual(actual, set(names[:2]))
