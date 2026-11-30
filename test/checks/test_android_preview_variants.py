from pathlib import Path
import sys
import unittest

sys.path.insert(0, str(Path(__file__).resolve().parents[1] / "scripts"))
from android_catalog import catalog


class AndroidPreviewVariantTests(unittest.TestCase):
    def test_store_presentations_have_distinct_captures_and_one_ios_anchor(self):
        registered = catalog()
        images = [
            image
            for image in registered["images"]
            if image["module"] == "NewVersion" and image["kind"] == "render"
        ]
        self.assertEqual(
            [image["function"] for image in images],
            ["NewVersionPreview01", "NewVersionPreview02"],
        )
        base, variant = images
        self.assertNotIn("platformVariant", base)
        self.assertEqual(variant["platformVariant"], "unknownStore")
        self.assertEqual(base["iosAnchor"], variant["iosAnchor"])
        self.assertEqual(
            base["iosAnchor"]["state"], "NewVersionDefaultState MandatoryUpdate"
        )
        for field in ("id", "filename", "nativeCase"):
            self.assertNotEqual(base[field], variant[field])
        for image in images:
            self.assertIn(image["nativeCase"], registered["nativeCases"])
