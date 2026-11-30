"""Serve one verified successful run to the local Figma development plugin."""

from __future__ import annotations

import argparse
from http.server import BaseHTTPRequestHandler, ThreadingHTTPServer
import json
import math
from pathlib import Path
import secrets
import threading
import time

from artifacts import publication
from configure_figma import bridge_key, configure
from preview_artifacts import preview_publication
from android_artifacts import android_preview_publication, android_publication
from android_shared_artifacts import shared_publication

LAYOUT_VERSION = "mobile-pairs-v16"


def valid_collection_bounds(body: dict) -> bool:
    bounds = body.get("collectionBounds")
    return (
        isinstance(bounds, dict)
        and all(type(bounds.get(key)) in {int, float} and math.isfinite(bounds[key])
                for key in ("x", "y", "width", "height"))
        and bounds["x"] == -60000
        and bounds["y"] == -120000
        and 0 < bounds["width"] <= 185000
        and 0 < bounds["height"] <= 245000
    )


def valid_android_pairs(body: dict, images: list[dict], scope: str = "android") -> bool:
    pairs = body.get("pairs")
    if (
        body.get("scope") != scope
        or body.get("screenShape") != "pixel7"
        or body.get("preservedIOS") is not True
        or body.get("placementMeasurement") != "figma-node-bounds"
        or not isinstance(pairs, list)
        or not all(isinstance(pair, dict) for pair in pairs)
        or [pair.get("imageId") for pair in pairs] != [image["id"] for image in images]
    ):
        return False
    anchors = {}
    ios_nodes = set()
    android_nodes = set()
    for pair, image in zip(pairs, images, strict=True):
        if (
            pair.get("gap") != 20
            or any(
                type(pair.get(key)) not in {int, float} or not math.isfinite(pair[key])
                for key in (
                    "iosBottom",
                    "previousBottom",
                    "androidTop",
                    "androidBottom",
                )
            )
            or any(
                not isinstance(pair.get(key), str) or not pair[key]
                for key in ("iosNodeId", "androidNodeId", "previousNodeId")
            )
            or abs(pair["androidTop"] - pair["iosBottom"] - 20) > 0.0005
            or pair["androidBottom"] <= pair["androidTop"]
            or pair["androidNodeId"] in android_nodes
        ):
            return False
        anchor = json.dumps(image["iosAnchor"], sort_keys=True)
        previous = anchors.get(anchor)
        variant = image.get("platformVariant")
        if previous is None:
            if variant is not None or pair["iosNodeId"] in ios_nodes:
                return False
            if pair.get("axis", "vertical") != "vertical":
                return False
            previous_id, previous_bottom = pair["iosNodeId"], pair["iosBottom"]
            variants = set()
        else:
            last, variants = previous
            if (
                scope != "android"
                or image["kind"] != "render"
                or not isinstance(variant, str)
                or not variant.strip()
                or variant in variants
                or pair["iosNodeId"] != last["iosNodeId"]
                or pair["iosBottom"] != last["iosBottom"]
            ):
                return False
            if (
                pair.get("axis") != "horizontal"
                or any(type(pair.get(key)) not in {int, float} or not math.isfinite(pair[key])
                       for key in ("androidLeft", "androidRight", "previousRight"))
                or type(last.get("androidRight")) not in {int, float}
                or abs(pair["previousRight"] - last["androidRight"]) > 0.0005
                or abs(pair["androidLeft"] - pair["previousRight"] - 20) > 0.0005
                or pair["androidRight"] <= pair["androidLeft"]
                or abs(pair["androidTop"] - last["androidTop"]) > 0.0005
            ):
                return False
            variants.add(variant)
            previous_id, previous_bottom = last["androidNodeId"], last["androidBottom"]
        if (
            pair["previousNodeId"] != previous_id
            or abs(pair["previousBottom"] - previous_bottom) > 0.0005
        ):
            return False
        anchors[anchor] = pair, variants
        ios_nodes.add(pair["iosNodeId"])
        android_nodes.add(pair["androidNodeId"])
    return not ios_nodes & android_nodes


