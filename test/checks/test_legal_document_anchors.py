"""Keep the document screenshots anchored to headings that exist in the Russian legal pages."""

from __future__ import annotations

from html.parser import HTMLParser
from pathlib import Path
import re
import unittest

import yaml

ROOT = Path(__file__).resolve().parents[2]


class RussianDocumentHeadings(HTMLParser):
    def __init__(self):
        super().__init__()
        self.sections = []
        self.headings = []
        self.text = None

    def handle_starttag(self, tag, attrs):
        if tag == "div":
            self.sections.append(dict(attrs).get("id"))
        elif tag == "h2" and "content-ru" in self.sections:
            self.text = []

    def handle_data(self, data):
        if self.text is not None:
            self.text.append(data)

    def handle_endtag(self, tag):
        if tag == "div" and self.sections:
            self.sections.pop()
        elif tag == "h2" and self.text is not None:
            self.headings.append("".join(self.text).strip())
            self.text = None


class LegalDocumentAnchorTests(unittest.TestCase):
    def test_scroll_capture_reaches_the_first_and_last_section_of_each_legal_document(
        self,
    ):
        for document, slug in [
            ("privacy", "privacy-policy"),
            ("terms", "terms-and-conditions"),
        ]:
            with self.subTest(document=document):
                headings = RussianDocumentHeadings()
                headings.feed((ROOT / "docs/legal" / slug / "index.html").read_text())
                flow = ROOT / "test/modules/WebDocument/e2e" / (document + ".yaml")
                _, commands = yaml.safe_load_all(flow.read_text())
                first_capture = next(
                    i for i, c in enumerate(commands)
                    if c.get("takeScreenshot") == "WebDocument-" + document
                )
                first = commands[first_capture - 2]
                settling = commands[first_capture - 1]["runFlow"]
                self.assertEqual(settling["when"], {"platform": "Android"})
                self.assertIn("waitForAnimationToEnd", settling["commands"][0])
                last = commands[
                    next(
                        i
                        for i, c in enumerate(commands)
                        if c.get("takeScreenshot") == "WebDocument-" + document + "-end"
                    )
                    - 1
                ]
                self.assertTrue(headings.headings)
                self.assertIsNotNone(
                    re.fullmatch(
                        first["extendedWaitUntil"]["visible"]["text"],
                        headings.headings[0],
                    )
                )
                self.assertIsNotNone(
                    re.fullmatch(
                        last["runFlow"]["env"]["LAST_HEADING"],
                        headings.headings[-1],
                    )
                )

    def test_each_platform_scrolls_to_the_requested_last_heading(self):
        helper = ROOT / "test/maestro/support/scroll-to-document-end.yaml"
        _, branches = yaml.safe_load_all(helper.read_text())
        self.assertEqual([item["runFlow"]["when"]["platform"] for item in branches], ["iOS", "Android"])
        for branch in branches:
            commands = branch["runFlow"]["commands"]
            if branch["runFlow"]["when"]["platform"] == "Android":
                repeated, final_swipe, final, contact = commands
                repeat = repeated["repeat"]
                heading = final["assertVisible"]
                self.assertEqual(heading["text"], "${LAST_HEADING}")
                self.assertEqual(repeat["while"]["notVisible"], heading)
                self.assertGreater(heading["height"] - heading["tolerance"], 0)
                self.assertEqual(heading["below"], {"id": "bottomSheet.close"})
                self.assertEqual(final_swipe, repeat["commands"][0])
                address = contact["assertVisible"]
                self.assertRegex("support@doglyad.ru", address["text"])
                self.assertGreater(address["height"] - address["tolerance"], 0)
                self.assertGreater(repeat["times"], 0)
                self.assertGreater(repeat["commands"][0]["swipe"]["duration"], 1)
            else:
                (command,) = commands
                scroll = command["scrollUntilVisible"]
                self.assertEqual(scroll["element"], {"text": "${LAST_HEADING}"})
                self.assertEqual(scroll["direction"], "DOWN")
