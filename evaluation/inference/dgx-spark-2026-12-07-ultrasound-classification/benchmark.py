"""Run public deidentified ultrasound cases against one private engine."""

from __future__ import annotations

import argparse
import base64
import copy
import json
import hashlib
import subprocess
import sys
import threading
import time
import urllib.error
import urllib.request
from pathlib import Path
from typing import Any


def _memory() -> dict[str, int]:
    keys = {
        "MemTotal",
        "MemAvailable",
        "Cached",
        "AnonPages",
        "Slab",
        "SwapTotal",
        "SwapFree",
    }
    return {
        line.split(":")[0]: int(line.split()[1])
        for line in Path("/proc/meminfo").read_text().splitlines()
        if line.split(":")[0] in keys
    }


def _request(
    case: dict[str, Any], url: str, model: str, image_root: Path
) -> dict[str, Any]:
    payload = copy.deepcopy(case["payload"])
    for message in payload["messages"]:
        for item in message["content"]:
            if item["type"] != "image_url":
                continue
            source = item["image_url"]["url"]
            if not source.startswith("file:images/"):
                raise ValueError("Only frozen local benchmark images are supported")
            path = (image_root / source[5:]).resolve()
            if not path.is_relative_to(image_root.resolve()):
                raise ValueError("Image path outside benchmark directory")
            item["image_url"]["url"] = (
                "data:image/png;base64," + base64.b64encode(path.read_bytes()).decode()
            )
    payload["model"] = model
    payload["stream"] = True
    payload["stream_options"] = {"include_usage": True}
    if "/medgemma-2-" in model:
        payload["chat_template_kwargs"] = {"enable_thinking": False}
    started = time.monotonic()
    result: dict[str, Any] = {
        "case": case["id"],
        "model": model,
        "started": time.time(),
        "memoryBefore": _memory(),
        "content": "",
        "reasoning": "",
        "usage": None,
        "ttftSeconds": None,
        "finishReason": None,
    }
    request = urllib.request.Request(
        url + "/v1/chat/completions",
        data=json.dumps(payload).encode(),
        headers={"Content-Type": "application/json"},
    )
    try:
        with urllib.request.urlopen(request, timeout=120) as response:
            result["httpStatus"] = response.status
            for line in response:
                if time.monotonic() - started > 120:
                    raise TimeoutError("Application inference deadline exceeded")
                if not line.startswith(b"data: "):
                    continue
                data = line[6:].strip()
                if data == b"[DONE]":
                    break
                event = json.loads(data)
                if event.get("error"):
                    raise ValueError("Engine stream error")
                if event.get("usage"):
                    result["usage"] = event["usage"]
                for choice in event.get("choices", []):
                    delta = choice.get("delta", {})
                    content = delta.get("content") or ""
                    reasoning = (
                        delta.get("reasoning") or delta.get("reasoning_content") or ""
                    )
                    if content and result["ttftSeconds"] is None:
                        result["ttftSeconds"] = time.monotonic() - started
                    result["content"] += content
                    result["reasoning"] += reasoning
                    result["finishReason"] = (
                        choice.get("finish_reason") or result["finishReason"]
                    )
                    if len(result["content"]) + len(result["reasoning"]) > 262144:
                        raise ValueError("Response size limit exceeded")
    except urllib.error.HTTPError as error:
        result["httpStatus"] = error.code
        result["error"] = error.read(4000).decode(errors="replace")
    except Exception as error:
        result["error"] = type(error).__name__ + ": " + str(error)
    result["seconds"] = time.monotonic() - started
    result["memoryAfter"] = _memory()
    return result


def main() -> int:
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--url", required=True)
    parser.add_argument("--model", required=True)
    parser.add_argument("--output", type=Path, required=True)
    parser.add_argument("--image-root", type=Path, required=True)
    parser.add_argument(
        "--cases", type=Path, default=Path(__file__).with_name("cases.json")
    )
    args = parser.parse_args()
    cases = json.loads(args.cases.read_text())
    stop = threading.Event()

    def observe() -> None:
        with args.output.with_suffix(".memory.jsonl").open("x") as stream:
            while not stop.is_set():
                stream.write(
                    json.dumps({"time": time.time(), "memory": _memory()}) + "\n"
                )
                stream.flush()
                stop.wait(1)

    observer = threading.Thread(target=observe, daemon=True)
    observer.start()
    try:
        with args.output.open("x") as stream:
            for index, case in enumerate(cases):
                if _memory()["MemAvailable"] < 8 * 1024 * 1024:
                    raise MemoryError("Host reserve below 8 GiB")
                result = _request(case, args.url, args.model, args.image_root)
                stream.write(json.dumps(result, ensure_ascii=False) + "\n")
                stream.flush()
                print(
                    json.dumps(
                        {
                            "model": args.model,
                            "case": case["id"],
                            "progress": f"{index + 1}/{len(cases)}",
                            "seconds": round(result["seconds"], 2),
                            "status": result.get("httpStatus"),
                            "isError": "error" in result,
                        }
                    ),
                    flush=True,
                )
    finally:
        stop.set()
        observer.join(3)
    experiments = args.cases.with_name("experiments.json")
    if args.cases.name == "cases.json" and experiments.exists():
        for experiment in json.loads(experiments.read_text())["secondarySuites"]:
            if args.model not in experiment["models"]:
                continue
            case_path = args.cases.with_name(experiment["cases"])
            if (
                hashlib.sha256(case_path.read_bytes()).hexdigest()
                != experiment["sha256"]
            ):
                raise ValueError("Secondary suite checksum mismatch")
            subprocess.run(
                [
                    sys.executable,
                    str(Path(__file__).resolve()),
                    "--url",
                    args.url,
                    "--model",
                    args.model,
                    "--cases",
                    str(case_path),
                    "--image-root",
                    str(args.image_root),
                    "--output",
                    str(
                        args.output.with_name(
                            args.output.stem + "-" + experiment["id"] + ".jsonl"
                        )
                    ),
                ],
                check=True,
            )
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
