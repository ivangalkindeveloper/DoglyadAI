"""Run synthetic streaming cases against one private engine and record bounded diagnostics."""

from __future__ import annotations

import argparse
import base64
import copy
import json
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


def _request(case: dict[str, Any], url: str, model: str) -> dict[str, Any]:
    payload = copy.deepcopy(case["payload"])
    for message in payload["messages"]:
        for item in message["content"]:
            if item["type"] != "image_url":
                continue
            source = item["image_url"]["url"]
            if source.startswith("data:image/"):
                continue
            if not source.startswith("file:images/"):
                raise ValueError("Unsupported image source")
            path = (Path(__file__).parent / source[5:]).resolve()
            if not path.is_relative_to(Path(__file__).parent.resolve()):
                raise ValueError("Image outside study directory")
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
    parser.add_argument(
        "--cases", type=Path, default=Path(__file__).with_name("cases.json")
    )
    args = parser.parse_args()
    cases = json.loads(args.cases.read_text())
    is_stopped = threading.Event()

    def observe() -> None:
        with args.output.with_suffix(".memory.jsonl").open("x") as stream:
            while not is_stopped.is_set():
                stream.write(
                    json.dumps({"time": time.time(), "memory": _memory()}) + "\n"
                )
                stream.flush()
                is_stopped.wait(1)

    observer = threading.Thread(target=observe, daemon=True)
    observer.start()
    try:
        with args.output.open("x") as stream:
            for index, case in enumerate(cases):
                if _memory()["MemAvailable"] < 8 * 1024 * 1024:
                    raise MemoryError("Host reserve below 8 GiB")
                result = _request(case, args.url, args.model)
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
        is_stopped.set()
        observer.join(3)
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
