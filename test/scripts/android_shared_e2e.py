"""Run the registered common Maestro flows on an isolated Android client and backend."""

from __future__ import annotations

from contextlib import ExitStack

from contextlib import nullcontext
from datetime import datetime, timezone
import fcntl
import hashlib
import json
import os
from pathlib import Path
import subprocess

from android_capture import save
from android_catalog import ANDROID, ROOT, TEST, inventory as android_inventory
from android_e2e import PACKAGE, run_maestro, run_suite
from android_delivery_evidence import clipboard, receiver, check_saved as verify_mail
from android_local_evidence import snapshot as local_snapshot
from local_evidence import verify_local
from android_storage_faults import FAULTS, conduct as storage_fault_case
from android_history_e2e import conduct as history_pagination
from artifacts import dimensions, junit_passed, sha, suite_hash
from catalog import inventory as ios_inventory
from backend_evidence import verify_requests
from worker_evidence import arm_worker, verify_worker


def common_cases():
    cases = json.loads((ROOT / "test/functional.json").read_text())
    by_id = {case["id"]: case for case in cases["cases"]}
    ids = json.loads((TEST / "shared-functional.json").read_text())
    if not ids or len(ids) != len(set(ids)):
        raise ValueError("Invalid common case registration")
    unsupported = {
        "provider",
        "providerAction",
    }
    found = set()
    result = []
    for name in ids:
        case = by_id[name]
        if name in FAULTS:
            case = {
                **case,
                "androidStorageFaults": [
                    {"mode": mode, "action": action, "step": step}
                    for mode, action, step in FAULTS[name]
                ],
            }
        if name == "e2e-legalupdate-accept-retry":
            case = {
                **case,
                "androidConsentDate": json.loads(
                    (ROOT / "test/fixtures/development/ru.json").read_text()
                )["application"]["legal"]["legalDate"],
                "localAssertions": {
                    "preserved": ["reports", "templates", "draft", "settings"]
                },
            }
        if name == "e2e-photoview-report-remarks":
            case = {
                **case,
                "backendAssertions": {
                    "photoCount": 1,
                    "isPhotoRemarks": True,
                    "examinationData": {
                        "patientName": "Photo regression",
                        "ultrasoundExaminationTypeId": "thyroidGland",
                    },
                    "reportSections": {"photoRemarks": True},
                },
            }
        if set(case.get("dependsOn", [])) - found or unsupported & case.keys():
            raise ValueError(f"Missing prerequisites or platform evidence for {name}")
        local = case.get("localAssertions", {})
        if set(local) - {
            "preserved",
            "minimumBefore",
            "countDelta",
            "cleared",
            "preferencesCleared",
            "settingsAIValues",
            "draftPhotoAspects",
        }:
            raise ValueError(f"Missing Android local evidence handling for {name}")
        if set(case.get("backendAssertions", {})) - {
            "absent",
            "emailAbsent",
            "attemptStatuses",
            "worker",
            "partialAttempt",
            "examinationData",
            "settingsAI",
            "templateId",
            "photoCount",
            "isRecommendationsIncluded",
            "isPhotoRemarks",
            "isDescriptionRemarks",
            "reportSections",
        }:
            raise ValueError(f"Missing backend evidence handling for {name}")
        if any(
            item["kind"] not in {"support", "refund", "report"}
            for item in case.get("externalActions", [])
        ):
            raise ValueError(f"Unsupported Android external application for {name}")
        found.add(name)
        result.append(case)
    return result


def source_hash():
    data = {
        "android": android_inventory(),
        "common": suite_hash(),
        "backendAndIos": ios_inventory()["files"],
    }
    return hashlib.sha256(json.dumps(data, sort_keys=True).encode()).hexdigest()


def image_files(folder, steps, output):
    images = {}
    for image in folder.glob("**/takeScreenshot/*.png"):
        if image.stem in images or dimensions(image) != (1080, 2400):
            raise ValueError("Unexpected Pixel 7 capture")
        images[image.stem] = {
            "image": str(image.relative_to(output)),
            "sha256": sha(image),
        }
    if set(images) != set(steps):
        raise ValueError("Missing or extra functional capture")
    return images


