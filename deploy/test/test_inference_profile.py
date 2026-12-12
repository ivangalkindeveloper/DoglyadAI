from __future__ import annotations

import copy
import json
import os
import shutil
import subprocess
import sys
import tempfile
import unittest
from pathlib import Path
from unittest.mock import patch

sys.path.insert(0, str(Path(__file__).resolve().parents[1] / "inference"))

import render
import start
from compose_document import compose_document
from host_profile import HostProfile

DIRECTORY = Path(__file__).resolve().parents[1] / "inference"


class InferenceProfileTests(unittest.TestCase):
    def setUp(self) -> None:
        self.profile = HostProfile.load(DIRECTORY / "profiles/dgx-spark.json")
        self.temporary = tempfile.TemporaryDirectory()
        self.addCleanup(self.temporary.cleanup)
        self.output = Path(self.temporary.name) / "host"

    def render(self, *args: str) -> int:
        with patch.object(
            sys,
            "argv",
            [
                "render",
                "--profile",
                str(DIRECTORY / "profiles/dgx-spark.json"),
                "--output",
                str(self.output),
                *args,
            ],
        ):
            return render.main()

    def test_each_profile_exposes_only_its_own_models_and_private_engines(self) -> None:
        for name, count in [("dgx-spark", 4), ("medgemma-4b-amd64", 1)]:
            profile = HostProfile.load(DIRECTORY / f"profiles/{name}.json")
            document = compose_document(profile)
            backend = document["services"]["backend_inference"]
            routes = json.loads(backend["environment"]["VLLM_ENDPOINTS"])
            self.assertEqual(len(routes), count)
            self.assertEqual(routes, profile.endpoints)
            self.assertEqual(backend["environment"]["SERVED_MODEL_ID"], "")
            self.assertNotIn("env_file", backend)
            for model, service in profile.models.items():
                engine = document["services"][service]
                self.assertNotIn("ports", engine)
                self.assertNotIn("network_mode", engine)
                settings = next(
                    item for item in profile.data["models"] if item["modelId"] == model
                )
                self.assertEqual(
                    engine["command"][0],
                    "/model" if "weightsDirectory" in settings else model,
                )
                self.assertEqual(engine["command"][2], model)
                self.assertEqual(engine["platform"], f"linux/{profile.architecture}")
                self.assertIn("--no-enable-log-requests", engine["command"])
            self.assertNotIn("HF_TOKEN", json.dumps(document))

    def test_rejects_invalid_profiles_before_any_files_are_written(self) -> None:
        changes = [
            lambda p: p["models"].append(copy.deepcopy(p["models"][0])),
            lambda p: p["models"][0].update(service="backend_inference"),
            lambda p: p["models"][0].update(service="bad;cmd"),
            lambda p: p["models"][0].update(modelId="${HF_TOKEN}"),
            lambda p: p["models"][0].update(gpuMemoryUtilization=1.1),
            lambda p: p["models"][0].update(mmProcessorCacheGb=-1),
            lambda p: p["models"][0].update(mmProcessorCacheGb=True),
            lambda p: p["models"][0].update(mmProcessorCacheGb=float("nan")),
            lambda p: p["models"][0].update(mmProcessorCacheGb=float("inf")),
            lambda p: p.update(maxRestartAttempts=0),
            lambda p: p.update(maxRestartAttempts=True),
            lambda p: p.update(maxRestartAttempts=1.5),
            lambda p: p.update(isPageCacheReclaimEnabled="true"),
            lambda p: p["models"][0].update(maxModelLen=True),
            lambda p: p["models"][0].update(maxAudio=-1),
            lambda p: p["models"][0].update(maxVideos=True),
            lambda p: p["models"][0].update(maxAudio=0.5),
            lambda p: p["models"][0].update(tensorParallelSize=2),
            lambda p: p["models"][0].update(gpuDeviceIds=["0", "0"]),
            lambda p: p["models"][0].update(isEager="true"),
            lambda p: p["models"][0].update(isRemoteCodeTrusted="true"),
            lambda p: p["models"][0].update(image="hulu-med:latest"),
            lambda p: p["models"][0].update(chatTemplateKwargs=[]),
            lambda p: p["models"][0].update(chatTemplateKwargs={"": 1}),
            lambda p: p["models"][0].update(chatTemplateKwargs={"value": float("nan")}),
            lambda p: p["models"][0].update(unknownSetting=1),
            lambda p: p.update(vllmImage="vllm/vllm-openai:latest"),
            lambda p: p.update(models=[]),
        ]
        for change in changes:
            with self.subTest(change=change):
                data = copy.deepcopy(self.profile.data)
                change(data)
                with self.assertRaises(ValueError):
                    HostProfile(data, self.profile.server_config)

    def test_duplicate_json_keys_are_rejected(self) -> None:
        path = Path(self.temporary.name) / "duplicate.json"
        path.write_text('{"serverConfig":"a", "serverConfig":"b"}')
        with self.assertRaisesRegex(ValueError, "Duplicate"):
            HostProfile.load(path)

    def test_dgx_bounds_cache_concurrency_and_failure_restarts(self) -> None:
        document = compose_document(self.profile)
        self.assertEqual(
            self.profile.server_config["generation"]["max_concurrent_requests"], 2
        )
        for service in [*self.profile.models.values(), "backend_inference"]:
            self.assertEqual(document["services"][service]["restart"], "on-failure:3")
        for service in self.profile.models.values():
            command = document["services"][service]["command"]
            self.assertEqual(
                command[command.index("--mm-processor-cache-gb") + 1], "0.5"
            )
            self.assertEqual(command[command.index("--max-num-seqs") + 1], "2")
        other = HostProfile.load(DIRECTORY / "profiles/medgemma-4b-amd64.json")
        previous = compose_document(other)
        for service in [*other.models.values(), "backend_inference"]:
            self.assertEqual(previous["services"][service]["restart"], "unless-stopped")
        for service in other.models.values():
            self.assertNotIn(
                "--mm-processor-cache-gb", previous["services"][service]["command"]
            )

    def test_e4b_disables_unused_modalities_and_thinking(self) -> None:
        model = next(
            item
            for item in self.profile.data["models"]
            if item["modelId"] == "google/medgemma-2-E4B-it"
        )
        command = compose_document(self.profile)["services"][model["service"]][
            "command"
        ]
        self.assertEqual(
            json.loads(command[command.index("--limit-mm-per-prompt") + 1]),
            {"image": 6, "video": 0, "audio": 0},
        )
        self.assertEqual(
            json.loads(command[command.index("--default-chat-template-kwargs") + 1]),
            {"enable_thinking": False},
        )
        self.assertEqual(
            command[command.index("--kv-cache-memory-bytes") + 1], str(2 * 1024**3)
        )
        self.assertEqual(self.profile.data["models"][0]["modelId"], model["modelId"])
        self.assertEqual(
            self.profile.data["models"][-1]["modelId"], "google/medgemma-27b-it"
        )

    def test_processor_cache_can_be_disabled_explicitly(self) -> None:
        data = copy.deepcopy(self.profile.data)
        data["models"][0]["mmProcessorCacheGb"] = 0
        document = compose_document(HostProfile(data, self.profile.server_config))
        command = document["services"][data["models"][0]["service"]]["command"]
        self.assertEqual(command[command.index("--mm-processor-cache-gb") + 1], "0")

    def test_local_checkpoint_is_read_only_and_preserves_served_model_id(self) -> None:
        model = self.profile.data["models"][-1]
        engine = compose_document(self.profile)["services"][model["service"]]
        self.assertEqual(
            engine["command"][:3], ["/model", "--served-model-name", model["modelId"]]
        )
        self.assertNotIn("--revision", engine["command"])
        self.assertIn(
            {
                "type": "bind",
                "source": model["weightsDirectory"],
                "target": "/model",
                "read_only": True,
                "bind": {"create_host_path": False},
            },
            engine["volumes"],
        )
        remote = copy.deepcopy(self.profile.data)
        del remote["models"][-1]["weightsDirectory"]
        remote["models"][-1]["revision"] = "2d3e00ea38b50018bf5dd3aa1009457cd2d5a48f"
        previous = compose_document(HostProfile(remote, self.profile.server_config))
        current = compose_document(self.profile)
        for service in ("vllm_medgemma_2_e4b", "backend_inference"):
            self.assertEqual(
                current["services"][service], previous["services"][service]
            )

    def test_local_checkpoint_rejects_unsafe_paths_and_remote_revision(self) -> None:
        for path in (
            "relative/model",
            "/",
            "/models/../model",
            "/models//model",
            "/models/${MODEL}",
            "/models/a:ro",
            "/models/a\n",
        ):
            with self.subTest(path=path):
                data = copy.deepcopy(self.profile.data)
                data["models"][-1]["weightsDirectory"] = path
                with self.assertRaises(ValueError):
                    HostProfile(data, self.profile.server_config)
        data = copy.deepcopy(self.profile.data)
        data["models"][-1]["revision"] = "a" * 40
        with self.assertRaises(ValueError):
            HostProfile(data, self.profile.server_config)

    def test_ngram_configuration_is_serialized_as_one_cli_argument(self) -> None:
        document = compose_document(self.profile)
        for settings in self.profile.data["models"]:
            service = settings["service"]
            command = document["services"][service]["command"]
            if "speculativeConfig" not in settings:
                self.assertNotIn("--speculative-config", command)
                continue
            self.assertEqual(command.count("--speculative-config"), 1)
            config = json.loads(command[command.index("--speculative-config") + 1])
            self.assertEqual(
                config,
                {
                    "method": "ngram",
                    "num_speculative_tokens": 8,
                    "prompt_lookup_min": 2,
                    "prompt_lookup_max": 5,
                },
            )
        other = HostProfile.load(DIRECTORY / "profiles/medgemma-4b-amd64.json")
        for service in other.models.values():
            self.assertNotIn(
                "--speculative-config",
                compose_document(other)["services"][service]["command"],
            )

    def test_custom_runtime_is_pinned_and_trust_is_opt_in(self) -> None:
        document = compose_document(self.profile)
        hulu_services = {"vllm_hulu_med_32b", "vllm_hulu_med_7b"}
        for service in hulu_services:
            hulu = document["services"][service]
            self.assertRegex(hulu["image"], r"^sha256:[0-9a-f]{64}$")
            self.assertIn("--trust-remote-code", hulu["command"])
            self.assertIn("--enforce-eager", hulu["command"])
            self.assertNotIn("--speculative-config", hulu["command"])
            kwargs = hulu["command"][
                hulu["command"].index("--default-chat-template-kwargs") + 1
            ]
            self.assertEqual(json.loads(kwargs), {"image_token": "<image>"})
        for settings in self.profile.data["models"]:
            if settings["service"] not in hulu_services:
                self.assertNotIn(
                    "--trust-remote-code",
                    document["services"][settings["service"]]["command"],
                )
                if "chatTemplateKwargs" not in settings:
                    self.assertNotIn(
                        "--default-chat-template-kwargs",
                        document["services"][settings["service"]]["command"],
                    )
        data = copy.deepcopy(self.profile.data)
        next(
            model for model in data["models"] if model["service"] == "vllm_hulu_med_32b"
        )["isRemoteCodeTrusted"] = False
        self.assertNotIn(
            "--trust-remote-code",
            compose_document(HostProfile(data, self.profile.server_config))["services"][
                "vllm_hulu_med_32b"
            ]["command"],
        )

    def test_invalid_ngram_configuration_is_rejected(self) -> None:
        valid = {
            "method": "ngram",
            "numSpeculativeTokens": 8,
            "promptLookupMin": 2,
            "promptLookupMax": 5,
        }
        invalid = [
            None,
            [],
            {},
            dict(valid, method="eagle"),
            dict(valid, numSpeculativeTokens=True),
            dict(valid, numSpeculativeTokens=0),
            dict(valid, promptLookupMin=0),
            dict(valid, promptLookupMax="5"),
            dict(valid, promptLookupMax=1),
            dict(valid, unknown=1),
        ]
        for config in invalid:
            with self.subTest(config=config):
                data = copy.deepcopy(self.profile.data)
                data["models"][0]["speculativeConfig"] = config
                with self.assertRaises(ValueError):
                    HostProfile(data, self.profile.server_config)

    def test_inference_image_uses_socket_peer(self) -> None:
        dockerfile = DIRECTORY.parents[1] / "backend/inference/Dockerfile"
        command = next(
            line.removeprefix("CMD ")
            for line in dockerfile.read_text().splitlines()
            if line.startswith("CMD ")
        )
        arguments = json.loads(command)
        self.assertIn("--no-proxy-headers", arguments)
        self.assertNotIn("--proxy-headers", arguments)
        self.assertNotIn("--forwarded-allow-ips", arguments)

    @unittest.skipUnless(shutil.which("docker"), "Docker Compose CLI is not installed")
    def test_source_compose_defaults_to_loopback_and_keeps_engines_private(
        self,
    ) -> None:
        root = Path(self.temporary.name)
        (root / "secrets").mkdir()
        (root / "secrets/.env").write_text("")
        (root / "secrets/.env.development").write_text("")
        environment = root / ".env"
        environment.write_text(
            'MAIN_TAILSCALE_IPS=["100.64.0.11"]\nSERVED_MODEL_ID=example/model\nHF_TOKEN=fixture\n'
        )
        for role in ("main", "inference"):
            manifest = DIRECTORY.parents[1] / "backend" / role / "docker-compose.yml"
            result = subprocess.run(
                [
                    "docker",
                    "compose",
                    "--env-file",
                    str(environment),
                    "--project-directory",
                    str(root),
                    "-f",
                    str(manifest),
                    "config",
                    "--format",
                    "json",
                ],
                capture_output=True,
                text=True,
                check=True,
                env={
                    key: value
                    for key, value in os.environ.items()
                    if key
                    not in {
                        "BACKEND_BIND",
                        "INFERENCE_BACKEND_BIND",
                        "ENV_FILE",
                        "MAIN_TAILSCALE_IPS",
                    }
                },
            )
            services = json.loads(result.stdout)["services"]
            self.assertEqual(
                services["backend_" + role]["ports"][0]["host_ip"], "127.0.0.1"
            )
            if role == "inference":
                self.assertFalse(services["vllm"].get("ports"))
                self.assertEqual(
                    json.loads(
                        services["backend_inference"]["environment"][
                            "MAIN_TAILSCALE_IPS"
                        ]
                    ),
                    ["100.64.0.11"],
                )

    @unittest.skipUnless(shutil.which("docker"), "Docker Compose CLI is not installed")
    def test_docker_compose_accepts_generated_arm64_and_amd64_stacks(self) -> None:
        for name in ["dgx-spark", "medgemma-4b-amd64"]:
            output = Path(self.temporary.name) / name
            with patch.object(
                sys,
                "argv",
                [
                    "render",
                    "--profile",
                    str(DIRECTORY / f"profiles/{name}.json"),
                    "--output",
                    str(output),
                ],
            ):
                render.main()
            (output / "secrets").mkdir()
            (output / "secrets/.env").write_text("HF_TOKEN=fixture\n")
            (output / "secrets/firebase_credentials.json").write_text("{}")
            (output / ".env").write_text(
                "INFERENCE_BACKEND_IMAGE=sha256:"
                + "a" * 64
                + "\nINFERENCE_BACKEND_BIND=100.64.0.10\n"
                + 'MAIN_TAILSCALE_IPS=["100.64.0.11"]\n'
            )
            result = subprocess.run(
                [
                    "docker",
                    "compose",
                    "--env-file",
                    str(output / ".env"),
                    "-f",
                    str(output / "docker-compose.yml"),
                    "config",
                    "--format",
                    "json",
                ],
                capture_output=True,
                text=True,
                check=True,
            )
            resolved = json.loads(result.stdout)
            profile = HostProfile.load(output / "profile.json")
            backend = resolved["services"]["backend_inference"]
            self.assertEqual(
                json.loads(backend["environment"]["VLLM_ENDPOINTS"]), profile.endpoints
            )
            self.assertEqual(backend["ports"][0]["host_ip"], "100.64.0.10")
            self.assertEqual(
                json.loads(backend["environment"]["MAIN_TAILSCALE_IPS"]),
                ["100.64.0.11"],
            )
            for service in profile.models.values():
                self.assertFalse(resolved["services"][service].get("ports"))

    def test_generation_is_portable_and_preserves_operational_files(self) -> None:
        self.output.mkdir()
        (self.output / ".env").write_text("existing machine settings")
        (self.output / "secrets").mkdir()
        (self.output / "secrets/.env").write_text("fixture credentials")
        with patch.object(subprocess, "run") as run:
            self.render()
            run.assert_not_called()
        bundled = HostProfile.load(self.output / "profile.json")
        self.assertEqual(bundled.fingerprint, self.profile.fingerprint)
        self.assertEqual(
            json.loads((self.output / "docker-compose.yml").read_text()),
            compose_document(bundled),
        )
        self.assertEqual(
            (self.output / ".env").read_text(), "existing machine settings"
        )
        self.assertEqual(
            (self.output / "secrets/.env").read_text(), "fixture credentials"
        )
        self.assertEqual(self.render("--check"), 0)
        (self.output / "docker-compose.yml").write_text("{}")
        with self.assertRaisesRegex(ValueError, "differs"):
            self.render("--check")

    def test_output_symlink_cannot_overwrite_another_file(self) -> None:
        self.output.mkdir()
        victim = Path(self.temporary.name) / "existing"
        victim.write_text("preserve")
        (self.output / "docker-compose.yml").symlink_to(victim)
        with self.assertRaisesRegex(ValueError, "symbolic"):
            self.render()
        self.assertEqual(victim.read_text(), "preserve")

    def start(
        self, *, is_restart: bool = False, failed_engine: str | None = None
    ) -> list[list[str]]:
        self.render()
        calls = []
        resolved = {
            "name": self.profile.data["projectName"],
            "services": {
                "backend_inference": {
                    "image": "sha256:" + "a" * 64,
                    "ports": [{"host_ip": "100.64.0.10"}],
                }
            },
        }

        def execute(
            command: list[str], **kwargs: object
        ) -> subprocess.CompletedProcess:
            calls.append(command)
            if "config" in command:
                return subprocess.CompletedProcess(command, 0, json.dumps(resolved))
            if command[:2] == ["tailscale", "ip"]:
                return subprocess.CompletedProcess(command, 0, "100.64.0.10\n")
            if failed_engine and command[-1] == failed_engine:
                raise subprocess.CalledProcessError(1, command)
            return subprocess.CompletedProcess(command, 0, "")

        with (
            patch.object(start, "__file__", str(self.output / "start.py")),
            patch.object(
                sys, "argv", ["start", *(["--restart"] if is_restart else [])]
            ),
            patch.object(start.platform, "machine", return_value="aarch64"),
            patch.object(start.os, "geteuid", return_value=0),
            patch.object(start.subprocess, "run", side_effect=execute),
        ):
            if failed_engine:
                with self.assertRaises(subprocess.CalledProcessError):
                    start.main()
            else:
                self.assertEqual(start.main(), 0)
        return calls

    def test_startup_waits_for_each_engine_before_api(self) -> None:
        calls = self.start(is_restart=True)
        starts = [call for call in calls if "up" in call]
        self.assertEqual(
            [call[-1] for call in starts],
            [*self.profile.models.values(), "backend_inference"],
        )
        self.assertTrue(all("--wait" in call for call in starts[:-1]))
        for call in starts[:-1]:
            position = calls.index(call)
            self.assertEqual(
                calls[position - 2 : position],
                [["sync"], ["sysctl", "-w", "vm.drop_caches=3"]],
            )
        stop = next(call for call in calls if "stop" in call)
        self.assertEqual(
            stop[-(len(self.profile.models) + 1) :],
            ["backend_inference", *reversed(list(self.profile.models.values()))],
        )

    def test_failed_engine_stops_sequence_before_next_engine_and_api(self) -> None:
        calls = self.start(failed_engine="vllm_medgemma_2_e4b")
        services = list(self.profile.models.values())
        self.assertEqual(
            [call[-1] for call in calls if "up" in call],
            services[: services.index("vllm_medgemma_2_e4b") + 1],
        )

    def test_startup_guards_fail_before_any_container_mutation(self) -> None:
        self.render()
        for condition in [
            "architecture",
            "binding",
            "image",
            "project",
            "retired",
            "privileges",
        ]:
            with self.subTest(condition=condition):
                document = {
                    "name": "another-project"
                    if condition == "project"
                    else self.profile.data["projectName"],
                    "services": {
                        "backend_inference": {
                            "image": "image:latest"
                            if condition == "image"
                            else "sha256:" + "a" * 64,
                            "ports": [
                                {
                                    "host_ip": "0.0.0.0"
                                    if condition == "binding"
                                    else "100.64.0.10"
                                }
                            ],
                        }
                    },
                }
                calls = []

                def run(
                    command: list[str], **kwargs: object
                ) -> subprocess.CompletedProcess:
                    calls.append(command)
                    value = "retired_engine\n" if condition == "retired" else ""
                    if "config" in command:
                        value = json.dumps(document)
                    elif command[0] == "tailscale":
                        value = "100.64.0.10\n"
                    return subprocess.CompletedProcess(command, 0, value)

                with (
                    patch.object(start, "__file__", str(self.output / "start.py")),
                    patch.object(
                        start.os,
                        "geteuid",
                        return_value=1000 if condition == "privileges" else 0,
                    ),
                    patch.object(sys, "argv", ["start", "--restart"]),
                    patch.object(
                        start.platform,
                        "machine",
                        return_value="x86_64"
                        if condition == "architecture"
                        else "aarch64",
                    ),
                    patch.object(start.subprocess, "run", side_effect=run),
                    self.assertRaises(ValueError),
                ):
                    start.main()
                self.assertFalse(any("up" in call or "stop" in call for call in calls))


if __name__ == "__main__":
    unittest.main()
