"""Exercise two requests per model, near-limit contexts and simultaneous image requests."""

from __future__ import annotations

import argparse
import concurrent.futures
import copy
import json
import time
import urllib.error
import urllib.request
from pathlib import Path
from typing import Any

from benchmark import _request
from runtime import ROOT


def _tokens(url: str, model: str, messages: list[dict[str, Any]]) -> int:
    payload: dict[str, Any] = {
        "model": model,
        "messages": messages,
        "add_generation_prompt": True,
    }
    if "/medgemma-2-" in model:
        payload["chat_template_kwargs"] = {"enable_thinking": False}
    request = urllib.request.Request(
        url + "/tokenize",
        data=json.dumps(payload).encode(),
        headers={"Content-Type": "application/json"},
    )
    with urllib.request.urlopen(request, timeout=30) as response:
        return int(json.load(response)["count"])


def _long_case(url: str, model: str, index: int) -> dict[str, Any]:
    def messages(count: int) -> list[dict[str, Any]]:
        text = (
            f"Synthetic load request {index}. "
            + (f"Item{index}: alpha beta gamma delta. " * count)
            + '\nReturn only {"ok":true}.'
        )
        return [{"role": "user", "content": [{"type": "text", "text": text}]}]

    low, high = 1, 6000
    while low + 1 < high:
        middle = (low + high) // 2
        if _tokens(url, model, messages(middle)) <= 16256:
            low = middle
        else:
            high = middle
    selected = messages(low)
    return {
        "id": f"long-context-{index}",
        "inputTokens": _tokens(url, model, selected),
        "payload": {
            "messages": selected,
            "temperature": 0,
            "max_tokens": 128,
            "seed": 42,
            "response_format": {
                "type": "json_schema",
                "json_schema": {
                    "name": "load_response",
                    "schema": {
                        "type": "object",
                        "properties": {"ok": {"type": "boolean"}},
                        "required": ["ok"],
                        "additionalProperties": False,
                    },
                },
            },
        },
    }


def _batch(
    requests: list[tuple[dict[str, Any], str, str]], phase: str, output: Path
) -> None:
    started = time.monotonic()
    failures = []
    with concurrent.futures.ThreadPoolExecutor(max_workers=len(requests)) as executor:
        futures = {
            executor.submit(_request, case, url, model): case
            for case, url, model in requests
        }
        with output.open("a") as stream:
            for future in concurrent.futures.as_completed(futures):
                result = future.result()
                case = futures[future]
                result.update(phase=phase, inputTokens=case.get("inputTokens"))
                stream.write(json.dumps(result, ensure_ascii=False) + "\n")
                stream.flush()
                try:
                    if (
                        result.get("error")
                        or result.get("httpStatus") != 200
                        or result.get("finishReason") != "stop"
                    ):
                        raise ValueError("Failed or incomplete generation")
                    value = json.loads(result["content"])
                    if phase == "two-near-limit-contexts" and value != {"ok": True}:
                        raise ValueError("Unexpected long-context response")
                except (ValueError, KeyError) as error:
                    failures.append(
                        {
                            "model": result["model"],
                            "case": result["case"],
                            "error": str(error),
                        }
                    )
                print(
                    json.dumps(
                        {
                            "phase": phase,
                            "model": result["model"],
                            "case": result["case"],
                            "status": result.get("httpStatus"),
                            "seconds": result["seconds"],
                            "isError": bool(result.get("error")),
                        }
                    ),
                    flush=True,
                )
    print(
        json.dumps(
            {
                "event": "phase_complete",
                "phase": phase,
                "seconds": time.monotonic() - started,
            }
        ),
        flush=True,
    )
    if failures:
        raise RuntimeError(json.dumps({"phase": phase, "failures": failures}))


def main() -> int:
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--routes", type=Path, required=True)
    parser.add_argument("--output", type=Path, required=True)
    args = parser.parse_args()
    if args.output.exists():
        raise FileExistsError(args.output)
    routes = json.loads(args.routes.read_text())
    report_cases = json.loads((ROOT / "report-cases.json").read_text())
    report = next(case for case in report_cases if case["id"] == "protocol-004-ru-1")
    requests = []
    for model, url in routes.items():
        for index in range(2):
            case = copy.deepcopy(report)
            case["id"] += f"-parallel-{index}"
            case["payload"]["messages"][1]["content"][0]["text"] += (
                f"\nSynthetic load request {index}."
            )
            requests.append((case, url, model))
    _batch(requests, "eight-image-reports", args.output)
    long_cases = []
    for model, url in routes.items():
        requests = []
        for index in range(2):
            case = _long_case(url, model, index)
            long_cases.append({"model": model, **case})
            requests.append((case, url, model))
        _batch(requests, "two-near-limit-contexts", args.output)
    args.output.with_name("long-context-cases.json").write_text(
        json.dumps(long_cases, ensure_ascii=False, indent=2) + "\n"
    )
    classification = json.loads((ROOT / "classification-cases.json").read_text())
    six_images = [
        case
        for case in classification
        if case["id"].startswith("multi-6-") and case["id"].endswith("forward")
    ]
    requests = [
        (copy.deepcopy(case), url, model)
        for model, url in routes.items()
        for case in six_images
    ]
    _batch(requests, "eight-six-image-requests", args.output)
    rejected = 0
    for model, url in routes.items():
        request = urllib.request.Request(
            url + "/v1/chat/completions",
            data=json.dumps(
                {
                    "model": model,
                    "messages": [
                        {"role": "user", "content": "Synthetic context overflow check."}
                    ],
                    "max_tokens": 16385,
                }
            ).encode(),
            headers={"Content-Type": "application/json"},
        )
        status = None
        try:
            with urllib.request.urlopen(request, timeout=30) as response:
                status = response.status
        except urllib.error.HTTPError as error:
            status = error.code
        with args.output.open("a") as stream:
            stream.write(
                json.dumps(
                    {
                        "model": model,
                        "phase": "overflow-rejection",
                        "httpStatus": status,
                        "isExpected": status == 400,
                    }
                )
                + "\n"
            )
        rejected += status == 400
    if rejected != len(routes):
        raise RuntimeError("Not every engine rejected context overflow")
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