def phase_files(folder, name, run):
    junit = folder / "junit.xml"
    (ledger,) = folder.rglob("commands.json")
    if not junit_passed(junit, name):
        raise ValueError(f"Missing passing JUnit for {name}")
    return {
        "id": name,
        "junit": str(junit.relative_to(run)),
        "junitSha256": sha(junit),
        "commands": str(ledger.relative_to(run)),
        "commandsSha256": sha(ledger),
    }


def execute(cases, output):
    bootstrap = json.loads((TEST / "catalog.json").read_text())["maestro"][0]
    config = json.loads((ROOT / "test/secrets/config.local.json").read_text())
    before = source_hash()
    catalog = {"common": cases, "bootstrap": bootstrap, "sourceBefore": before}
    save(output / "catalog.json", catalog)
    results = []
    report = {
        "scope": "android-e2e",
        "runId": output.name,
        "status": "failed",
        "cleanupStatus": "unverified",
        "environment": {
            "deviceProfile": "pixel_7",
            "isIsolated": True,
            "applicationId": PACKAGE,
            "systemImage": "system-images;android-36;google_apis_playstore;arm64-v8a",
        },
        "figmaFileKey": config["figmaFileKey"],
        "sourceBefore": before,
        "sourceAfter": None,
        "catalogSha256": sha(output / "catalog.json"),
        "expectedCases": [bootstrap["id"], *[c["id"] for c in cases]],
        "results": results,
    }

    def capture_cases(dest, serial, command, sql, events, project):
        folder = dest / bootstrap["id"]
        phase = phase_files(folder / bootstrap["id"], bootstrap["id"], dest)
        results.append(
            {
                "id": bootstrap["id"],
                "status": "passed",
                "phases": [phase],
                "images": image_files(folder, bootstrap["screenshots"], dest),
            }
        )
        passed = {bootstrap["id"]}
        for case in cases:
            name = case["id"]
            missing = [item for item in case.get("dependsOn", []) if item not in passed]
            if missing:
                results.append(
                    {"id": name, "status": "blocked", "prerequisites": missing}
                )
                save(dest / "report.json", report)
                continue
            print(name, flush=True)
            profile = case.get("subscriptionProfile", "pro")
            fixture = ROOT / "test/fixtures/subscriptions" / (profile + ".sql")
            command(sql, data=fixture.read_bytes())
            counts = sql + [
                "-c",
                "SELECT (SELECT count(*) FROM billing_payments),(SELECT count(*) FROM report_generations)",
            ]
            control = case.get("backendAssertions", {}).get("worker")
            worker_dir = events / "worker"
            armed = None
            case_files = ExitStack()
            try:
                if case.get("delivery") or case.get("reportAssertions"):
                    sdk = Path(os.environ.get("ANDROID_HOME", Path.home() / "Library/Android/sdk"))
                    settings = [str(sdk / "platform-tools/adb"), "-s", serial, "shell", "settings"]
                    key = "accessibility_interactive_ui_timeout_ms"
                    prior = subprocess.check_output(
                        settings + ["get", "secure", key], text=True, timeout=10
                    ).strip()
                    restore = ["delete", "secure", key] if prior == "null" else ["put", "secure", key, prior]
                    case_files.callback(command, settings + restore)
                    command(settings + ["put", "secure", key, "6000"])
                if case.get("androidConsentDate") or name == "e2e-permission-speech":
                    from android_history_e2e import preserved_clinical_store

                    sdk = Path(os.environ.get("ANDROID_HOME", Path.home() / "Library/Android/sdk"))
                    shell = [str(sdk / "platform-tools/adb"), "-s", serial, "shell"]
                    case_files.enter_context(preserved_clinical_store(shell, command))
                gallery = None
                if name == "e2e-photolibrarypicker-selection-limit":
                    from android_gallery_evidence import seed_gallery

                    gallery = seed_gallery(serial, command)
                if control:
                    armed = arm_worker(worker_dir, control)
                baseline = set(events.glob("*.json"))
                start = subprocess.check_output(counts, text=True, timeout=20).strip()
                versions = case.get("reportAssertions")
                if versions:
                    from android_delivery_evidence import check_versions

                    version_dir = dest / name / "versions"
                    version_dir.mkdir(parents=True)
                    versions_before = clipboard(
                        serial, version_dir, "before", command, include_report=True
                    )
                mail = case.get("delivery")
                if mail:
                    mail_dir = dest / name / "delivery"
                    mail_dir.mkdir(parents=True)
                    previous_mail = receiver(project, "status")
                    before_clipboard = clipboard(serial, mail_dir, "before", command)
                    if mail["failNext"]:
                        receiver(project, "fail-next")
                local = case.get("localAssertions")
                if local:
                    snapshot_dir = dest / name / "local"
                    snapshot_dir.mkdir(parents=True)
                    local_before, source_before = local_snapshot(
                        serial,
                        snapshot_dir,
                        "before",
                        command,
                        legal_date=case.get("androidConsentDate"),
                    )
                if name in FAULTS:
                    result = storage_fault_case(
                        ROOT / "test",
                        case,
                        dest,
                        serial,
                        command,
                        local_before if local else None,
                    )
                elif name == "e2e-history-pagination":
                    result = history_pagination(
                        ROOT / "test", case, dest, serial, command
                    )
                else:
                    folder = dest / name
                    folder.mkdir(exist_ok=bool(local or mail or versions))
                    external = case.get("externalActions", [])
                    if external:
                        from android_external_evidence import (
                            armed_mail,
                            checked,
                            delivered,
                        )

                        action_dir = folder / "external"
                        action_dir.mkdir()
                        receiver_context = armed_mail(serial, action_dir, command)
                    else:
                        receiver_context = nullcontext()
                    with receiver_context as observed_action:
                        variables = {"APP_ID": PACKAGE}
                        if observed_action is not None:
                            variables["APP_VERSION"] = observed_action["version"]
                        if (
                            run_maestro(
                                ROOT / "test" / case["flow"],
                                folder,
                                serial,
                                variables,
                                command,
                            )
                            != name
                        ):
                            raise ValueError(
                                "Maestro case ID differs from the common catalog"
                            )
                    result = {
                        "id": name,
                        "status": "passed",
                        "sharedFlow": case["flow"],
                        "phases": [phase_files(folder / name, name, dest)],
                        "images": image_files(folder, case["screenshots"], dest),
                    }
                if case.get("externalActions"):
                    observed_action["delivered"] = delivered(project, external)
                    source = action_dir / "actions.json"
                    save(source, observed_action)
                    result["externalEvidence"] = {
                        "path": str(source.relative_to(dest)),
                        "sha256": sha(source),
                        "verified": checked(observed_action, external),
                    }
                if versions:
                    observations = {
                        "before": versions_before,
                        "after": clipboard(
                            serial, version_dir, "after", command, include_report=True
                        ),
                    }
                    source = version_dir / "versions.json"
                    save(source, observations)
                    result["reportEvidence"] = {
                        "path": str(source.relative_to(dest)),
                        "sha256": sha(source),
                        "verified": check_versions(version_dir, versions),
                    }
                if gallery:
                    source = dest / name / "gallery-inputs.json"
                    save(source, gallery)
                    result["gallery"] = {
                        "path": str(source.relative_to(dest)),
                        "sha256": sha(source),
                    }
                if mail:
                    observed = {
                        "smtpBefore": previous_mail,
                        "smtpAfter": receiver(project, "status"),
                        "clipboard": {
                            "before": before_clipboard,
                            "after": clipboard(serial, mail_dir, "after", command),
                        },
                    }
                    source = mail_dir / "smtp.json"
                    save(source, observed)
                    result["deliveryEvidence"] = {
                        "path": str(source.relative_to(dest)),
                        "sha256": sha(source),
                        "verified": verify_mail(mail_dir, mail),
                    }
                if local:
                    local_after, source_after = local_snapshot(
                        serial,
                        snapshot_dir,
                        "after",
                        command,
                        legal_date=case.get("androidConsentDate"),
                    )
                    value = verify_local(local_before, local_after, local)
                    value["instrumentation"] = {
                        "before": source_before,
                        "after": source_after,
                    }
                    evidence = snapshot_dir / "local-evidence.json"
                    save(evidence, value)
                    result["localEvidence"] = {
                        "path": str(evidence.relative_to(dest)),
                        "sha256": sha(evidence),
                    }
                end = subprocess.check_output(counts, text=True, timeout=20).strip()
                backend = {
                    "profile": profile,
                    "fixtureSha256": sha(fixture),
                    "countsBefore": start,
                    "countsAfter": end,
                }
                delta = 0
                if expected := case.get("backendAssertions"):
                    observed = [
                        json.loads(path.read_text())
                        for path in sorted(set(events.glob("*.json")) - baseline)
                    ]
                    evidence = verify_requests(observed, expected, project)
                    if control:
                        evidence["worker"] = verify_worker(
                            worker_dir, armed, control, evidence["generationId"]
                        )
                        source = worker_dir / (
                            "worker-applied-" + evidence["generationId"] + ".json"
                        )
                        receipt = dest / name / source.name
                        receipt.write_bytes(source.read_bytes())
                        backend["workerReceipt"] = str(receipt.relative_to(dest))
                    proof = dest / name / "backend-evidence.json"
                    save(proof, evidence)
                    backend.update(
                        evidencePath=str(proof.relative_to(dest)),
                        evidenceSha256=sha(proof),
                    )
                    delta = evidence["generationRequests"]
                payments, jobs = map(int, start.split("|"))
                if end != f"{payments}|{jobs + delta}":
                    raise ValueError(
                        "The payment or job count differs from the common scenario"
                    )
                result["backend"] = backend
                results.append(result)
                passed.add(name)
            except (
                RuntimeError,
                ValueError,
                OSError,
                subprocess.SubprocessError,
            ) as error:
                results.append({"id": name, "status": "failed", "error": str(error)})
            finally:
                case_files.close()
                if name == "e2e-webdocument-network-failure":
                    sdk = Path(
                        os.environ.get(
                            "ANDROID_HOME", Path.home() / "Library/Android/sdk"
                        )
                    )
                    command(
                        [
                            str(sdk / "platform-tools/adb"),
                            "-s",
                            serial,
                            "shell",
                            "cmd",
                            "connectivity",
                            "airplane-mode",
                            "disable",
                        ],
                        log=dest / name / "restore-network.log",
                    )
                if armed is not None:
                    pending = worker_dir / "worker-control.json"
                    try:
                        outstanding = json.loads(pending.read_text())
                    except FileNotFoundError:
                        outstanding = None
                    if outstanding == control:
                        pending.unlink(missing_ok=True)
            save(dest / "report.json", report)

    boot_results = []
    try:
        run_suite(output, boot_results, [bootstrap], after_bootstrap=capture_cases)
        report["cleanupStatus"] = "passed"
        report["sourceAfter"] = source_hash()
        if (
            report["sourceAfter"] != before
            or not boot_results
            or boot_results[0]["status"] != "passed"
            or [r["id"] for r in results] != report["expectedCases"]
            or any(r["status"] != "passed" for r in results)
        ):
            raise ValueError(
                "The complete common Android suite did not pass on unchanged sources"
            )
        report["status"] = "passed"
    finally:
        save(output / "report.json", report)


def main():
    os.environ.setdefault("MAESTRO_CLI_NO_ANALYTICS", "1")
    cases = common_cases()
    output = (
        ROOT
        / "build/android/shared-e2e"
        / datetime.now(timezone.utc).strftime("%Y%m%dT%H%M%S%fZ")
    )
    output.mkdir(parents=True)
    print(output, flush=True)
    lock = ROOT / "test/cache/android-e2e.lock"
    lock.parent.mkdir(exist_ok=True)
    with lock.open("a") as handle:
        fcntl.flock(handle, fcntl.LOCK_EX | fcntl.LOCK_NB)
        subprocess.run(
            [
                str(ANDROID / "gradlew"),
                "-p",
                str(ANDROID),
                ":DoglyadAI:assembleLocalDebugAndroidTest",
                "--max-workers=2",
            ],
            check=True,
            timeout=600,
        )
        execute(cases, output)


if __name__ == "__main__":
    main()
