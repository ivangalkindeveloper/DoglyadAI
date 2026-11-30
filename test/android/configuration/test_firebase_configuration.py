"""Verify Firebase selection through real Gradle tasks in an isolated project.

All Firebase documents here are synthetic. User configuration is never modified.
"""

from __future__ import annotations

import json
import os
import shutil
import subprocess
import tempfile
import unittest
import xml.etree.ElementTree as ET
from pathlib import Path
from unittest.mock import patch


ROOT = Path(__file__).resolve().parents[3]
ANDROID = ROOT / "client/android"
PACKAGES = {
    "local": "com.medical.doglyad.ai.local",
    "development": "com.medical.doglyad.ai.development",
    "production": "com.medical.doglyad.ai",
}


class FirebaseConfigurationTests(unittest.TestCase):
    project: Path

    @classmethod
    def setUpClass(cls) -> None:
        temporary = tempfile.TemporaryDirectory(prefix="doglyad-firebase-test-")
        cls.addClassCleanup(temporary.cleanup)
        cls.project = Path(temporary.name) / "android"
        shutil.copytree(
            ANDROID,
            cls.project,
            symlinks=True,
            ignore=shutil.ignore_patterns(
                "build",
                ".gradle",
                ".git",
                ".kotlin",
                ".idea",
                "config",
                "firebase",
                "local.properties",
                "google-services.json",
                "*.jks",
                "*.keystore",
            ),
        )
        sdk_properties = ANDROID / "local.properties"
        if sdk_properties.is_file():
            shutil.copy2(sdk_properties, cls.project / "local.properties")

    def setUp(self) -> None:
        shutil.rmtree(self.project / "firebase", ignore_errors=True)
        shutil.rmtree(self.project / "config", ignore_errors=True)

    def test_git_dependencies_resolve_with_host_sdk_and_agp(self) -> None:
        sdk_properties = self.project / "local.properties"
        if not sdk_properties.is_file():
            sdk = os.environ.get("ANDROID_HOME") or os.environ.get("ANDROID_SDK_ROOT")
            self.assertIsNotNone(sdk, "This Gradle integration test requires an Android SDK")
            sdk_properties.write_text(f"sdk.dir={sdk}\n")
        with patch.dict(os.environ):
            os.environ.pop("ANDROID_HOME", None)
            os.environ.pop("ANDROID_SDK_ROOT", None)
            output = self._gradle(
                ":DoglyadAI:dependencies",
                "--configuration", "localDebugCompileClasspath",
                ":Router:router-compose:generateDebugRFile",
            )
        self.assertNotIn("FAILED", output)
        for coordinate, project in (
            ("dependency-initializer:4.0.0", "DependencyInitializer:dependency-initializer"),
            ("handler:2.0.0", "Handler:handler"),
            ("router-compose:2.0.0", "Router:router-compose"),
        ):
            self.assertIn(f"io.ivangalkindeveloper:{coordinate} -> project :{project}", output)
        self.assertEqual(list((self.project / "dependencies").rglob("local.properties")), [])

    def test_each_flavor_reads_its_own_config_with_shared_parameter_names(self) -> None:
        folder = self.project / "config"
        folder.mkdir()
        for flavor in PACKAGES:
            environment = "production" if flavor == "production" else "development"
            (folder / f"{flavor}.properties").write_text(
                f"ENVIRONMENT={environment}\nBASE_URL=https://{flavor}.example.invalid\n"
                f"ANDROID_UPDATE_URL=https://store.example.invalid/{flavor}\n"
                "APP_CHECK_DEBUG_TOKEN=test-only-unused-token\n"
            )
        self._gradle(
            ":DoglyadAI:generateLocalDebugBuildConfig",
            ":DoglyadAI:generateDevelopmentDebugBuildConfig",
            ":DoglyadAI:generateProductionReleaseBuildConfig",
        )
        for flavor in PACKAGES:
            source = self._build_config(flavor)
            environment = "production" if flavor == "production" else "development"
            self.assertIn(f'ENVIRONMENT = "{environment}";', source)
            self.assertIn(f'BASE_URL = "https://{flavor}.example.invalid";', source)
            self.assertNotIn("ANDROID_UPDATE_URL", source)
            self.assertNotIn("test-only-unused-token", source)
        (folder / "local.properties").write_text(
            "ENVIRONMENT=development\nBASE_URL=http://192.0.2.7:8000\n"
        )
        self._gradle(":DoglyadAI:generateLocalDebugBuildConfig")
        self.assertIn('BASE_URL = "http://192.0.2.7:8000";', self._build_config("local"))

    def test_fixed_app_check_token_is_generated_only_for_local_debug(self) -> None:
        folder = self.project / "config"
        folder.mkdir()
        token = "00000000-0000-4000-8000-000000000001"
        for flavor in PACKAGES:
            (folder / f"{flavor}.properties").write_text(
                f"APP_CHECK_DEBUG_TOKEN=  {token}  \n"
            )
        variants = [
            (flavor, build_type)
            for flavor in PACKAGES
            for build_type in ("debug", "release")
        ]
        self._gradle(*[
            f":DoglyadAI:generate{flavor.title()}{build_type.title()}ResValues"
            for flavor, build_type in variants
        ])
        for flavor, build_type in variants:
            path = self.project / (
                f"doglyadai/build/generated/res/resValues/{flavor}/{build_type}"
                "/values/gradleResValues.xml"
            )
            values = {node.attrib["name"]: node.text for node in ET.parse(path).getroot()}
            if (flavor, build_type) == ("local", "debug"):
                self.assertEqual(values["firebase_app_check_debug_token"], token)
            else:
                self.assertNotIn("firebase_app_check_debug_token", values)
                self.assertNotIn(token, path.read_text())

        (folder / "local.properties").write_text("APP_CHECK_DEBUG_TOKEN=\n")
        self._gradle(":DoglyadAI:generateLocalDebugResValues")
        path = self.project / "doglyadai/build/generated/res/resValues/local/debug/values/gradleResValues.xml"
        self.assertNotIn("firebase_app_check_debug_token", path.read_text())

    def test_invalid_url_or_environment_is_rejected_without_echoing_values(self) -> None:
        folder = self.project / "config"
        folder.mkdir()
        for contents, expected in [
            ("ENVIRONMENT=production\nBASE_URL=https://fixture.invalid\n", "ENVIRONMENT must be development"),
            ("ENVIRONMENT=development\nBASE_URL=https:/$()/private-host.invalid\n", "BASE_URL must be an absolute HTTPS URL"),
            ("ENVIRONMENT=development\nBASE_URL=http://private-host.invalid\n", "BASE_URL must be an absolute HTTPS URL"),
        ]:
            (folder / "development.properties").write_text(contents)
            output = self._gradle(":DoglyadAI:generateDevelopmentDebugBuildConfig", is_success_expected=False)
            self.assertIn(expected, output)
            self.assertNotIn("private-host.invalid", output)

    def test_application_ids_and_explicit_ci_configuration_without_json(self) -> None:
        self._gradle(
            ":DoglyadAI:generateLocalDebugBuildConfig",
            ":DoglyadAI:generateDevelopmentDebugBuildConfig",
            ":DoglyadAI:generateProductionReleaseBuildConfig",
            ":DoglyadAI:generateLocalDebugResValues",
            ":DoglyadAI:generateDevelopmentDebugResValues",
            ":DoglyadAI:generateProductionReleaseResValues",
            "-Plocal.FIREBASE_APPLICATION_ID=test-only-ci-app",
            "-Plocal.FIREBASE_API_KEY=test-only-ci-key",
            "-Plocal.FIREBASE_PROJECT_ID=test-only-ci-project",
        )
        for flavor, package in PACKAGES.items():
            source = self._build_config(flavor)
            self.assertIn(f'APPLICATION_ID = "{package}";', source)
            if flavor == "local":
                self.assertIn('FIREBASE_APPLICATION_ID = "test-only-ci-app";', source)
                self.assertIn('FIREBASE_API_KEY = "test-only-ci-key";', source)
                self.assertIn('FIREBASE_PROJECT_ID = "test-only-ci-project";', source)
                self.assertEqual(self._firebase_resources(flavor), {
                    "google_app_id": "test-only-ci-app",
                    "google_api_key": "test-only-ci-key",
                    "project_id": "test-only-ci-project",
                })
            else:
                self.assertIn('FIREBASE_APPLICATION_ID = "";', source)

    def test_matching_client_and_environment_take_precedence_over_properties(
        self,
    ) -> None:
        for flavor, package in PACKAGES.items():
            document = self._document(package, flavor)
            document["client"].insert(
                0, self._document("com.example.unrelated", "wrong")["client"][0]
            )
            self._write_document(flavor, document)
        self._gradle(
            ":DoglyadAI:generateLocalDebugBuildConfig",
            ":DoglyadAI:generateDevelopmentDebugBuildConfig",
            ":DoglyadAI:generateProductionReleaseBuildConfig",
            ":DoglyadAI:generateLocalDebugResValues",
            ":DoglyadAI:generateDevelopmentDebugResValues",
            ":DoglyadAI:generateProductionReleaseResValues",
            "-Plocal.FIREBASE_APPLICATION_ID=test-only-stale-property",
            "-Plocal.FIREBASE_API_KEY=test-only-stale-property",
            "-Plocal.FIREBASE_PROJECT_ID=test-only-stale-property",
        )
        for flavor in PACKAGES:
            source = self._build_config(flavor)
            self.assertIn(
                f'FIREBASE_APPLICATION_ID = "test-only-{flavor}-app";', source
            )
            self.assertIn(f'FIREBASE_API_KEY = "test-only-{flavor}-key";', source)
            self.assertIn(
                f'FIREBASE_PROJECT_ID = "test-only-{flavor}-project";', source
            )
            self.assertNotIn("test-only-wrong", source)
            self.assertNotIn("test-only-stale-property", source)
            self.assertEqual(self._firebase_resources(flavor), {
                "google_app_id": f"test-only-{flavor}-app",
                "google_api_key": f"test-only-{flavor}-key",
                "project_id": f"test-only-{flavor}-project",
            })

    def test_old_package_is_rejected_even_with_explicit_properties(self) -> None:
        self._write_document(
            "local", self._document("com.medical.doglyad.local", "old")
        )
        result = self._gradle(
            ":DoglyadAI:generateLocalDebugBuildConfig",
            "-Plocal.FIREBASE_APPLICATION_ID=test-only-ci-app",
            is_success_expected=False,
        )
        self.assertIn(
            "must contain one Android client for com.medical.doglyad.ai.local", result
        )

    def test_missing_required_firebase_value_is_rejected(self) -> None:
        document = self._document(PACKAGES["local"], "local")
        document["project_info"]["project_id"] = " "
        self._write_document("local", document)
        result = self._gradle(
            ":DoglyadAI:generateLocalDebugBuildConfig", is_success_expected=False
        )
        self.assertIn("is missing firebaseProjectId", result)

    def test_invalid_json_is_rejected_without_echoing_contents(self) -> None:
        path = self.project / "firebase/local/google-services.json"
        path.parent.mkdir(parents=True)
        path.write_text("test-only-invalid-document", encoding="utf-8")
        result = self._gradle(
            ":DoglyadAI:generateLocalDebugBuildConfig", is_success_expected=False
        )
        self.assertIn("Invalid JSON in firebase/local/google-services.json", result)
        self.assertNotIn("test-only-invalid-document", result)

    def _gradle(self, *arguments: str, is_success_expected: bool = True) -> str:
        result = subprocess.run(
            [
                str(ANDROID / "gradlew"),
                "--project-dir",
                str(self.project),
                "--console=plain",
                *arguments,
            ],
            cwd=ROOT,
            capture_output=True,
            text=True,
            timeout=240,
        )
        output = result.stdout + result.stderr
        if is_success_expected:
            self.assertEqual(result.returncode, 0, output[-6000:])
        else:
            self.assertNotEqual(result.returncode, 0, output[-6000:])
        return output

    def _build_config(self, flavor: str) -> str:
        build_type = "release" if flavor == "production" else "debug"
        path = (
            self.project
            / f"doglyadai/build/generated/source/buildconfig/{flavor}/{build_type}/com/medical/doglyad/ai/BuildConfig.java"
        )
        return path.read_text(encoding="utf-8")

    def _firebase_resources(self, flavor: str) -> dict[str, str]:
        build_type = "release" if flavor == "production" else "debug"
        path = self.project / f"doglyadai/build/generated/res/resValues/{flavor}/{build_type}/values/gradleResValues.xml"
        return {
            element.attrib["name"]: element.text or ""
            for element in ET.parse(path).getroot().findall("string")
            if element.attrib["name"] in {"google_app_id", "google_api_key", "project_id"}
        }

    def _document(self, package: str, flavor: str) -> dict:
        return {
            "project_info": {"project_id": f"test-only-{flavor}-project"},
            "client": [
                {
                    "client_info": {
                        "mobilesdk_app_id": f"test-only-{flavor}-app",
                        "android_client_info": {"package_name": package},
                    },
                    "api_key": [{"current_key": f"test-only-{flavor}-key"}],
                }
            ],
        }

    def _write_document(self, flavor: str, document: dict) -> None:
        path = self.project / f"firebase/{flavor}/google-services.json"
        path.parent.mkdir(parents=True, exist_ok=True)
        path.write_text(json.dumps(document), encoding="utf-8")


if __name__ == "__main__":
    unittest.main()
