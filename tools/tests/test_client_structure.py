from __future__ import annotations

import unittest
from pathlib import Path
import tempfile
from unittest.mock import patch

from tools import client_structure
from tools.client_structure import kotlin_method_names


class KotlinMethodInventoryTests(unittest.TestCase):
    def test_corresponding_directories_use_platform_casing_and_exact_filenames(self):
        with tempfile.TemporaryDirectory() as temporary:
            root = Path(temporary)
            swift = root / "client/ios/DoglyadAI/Feature/ViewModel/State/FeatureStateProtocol.swift"
            swift.parent.mkdir(parents=True)
            swift.write_text("protocol FeatureStateProtocol {}\n")
            android = root / "client/android/doglyadai/src/main/kotlin/com/medical/doglyad/ai"
            kotlin = android / "feature/viewmodel/state/FeatureStateInterface.kt"
            kotlin.parent.mkdir(parents=True)
            kotlin.write_text("interface FeatureStateInterface\n")
            with (
                patch.object(client_structure, "ROOT", root),
                patch.object(client_structure, "MODULES", {"DoglyadAI": ("DoglyadAI", "com/medical/doglyad/ai")}),
            ):
                result = client_structure._inventory()["modules"]["DoglyadAI"]
                self.assertEqual(result["androidFiles"], 1)
                self.assertEqual(result["missingCounterparts"], [])
                self.assertEqual(result["differentPaths"], [])
                misplaced = android / "feature/state/FeatureStateInterface.kt"
                misplaced.parent.mkdir(parents=True)
                kotlin.rename(misplaced)
                result = client_structure._inventory()["modules"]["DoglyadAI"]
                self.assertEqual(len(result["differentPaths"]), 1)

    def test_extension_receivers_preserve_shared_method_names(self):
        source = """
fun Instant.localized(locale: Locale): String = ""
fun DNeuralVoiceGender.Companion.fromSpokenWord(text: String): DNeuralVoiceGender? = null
fun <T> List<T>.firstValid(predicate: (T) -> Boolean): T? = null
fun String?.orDefault(): String = ""
"""
        self.assertEqual(
            kotlin_method_names(source),
            {"localized", "fromSpokenWord", "firstValid", "orDefault"},
        )

    def test_ordinary_and_suspend_members_are_retained(self):
        source = """
override suspend fun save(value: Value) {}
private fun load(): Value = Value()
fun <T> emit(value: T) {}
"""
        self.assertEqual(kotlin_method_names(source), {"save", "load", "emit"})

    def test_receiver_names_and_calls_are_not_reported_as_methods(self):
        self.assertEqual(
            kotlin_method_names("fun Type.Companion.parse(value: String) = other.decode(value)"),
            {"parse"},
        )