def bind_ios_regression(value: dict, run: Path) -> dict:
    ios = publication(run)
    receipt = json.loads((run / "figma-receipt.json").read_text())
    if (
        receipt.get("runId") != ios["runId"]
        or receipt.get("fileKey") != ios["figmaFileKey"]
        or receipt.get("imageCount") != len(ios["images"])
        or not receipt.get("nodeId")
        or ios["figmaFileKey"] != value["figmaFileKey"]
    ):
        raise ValueError("The current iOS run requires its own verified Figma receipt")
    visible = {}
    for image in ios["images"]:
        if image["kind"] == "render":
            continue
        case_id, separator, state = image["id"].partition("--")
        key = (image["module"], state)
        if not separator or case_id != image["caseId"] or key in visible:
            raise ValueError("Ambiguous iOS functional checkpoint")
        visible[key] = case_id
    for image in value["images"]:
        anchor = image["iosAnchor"]
        if visible.get((anchor["module"], anchor["state"])) != anchor["caseId"]:
            raise ValueError("The iOS case, module or checkpoint differs from Android")
    return {**value, "iosRunId": ios["runId"], "iosCollectionId": receipt["nodeId"]}


def serve(
    run: Path,
    timeout: int = 900,
    *,
    previews: bool = False,
    android: bool = False,
    android_previews: bool = False,
    ios_supplement: bool = False,
    android_e2e: bool = False,
    ios_run: Path | None = None,
) -> bool:
    if sum((previews, android, android_previews, ios_supplement, android_e2e)) > 1:
        raise ValueError("Choose one publication scope")
    if android_e2e != (ios_run is not None):
        raise ValueError("An Android E2E transfer requires the matching full iOS run")
    manifest_path = configure()
    validate_run = (
        shared_publication
        if android_e2e
        else android_preview_publication
        if android_previews
        else android_publication
        if android
        else preview_publication
        if previews or ios_supplement
        else publication
    )

    def validate(path: Path) -> dict:
        value = validate_run(path)
        if ios_run is not None:
            return bind_ios_regression(value, ios_run)
        return {**value, "scope": "ios-supplement"} if ios_supplement else value

    paired = android or android_previews or android_e2e
    protocols = {"13"} if android_e2e else {"12", "13"}
    data = validate(run)
    if not data["figmaFileKey"]:
        raise ValueError(
            "Set figmaFileKey in test/secrets/config.local.json before running with --publish"
        )
    token = bridge_key()
    complete = threading.Event()
    incompatible_plugin = threading.Event()
    images = {image["id"]: image for image in data["images"]}

    class Handler(BaseHTTPRequestHandler):
        def log_message(self, *args) -> None:
            pass

        def respond(
            self, status: int, body: bytes, kind: str = "application/json"
        ) -> None:
            self.send_response(status)
            self.send_header("Content-Type", kind)
            self.send_header("Content-Length", str(len(body)))
            self.send_header("Access-Control-Allow-Origin", "*")
            self.send_header(
                "Access-Control-Allow-Headers",
                "Authorization, Content-Type, X-DoglyadAI-Regression-Protocol",
            )
            self.send_header("Access-Control-Allow-Methods", "GET, POST, OPTIONS")
            self.send_header("Access-Control-Allow-Private-Network", "true")
            self.send_header("Cache-Control", "no-store")
            self.end_headers()
            self.wfile.write(body)

        def do_OPTIONS(self) -> None:
            self.respond(204, b"")

        def is_authorized(self) -> bool:
            return secrets.compare_digest(
                self.headers.get("Authorization", ""), "Bearer " + token
            )

        def do_GET(self) -> None:
            if not self.is_authorized():
                self.respond(401, b"{}")
                return
            if self.headers.get("X-DoglyadAI-Regression-Protocol") not in protocols:
                incompatible_plugin.set()
                self.respond(
                    426, b'{"error":"Restart the updated Doglyad AI Regression plugin"}'
                )
                return
            try:
                if self.path == "/manifest":
                    if validate(run) != data:
                        raise ValueError("Run manifest changed")
                    self.respond(200, json.dumps(data, ensure_ascii=False).encode())
                elif self.path.startswith("/image/") and self.path[7:] in images:
                    image = images[self.path[7:]]
                    from artifacts import sha

                    path = run / image["path"]
                    if sha(path) != image["sha256"]:
                        raise ValueError("Image changed")
                    self.respond(200, path.read_bytes(), "image/png")
                else:
                    self.respond(404, b"{}")
            except (ValueError, OSError):
                self.respond(409, b'{"error":"Run artifacts changed"}')

        def do_POST(self) -> None:
            if not self.is_authorized():
                self.respond(401, b"{}")
                return
            if self.headers.get("X-DoglyadAI-Regression-Protocol") not in protocols:
                incompatible_plugin.set()
                self.respond(
                    426, b'{"error":"Restart the updated Doglyad AI Regression plugin"}'
                )
                return
            if self.path != "/ack":
                self.respond(404, b"{}")
                return
            try:
                size = int(self.headers.get("Content-Length", "0"))
                if not 0 < size < (1024 * 1024 if paired else 8192):
                    raise ValueError("Invalid response size")
                body = json.loads(self.rfile.read(size))
                if not isinstance(body, dict):
                    raise ValueError("Invalid response")
                if validate(run) != data:
                    raise ValueError("Run manifest changed")
                if (
                    body.get("runId") != data["runId"]
                    or body.get("fileKey") != data["figmaFileKey"]
                    or body.get("imageCount") != len(images)
                    or body.get("layoutVersion") != LAYOUT_VERSION
                    or not valid_collection_bounds(body)
                    or (previews and body.get("scope") != "previews")
                    or (
                        ios_supplement
                        and (
                            body.get("scope") != "ios-supplement"
                            or body.get("preservedIOS") is not True
                        )
                    )
                    or (
                        paired
                        and not valid_android_pairs(body, data["images"], data["scope"])
                    )
                    or not body.get("nodeId")
                ):
                    raise ValueError("Wrong publication acknowledgment")
                (run / "figma-receipt.json").write_text(
                    json.dumps(body, ensure_ascii=False, indent=2) + "\n"
                )
                self.respond(200, b'{"ok":true}')
                complete.set()
            except (OSError, ValueError, json.JSONDecodeError):
                self.respond(400, b'{"error":"Invalid acknowledgment"}')

    server = ThreadingHTTPServer(("127.0.0.1", 8765), Handler)
    server.timeout = 1
    print(f"Plugin manifest: {manifest_path}", flush=True)
    print(
        "Waiting for Doglyad AI Regression in the configured Figma file. "
        "An open plugin imports automatically; no token entry is needed.",
        flush=True,
    )
    deadline = time.monotonic() + timeout
    try:
        while not complete.is_set() and time.monotonic() < deadline:
            server.handle_request()
    finally:
        server.server_close()
    if not complete.is_set() and incompatible_plugin.is_set():
        print(
            "The open Figma plugin connected using an incompatible protocol. Restart Doglyad AI Regression.",
            flush=True,
        )
    return complete.is_set()


if __name__ == "__main__":
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("run", type=Path)
    parser.add_argument("--timeout", type=int, default=900)
    parser.add_argument("--previews", action="store_true")
    parser.add_argument("--android", action="store_true")
    parser.add_argument("--android-previews", action="store_true")
    parser.add_argument("--android-e2e", action="store_true")
    parser.add_argument("--ios-run", type=Path)
    parser.add_argument("--ios-supplement", action="store_true")
    args = parser.parse_args()
    raise SystemExit(
        0
        if serve(
            args.run.resolve(),
            args.timeout,
            previews=args.previews,
            android=args.android,
            android_previews=args.android_previews,
            android_e2e=args.android_e2e,
            ios_run=args.ios_run,
            ios_supplement=args.ios_supplement,
        )
        else 1
    )
