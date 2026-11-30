"""Validate a complete local-backend Android run against the common iOS case inventory."""

from __future__ import annotations

import json
import re
from pathlib import Path

from android_local_evidence import TEST_CLASS, validate_snapshot, validate_native_digest
from local_evidence import verify_local
from artifacts import dimensions, junit_passed, screenshot_module, sha
from preview_artifacts import local_file


def verified_file(run, record, key, digest):
    path = local_file(run, record[key])
    if sha(path) != record[digest]:
        raise ValueError(f"Changed {key} artifact")
    return path


def verified_steps(run, result):
    observed = {}
    for phase in result["phases"]:
        junit = verified_file(run, phase, "junit", "junitSha256")
        ledger = verified_file(run, phase, "commands", "commandsSha256")
        if not junit_passed(junit, phase["id"]) or not ledger.is_relative_to(
            junit.parent
        ):
            raise ValueError("Missing the original passing Maestro phase")
        if "flow" in phase:
            verified_file(run, phase, "flow", "flowSha256")
        commands = json.loads(ledger.read_text())
        if not commands:
            raise ValueError("Empty Maestro ledger")
        for item in commands:
            meta = item["metadata"]
            if meta["status"] in {"FAILED", "CANCELLED"}:
                raise ValueError("The common flow contains a failed command")
            shot = item["command"].get("takeScreenshotCommand")
            if shot is None:
                continue
            state = shot["path"]
            attachments = [
                a for a in meta.get("artifacts", []) if a["type"] == "TAKE_SCREENSHOT"
            ]
            if (
                meta["status"] != "COMPLETED"
                or state in observed
                or len(attachments) != 1
            ):
                raise ValueError("Unverified or duplicate Maestro screenshot")
            image = verified_file(run, result["images"][state], "image", "sha256")
            if (
                ledger.parent / attachments[0]["path"]
            ).resolve() != image or dimensions(image) != (1080, 2400):
                raise ValueError(
                    "The screenshot differs from the original Pixel 7 command artifact"
                )
            observed[state] = result["images"][state]
    if set(observed) != set(result["images"]):
        raise ValueError(
            "The report contains a screenshot without a completed Maestro command"
        )
    return observed


def append_images(images, seen, name, entry, shots):
    for step, png in shots.items():
        if step in seen:
            raise ValueError("Ambiguous functional checkpoint")
        seen.add(step)
        module = screenshot_module(entry, step)
        images.append(
            {
                "id": name + "--" + step,
                "platform": "android",
                "locale": "ru",
                "kind": "functional",
                "module": module,
                "state": step,
                "screen": module,
                "width": 1080,
                "height": 2400,
                "path": png["image"],
                "sha256": png["sha256"],
                "iosAnchor": {
                    "kind": "functional",
                    "caseId": name,
                    "module": module,
                    "state": step,
                },
            }
        )


