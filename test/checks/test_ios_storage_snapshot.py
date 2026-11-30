from __future__ import annotations

from contextlib import closing
import io
import json
from pathlib import Path
import plistlib
import sqlite3
import sys
import tempfile
import unittest
from unittest.mock import patch

from PIL import Image

sys.path.insert(0, str(Path(__file__).resolve().parents[1] / "scripts"))
import local_evidence
import report_evidence


class IOSStorageSnapshotTests(unittest.TestCase):
    def setUp(self):
        self.temporary = tempfile.TemporaryDirectory()
        self.addCleanup(self.temporary.cleanup)
        self.container = Path(self.temporary.name)
        self.store = self.container / "Library/Application Support/default.store"
        self.store.parent.mkdir(parents=True)
        self.patient = "Regression Storage Schema"
        image = io.BytesIO()
        Image.new("RGB", (30, 20), "gray").save(image, format="PNG")
        with closing(sqlite3.connect(self.store)) as db, db:
            db.executescript("""
                CREATE TABLE ZULTRASOUNDEXAMINATIONREPORTDB
                    (Z_PK INTEGER PRIMARY KEY, Z_OPT INTEGER, ZID BLOB,
                     ZEXAMINATIONDATA INTEGER, ZACTUALMODELREPORT INTEGER);
                CREATE TABLE ZULTRASOUNDEXAMINATIONDATADB
                    (Z_PK INTEGER PRIMARY KEY, Z_OPT INTEGER, ZPATIENTNAME TEXT,
                     ZULTRASOUNDEXAMINATIONTYPEID TEXT);
                CREATE TABLE ZULTRASOUNDEXAMINATIONMODELREPORTDB
                    (Z_PK INTEGER PRIMARY KEY, Z_OPT INTEGER, ZID BLOB, ZDATE REAL,
                     ZMODELID TEXT, ZGENERATION INTEGER, ZREPORTDESCRIPTION TEXT,
                     ZCONCLUSION TEXT, ZRECOMMENDATIONS TEXT, ZDESCRIPTIONREMARKS TEXT,
                     Z_42PREVIOUSMODELREPORTS INTEGER);
                CREATE TABLE ZULTRASOUNDREPORTGENERATIONDB
                    (Z_PK INTEGER PRIMARY KEY, Z_OPT INTEGER, ZSTATUS TEXT);
                CREATE TABLE ZULTRASOUNDEXAMINATIONSCANPHOTODB
                    (Z_PK INTEGER PRIMARY KEY, Z_OPT INTEGER, ZID BLOB, ZDATA BLOB,
                     Z_19PHOTOS INTEGER);
                CREATE TABLE ZULTRASOUNDEXAMINATIONDRAFTPHOTODB
                    (Z_PK INTEGER PRIMARY KEY, Z_OPT INTEGER, ZDATA BLOB, ZPOSITION INTEGER);
                CREATE TABLE ZSETTINGSAIDB (Z_PK INTEGER PRIMARY KEY, Z_OPT INTEGER);
                CREATE TABLE ZULTRASOUNDEXAMINATIONPHOTOREMARKSDB
                    (Z_PK INTEGER PRIMARY KEY, Z_OPT INTEGER);
                CREATE TABLE ZULTRASOUNDEXAMINATIONPHOTOREMARKPOINTDB
                    (Z_PK INTEGER PRIMARY KEY, Z_OPT INTEGER);
                CREATE TABLE ZULTRASOUNDEXAMINATIONTEMPLATEDB
                    (Z_PK INTEGER PRIMARY KEY, Z_OPT INTEGER);
                CREATE TABLE ZULTRASOUNDEXAMINATIONDRAFTDB
                    (Z_PK INTEGER PRIMARY KEY, Z_OPT INTEGER);
                INSERT INTO ZULTRASOUNDEXAMINATIONREPORTDB VALUES (1,1,x'01',7,10);
                INSERT INTO ZULTRASOUNDEXAMINATIONMODELREPORTDB
                    VALUES (10,1,x'10',2,'new-model',2,'New report','New conclusion',NULL,NULL,NULL);
                INSERT INTO ZULTRASOUNDEXAMINATIONMODELREPORTDB
                    VALUES (11,1,x'11',1,'old-model',1,'Old report','Old conclusion',NULL,NULL,1);
                INSERT INTO ZULTRASOUNDREPORTGENERATIONDB VALUES (1,1,'completed'),(2,1,'completed');
                INSERT INTO ZULTRASOUNDEXAMINATIONTEMPLATEDB VALUES (1,1);
                INSERT INTO ZULTRASOUNDEXAMINATIONDRAFTDB VALUES (1,1);
            """)
            db.execute(
                "INSERT INTO ZULTRASOUNDEXAMINATIONDATADB VALUES (7,1,?,'thyroidGland')",
                (self.patient,),
            )
            db.execute(
                "INSERT INTO ZULTRASOUNDEXAMINATIONSCANPHOTODB VALUES (1,1,x'02',?,7)",
                (image.getvalue(),),
            )
            db.execute(
                "INSERT INTO ZULTRASOUNDEXAMINATIONDRAFTPHOTODB VALUES (1,1,?,0)",
                (image.getvalue(),),
            )
        preferences = (
            self.container / "Library/Preferences/com.medical.doglyad.local.plist"
        )
        preferences.parent.mkdir(parents=True)
        preferences.write_bytes(
            plistlib.dumps(
                {
                    "settingsAI": json.dumps(
                        {"selectedNeuralModelId": "new-model", "isMarkdown": True}
                    ).encode(),
                    "selectedUltrasoundExaminationTemplateId": "template",
                }
            )
        )

    def test_readers_preserve_current_schema_data_and_response_relationships(self):
        before = self.store.read_bytes()
        with patch("subprocess.check_output", return_value=str(self.container)):
            local = local_evidence.snapshot(
                "owned-simulator", "com.medical.doglyad.local"
            )
            report = report_evidence.snapshot(
                "owned-simulator", "com.medical.doglyad.local", self.patient
            )
        self.assertEqual(local["reports"]["count"], 1)
        self.assertEqual(local["templates"]["count"], 1)
        self.assertEqual(local["draft"]["count"], 1)
        self.assertEqual(local["draftPhotoAspects"], ["landscape"])
        self.assertEqual(
            local["settingsAIValues"]["selectedNeuralModelId"], "new-model"
        )
        self.assertIn(
            "selectedUltrasoundExaminationTemplateId", local["presentPreferences"]
        )
        self.assertEqual(report["id"], "01")
        self.assertEqual(report["photoCount"], 1)
        self.assertEqual(
            [
                (v["id"], v["actual"], v["modelId"], v["status"])
                for v in report["versions"]
            ],
            [
                ("11", False, "old-model", "completed"),
                ("10", True, "new-model", "completed"),
            ],
        )
        self.assertEqual(self.store.read_bytes(), before)

    def test_missing_table_is_a_schema_failure_not_an_empty_store(self):
        with closing(sqlite3.connect(self.store)) as db, db:
            db.execute("DROP TABLE ZULTRASOUNDEXAMINATIONDRAFTDB")
        with patch("subprocess.check_output", return_value=str(self.container)):
            with self.assertRaisesRegex(ValueError, "schema changed"):
                local_evidence.snapshot("owned-simulator", "com.medical.doglyad.local")

    def test_evidence_tables_match_current_clinical_swiftdata_entities(self):
        root = Path(__file__).resolve().parents[2]
        entities = root / "client/ios/DoglyadAIDatabase/Entity"
        expected = {
            "Z" + path.stem.upper()
            for path in entities.glob("*.swift")
            if "@Model" in path.read_text() and not path.stem.startswith("Billing")
        }
        self.assertEqual(
            {table for tables in local_evidence.TABLES.values() for table in tables},
            expected,
        )
