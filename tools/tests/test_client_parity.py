from pathlib import Path
import sys
import tempfile
import unittest
from unittest.mock import patch

sys.path.insert(0, str(Path(__file__).resolve().parents[1]))
from client_parity import enum_cases
import client_parity


class NativeSourceInventoryTests(unittest.TestCase):
    def test_native_patch_and_build_inputs_are_reviewed_without_generated_outputs(self):
        with tempfile.TemporaryDirectory() as temporary:
            root = Path(temporary)
            android = root / "client/android"
            native = android / "doglyadaispeech/native"
            native.mkdir(parents=True)
            for name in ("whisperkit.patch", "headers.json", "prepare.py", "CMakeLists.txt"):
                (native / name).write_text("original")
            generated = android / "doglyadaispeech/.cxx/cache.kt"
            generated.parent.mkdir(parents=True)
            generated.write_text("generated")
            with patch.multiple(client_parity, ROOT=root, ANDROID=android, IOS=root / "client/ios"), patch.object(client_parity, "dependency_source_inventory", return_value={}):
                before = client_parity.source_inventory()
                self.assertEqual(len(before), 4)
                (native / "whisperkit.patch").write_text("changed")
                after = client_parity.source_inventory()
                self.assertNotEqual(before, after)


class KotlinEnumContractTests(unittest.TestCase):
    def test_serialized_names_survive_multiline_annotation_arguments(self):
        inline = 'enum class Availability { @SerialName("Available") available, missing }'
        multiline = '''enum class Availability {
    @SerialName(
        "Available",
    )
    available,
    missing,
}'''
        self.assertEqual(enum_cases(inline, 'Availability', False), {'Available', 'missing'})
        self.assertEqual(enum_cases(multiline, 'Availability', False), {'Available', 'missing'})

    def test_comma_inside_serialized_value_is_not_an_entry_separator(self):
        self.assertEqual(enum_cases('enum class Example { @SerialName("a,b",) first, second, }', 'Example', False), {'a,b', 'second'})

    def test_unknown_entry_syntax_cannot_silently_drop_a_contract(self):
        with self.assertRaises(ValueError):
            enum_cases('enum class Example { value(42) }', 'Example', False)


class SwiftFieldContractTests(unittest.TestCase):
    def test_access_modifiers_do_not_hide_serialized_fields(self):
        source = """struct Request: Codable {
    private let token: String
    let value: Int
    public private(set) var status: String
    fileprivate var hint: String

    init(
        token: String,
    ) {
        self.token = token
    }

    private var computed: String { token }
}
"""
        self.assertEqual(
            client_parity.swift_fields(source, "Request"),
            ["token", "value", "status", "hint"],
        )