def shared_publication(run: Path) -> dict:
    run = run.resolve()
    report = json.loads(local_file(run, "report.json").read_text())
    catalog_path = local_file(run, "catalog.json")
    catalog = json.loads(catalog_path.read_text())
    env = report.get("environment", {})
    if (
        report.get("scope") != "android-e2e"
        or report.get("status") != "passed"
        or report.get("runId") != run.name
        or report.get("cleanupStatus") != "passed"
        or not env.get("isIsolated")
        or env.get("deviceProfile") != "pixel_7"
        or env.get("applicationId") != "com.medical.doglyad.ai.local"
        or not report.get("figmaFileKey")
        or sha(catalog_path) != report.get("catalogSha256")
        or not re.fullmatch("[0-9a-f]{64}", report["sourceBefore"])
        or not report["sourceBefore"]
        == catalog["sourceBefore"]
        == report["sourceAfter"]
    ):
        raise ValueError(
            "A complete isolated common Android run on unchanged sources is required"
        )
    bootstrap = catalog["bootstrap"]
    entries = [bootstrap, *catalog["common"]]
    expected = [case["id"] for case in entries]
    if (
        not catalog["common"]
        or len(expected) != len(set(expected))
        or expected != report.get("expectedCases")
        or expected != [r["id"] for r in report["results"]]
        or any(r["status"] != "passed" for r in report["results"])
    ):
        raise ValueError("Every registered common case and the bootstrap must pass")
    images = []
    seen = set()
    for i, (entry, result) in enumerate(zip(entries, report["results"], strict=True)):
        name = entry["id"]
        shots = verified_steps(run, result)
        if list(shots) != entry["screenshots"]:
            raise ValueError("The capture order differs from the registered flow")
        if i == 0:
            if name != "android-bootstrap":
                raise ValueError("Missing Android bootstrap")
            if "iosCaseId" in entry:
                original = json.loads(
                    (
                        Path(__file__).resolve().parents[1] / "functional.json"
                    ).read_text()
                )["bootstrap"]
                if (
                    entry["iosCaseId"] != original["id"]
                    or [step for step in original["screenshots"] if step in shots]
                    != list(shots)
                    or [phase["id"] for phase in result["phases"]] != [name]
                ):
                    raise ValueError(
                        "The Android bootstrap differs from the original iOS checkpoints"
                    )
                append_images(images, seen, original["id"], original, shots)
            continue
        if name == "e2e-photolibrarypicker-selection-limit":
            from android_gallery_evidence import validate_gallery

            validate_gallery(
                json.loads(
                    verified_file(run, result["gallery"], "path", "sha256").read_text()
                )
            )
        if actions := entry.get("externalActions"):
            from android_external_evidence import checked

            item = result["externalEvidence"]
            observed = json.loads(
                verified_file(run, item, "path", "sha256").read_text()
            )
            if checked(observed, actions) != item.get("verified"):
                raise ValueError("The external Android cancellation evidence changed")
        if expected_report := entry.get("reportAssertions"):
            from android_delivery_evidence import check_versions

            item = result["reportEvidence"]
            source = verified_file(run, item, "path", "sha256")
            if source.name != "versions.json" or item["verified"] != check_versions(
                source.parent, expected_report
            ):
                raise ValueError("The copied data or saved report versions changed")
        if expected_delivery := entry.get("delivery"):
            from android_delivery_evidence import check_saved as verify_mail

            item = result["deliveryEvidence"]
            source = verified_file(run, item, "path", "sha256")
            if source.name != "smtp.json" or item.get("verified") != verify_mail(
                source.parent, expected_delivery
            ):
                raise ValueError("Invalid Android clipboard or SMTP delivery evidence")
        backend = result["backend"]
        if (
            result.get("sharedFlow") != entry["flow"]
            or backend["profile"] != entry.get("subscriptionProfile", "pro")
            or not re.fullmatch("[0-9a-f]{64}", backend["fixtureSha256"])
            or not re.fullmatch(r"[0-9]+\|[0-9]+", backend["countsBefore"])
        ):
            raise ValueError(
                "The read-only case changed server records or used a different profile"
            )
        delta = 0
        if expected_backend := entry.get("backendAssertions"):
            recorded = json.loads(
                verified_file(
                    run, backend, "evidencePath", "evidenceSha256"
                ).read_text()
            )
            statuses = expected_backend.get("attemptStatuses")
            delta = (
                len(statuses)
                if statuses
                else (0 if expected_backend.get("absent") else 1)
            )
            if (
                recorded.get("status") != "passed"
                or recorded.get("expected") != expected_backend
                or recorded.get("generationRequests") != delta
            ):
                raise ValueError("Missing evidence for the expected protected requests")
            attempts = (
                recorded.get("attempts", [])
                if statuses
                else ([recorded] if delta else [])
            )
            if statuses and [item.get("jobStatus") for item in attempts] != statuses:
                raise ValueError(
                    "The observed terminal states differ from the retry scenario"
                )
            for attempt in attempts:
                if (
                    not attempt.get("requestId")
                    or not attempt.get("generationId")
                    or not attempt.get("modelId")
                    or not re.fullmatch(
                        "[0-9a-f]{64}", attempt.get("requestSha256", "")
                    )
                ):
                    raise ValueError(
                        "Missing a protected request or matching generation job"
                    )
            for field in ("generationId", "requestId"):
                if len({item[field].casefold() for item in attempts}) != delta:
                    raise ValueError("Generation attempts are not independent")
            if control := expected_backend.get("worker"):
                receipt = local_file(run, backend["workerReceipt"])
                identity = attempts[0]["generationId"]
                worker = recorded["worker"]
                if (
                    receipt.name != f"worker-applied-{identity}.json"
                    or sha(receipt) != worker["sha256"]
                    or json.loads(receipt.read_text()) != control
                    or worker["control"] != control
                    or worker["generationId"] != identity
                    or recorded["generationId"] != identity
                ):
                    raise ValueError(
                        "The fault did not affect the expected generation job"
                    )
        payments, jobs = map(int, backend["countsBefore"].split("|"))
        if backend["countsAfter"] != f"{payments}|{jobs + delta}":
            raise ValueError("Unexpected payment or generation count")
        if local := entry.get("localAssertions"):
            expected_record = result["localEvidence"]
            source = verified_file(run, expected_record, "path", "sha256")
            evidence = json.loads(source.read_text())
            before, after = evidence["before"], evidence["after"]
            validate_snapshot(before)
            validate_snapshot(after)
            repeated = verify_local(before, after, local)
            if any(evidence.get(key) != value for key, value in repeated.items()):
                raise ValueError("Invalid local persistence evidence")
            runs = evidence["instrumentation"]
            for phase in ("before", "after"):
                record = runs[phase]
                log = local_file(
                    run, str((source.parent / record["log"]).relative_to(run))
                )
                original = local_file(
                    run, str((source.parent / record["snapshot"]).relative_to(run))
                )
                if (
                    log.name != f"local-{phase}.log"
                    or original.name != f"local-{phase}.json"
                    or original.parent != source.parent
                    or log.parent != source.parent
                ):
                    raise ValueError("Unexpected local snapshot source")
                if (
                    sha(original) != record["snapshotSha256"]
                    or json.loads(original.read_text()) != evidence[phase]
                ):
                    raise ValueError(
                        "Local evidence does not match the recorded native snapshot"
                    )
                validate_native_digest(log, record["snapshotSha256"])
                if legal_date := entry.get("androidConsentDate"):
                    from android_local_evidence import validate_consent

                    validate_consent(log, phase, legal_date)
                if (
                    record["class"] != TEST_CLASS
                    or sha(log) != record["logSha256"]
                    or "OK (1 test)" not in log.read_text()
                    or not re.fullmatch("[0-9a-f]{64}", record["testApkSha256"])
                ):
                    raise ValueError("Missing Android local snapshot instrumentation")
            if runs["before"]["testApkSha256"] != runs["after"]["testApkSha256"]:
                raise ValueError(
                    "Different instrumentation packages produced a local snapshot pair"
                )
        phases = [p["id"] for p in result["phases"]]
        if name == "e2e-history-pagination":
            pid = result["coldStart"]
            seed = verified_file(run, result["seed"], "log", "sha256")
            if (
                phases != [name + "-pages", name + "-cold"]
                or "OK (1 test)" not in seed.read_text()
                or result["seed"]["class"]
                != "com.medical.doglyad.ai.tests.HistoryStoreRegressionInstrumentedTest#aFreshStoreReadsAllSeededHistoryPages"
                or not re.fullmatch("[0-9a-f]{64}", result["seed"]["testApkSha256"])
                or pid.get("isStoppedBeforeRelaunch") is not True
                or pid["stoppedPid"] == pid["restartedPid"]
                or any(
                    not re.fullmatch("[1-9][0-9]*", p)
                    for p in [pid["stoppedPid"], pid["restartedPid"]]
                )
            ):
                raise ValueError("The pagination flow requires a verified new process")
        elif registered := entry.get("androidStorageFaults"):
            import yaml
            from android_storage_faults import (
                FAULTS,
                phase_plan,
                relocate,
                verify_fault,
            )

            source = result["originalFlow"]
            original = verified_file(run, source, "path", "sha256")
            header, actions = yaml.safe_load_all(original.read_text())
            if header["name"] != name or registered != [
                {"mode": m, "action": a, "step": s} for m, a, s in FAULTS[name]
            ]:
                raise ValueError("Wrong canonical Android storage actions")
            plan = phase_plan(name, actions)
            if len(plan) != len(phases):
                raise ValueError("Missing a registered Android storage phase")
            original_parent = Path(source["parent"])
            if (
                not original_parent.is_absolute()
                or not original_parent.as_posix().endswith(
                    "/" + str(Path(entry["flow"]).parent)
                )
            ):
                raise ValueError("Incorrect source path for Android storage phases")
            for number, ((mode, steps), phase) in enumerate(
                zip(plan, result["phases"], strict=True), 1
            ):
                normalized = yaml.safe_load_all(
                    verified_file(run, phase, "flow", "flowSha256").read_text()
                )
                actual_header, actual_actions = normalized
                label = f"{name}-{number}-{mode}"
                if (
                    phase["id"] != label
                    or actual_header != {**header, "name": label}
                    or actual_actions
                    != relocate(steps, original_parent, must_exist=False)
                ):
                    raise ValueError(
                        "Android storage actions differ from the registered clinical flow"
                    )
            fault_phases = [phase for phase in phases if not phase.endswith("-normal")]
            if [p["phase"] for p in result["storageFaults"]] != fault_phases or len(
                registered
            ) != len(fault_phases):
                raise ValueError("Missing the registered Android storage fault")
            for item, expected_fault in zip(
                result["storageFaults"], registered, strict=True
            ):
                mode = expected_fault["mode"]
                if (
                    not item["phase"].endswith("-" + mode)
                    or item["mode"] != mode
                    or expected_fault["step"] not in shots
                ):
                    raise ValueError("Wrong storage fault phase or missing checkpoint")
                verify_fault(
                    json.loads(verified_file(run, item, "path", "sha256").read_text()),
                    mode,
                )
        elif phases != [name]:
            raise ValueError("The original common Maestro flow must pass")
        append_images(images, seen, name, entry, shots)
    return {
        "scope": "android-e2e",
        "status": "passed",
        "runId": report["runId"],
        "figmaFileKey": report["figmaFileKey"],
        "environment": env,
        "suiteHash": report["catalogSha256"],
        "expectedCases": expected,
        "results": [{"id": name, "exitCode": 0} for name in expected],
        "expectedScreenshots": len(images),
        "images": images,
    }
