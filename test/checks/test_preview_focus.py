from pathlib import Path
import json
import re
import sys
import unittest
import yaml

sys.path.insert(0, str(Path(__file__).resolve().parents[1] / 'scripts'))
from catalog import ROOT, extract, generated
from android_catalog import catalog


class PreviewFocusTests(unittest.TestCase):
    def test_every_editable_module_field_has_both_platform_previews(self):
        expected = {}
        for path in (ROOT / 'client/ios/DoglyadAI/Application/Module').rglob('*.swift'):
            if 'Preview' in path.parts:
                continue
            source = path.read_text()
            fields = re.findall(r'DTextFieldFocus\(\s*value:\s*\.?([A-Za-z]\w*)\s*,', source)
            self.assertEqual(len(fields), len(re.findall(r'\bDTextField\(', source)), str(path))
            if not fields:
                continue
            owner = next(parent for parent in path.parents if (parent / 'Preview').is_dir())
            module = owner.name
            expected.setdefault(module, set()).update('true' if field == 'true' else module + 'Focus.' + field for field in fields)
        ios = {}
        for preview in extract():
            match = re.search(r'\.previewFocus\(\s*value:\s*([\w.]+)\s*,?\s*\)', preview['body'])
            if match:
                module = Path(preview['source']).stem.removesuffix('Preview')
                ios.setdefault(module, set()).add(match[1])
        self.assertEqual(ios, expected)
        android = {}
        for path in (ROOT / 'client/android/doglyadai/src/debug').rglob('*Preview.kt'):
            matches = re.findall(r'DPreviewFocusModifier\(\s*([\w.]+)\s*,?', path.read_text())
            if matches:
                android[path.stem.removesuffix('Preview')] = set(matches)
        self.assertEqual(android, expected)

    def test_focused_captures_wait_for_native_focus_keyboard_and_toolbar(self):
        output = generated()
        flows = [yaml.safe_load_all(value) for name, value in output.items() if name.endswith('.yaml')]
        focused_scan_fields = {}
        for preview in json.loads(output['catalog.json'])['atlas']:
            if preview['screen'] == 'Scan' and ' Focused' in preview['title']:
                field = preview['title'].rsplit(' Focused', 1)[1]
                focused_scan_fields[preview['id']] = field[0].lower() + field[1:]
        self.assertEqual(len(focused_scan_fields), 6)
        count = 0
        for documents in flows:
            metadata, commands = list(documents)
            wait = {'extendedWaitUntil': {'visible': {'id': 'preview.focus.ready'}, 'timeout': 15000}}
            if wait not in commands:
                continue
            count += 1
            introduction = {'text': r'(?s)^Speed up your typing.*compose a word\.$'}
            dismiss = {'runFlow': {
                'when': {'visible': introduction},
                'commands': [{'tapOn': {'text': '^Continue$'}}],
            }}
            hidden = {'assertNotVisible': introduction}
            self.assertIn(dismiss, commands)
            self.assertIn(hidden, commands)
            self.assertGreater(commands.index(dismiss), commands.index(wait))
            self.assertGreater(commands.index(hidden), commands.index(dismiss))
            self.assertLess(commands.index(hidden), len(commands) - 2)
            if metadata['name'] in focused_scan_fields:
                field = focused_scan_fields[metadata['name']]
                selected = {'assertVisible': {'id': 'scan.' + field, 'enabled': True}}
                self.assertIn(selected, commands)
                self.assertGreater(commands.index(selected), commands.index(wait))
                if field != 'patientName':
                    self.assertNotIn({'assertVisible': {'id': 'scan.patientName', 'enabled': True}}, commands)
            self.assertIn({'assertVisible': {'id': 'keyboard.done'}}, commands)
            for identifier in ['keyboard.previous', 'keyboard.next']:
                self.assertTrue(any(c in commands for c in [{'assertVisible': {'id': identifier}}, {'assertNotVisible': {'id': identifier}}]))
            self.assertEqual(commands[-2], 'waitForAnimationToEnd')
            self.assertIn('takeScreenshot', commands[-1])
        android = [image for image in catalog()['images'] if ' Focused' in image['state']]
        self.assertEqual(count, len(android))
        self.assertGreater(count, 0)
