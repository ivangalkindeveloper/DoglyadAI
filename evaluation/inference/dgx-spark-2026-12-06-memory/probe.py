"""Synthetic DGX memory checks; run on the host without patient data or credentials."""

from __future__ import annotations

import argparse
import concurrent.futures
import json
import random
import struct
import subprocess
import threading
import time
import urllib.error
import urllib.request
import base64
import zlib
from pathlib import Path
from typing import Any


def _memory() -> dict[str, int | float]:
    fields = {
        line.split(":")[0]: int(line.split()[1])
        for line in Path("/proc/meminfo").read_text().splitlines()
        if line.split(":")[0]
        in {
            "MemTotal",
            "MemAvailable",
            "SwapTotal",
            "SwapFree",
            "AnonPages",
            "Cached",
            "Slab",
        }
    }
    fields["time"] = time.time()
    fields.update(
        {
            line.split()[0]: int(line.split()[1])
            for line in Path("/proc/vmstat").read_text().splitlines()
            if line.split()[0] in {"oom_kill", "pswpin", "pswpout"}
        }
    )
    return fields


def _containers() -> list[dict[str, Any]]:
    ids = subprocess.check_output(
        [
            "docker",
            "ps",
            "-aq",
            "--filter",
            "label=com.docker.compose.project=doglyad-dgx",
        ],
        text=True,
    ).split()
    rows = json.loads(subprocess.check_output(["docker", "inspect", *ids]))
    return [
        {
            "service": r["Config"]["Labels"]["com.docker.compose.service"],
            "id": r["Id"],
            "image": r["Image"],
            "state": r["State"]["Status"],
            "health": r["State"].get("Health", {}).get("Status"),
            "isOomKilled": r["State"]["OOMKilled"],
            "restarts": r["RestartCount"],
            "ip": next(iter(r["NetworkSettings"]["Networks"].values()))["IPAddress"],
        }
        for r in rows
        if r["Config"]["Labels"]["com.docker.compose.service"] != "model_download"
    ]


def _fetch(url: str, payload: dict[str, Any] | None = None) -> Any:
    request = urllib.request.Request(
        url,
        data=json.dumps(payload).encode() if payload is not None else None,
        headers={"Content-Type": "application/json"},
    )
    with urllib.request.build_opener(urllib.request.ProxyHandler({})).open(
        request, timeout=600
    ) as response:
        return json.load(response)


def _image(seed: int) -> str:
    width, height = 1024, 768
    pixels = random.Random(seed).randbytes(width * height)
    raw = b"".join(b"\x00" + pixels[y * width : (y + 1) * width] for y in range(height))

    def chunk(kind: bytes, content: bytes) -> bytes:
        return (
            struct.pack(">I", len(content))
            + kind
            + content
            + struct.pack(">I", zlib.crc32(kind + content))
        )

    png = (
        b"\x89PNG\r\n\x1a\n"
        + chunk(b"IHDR", struct.pack(">IIBBBBB", width, height, 8, 0, 0, 0, 0))
        + chunk(b"IDAT", zlib.compress(raw, 1))
        + chunk(b"IEND", b"")
    )
    return "data:image/png;base64," + base64.b64encode(png).decode()


def _payload(model: str, images: int, seed: int) -> dict[str, Any]:
    content: list[dict[str, Any]] = [
        {
            "type": "text",
            "text": f"Synthetic memory test {seed}. Images contain random noise. Return JSON with status ok.",
        }
    ]
    content.extend(
        {"type": "image_url", "image_url": {"url": _image(seed * 10 + i)}}
        for i in range(images)
    )
    return {
        "model": model,
        "temperature": 0,
        "max_tokens": 32,
        "messages": [{"role": "user", "content": content}],
        "response_format": {
            "type": "json_schema",
            "json_schema": {
                "name": "readiness",
                "schema": {
                    "type": "object",
                    "properties": {"status": {"type": "string", "enum": ["ok"]}},
                    "required": ["status"],
                    "additionalProperties": False,
                },
            },
        },
    }


def _long_payload(url: str, model: str, seed: int) -> dict[str, Any]:
    payload = _payload(model, 0, seed)
    phrase = (
        "Synthetic observation: size and structure were recorded for the memory test. "
    )
    low, high = 0, 2000
    while low + 1 < high:
        middle = (low + high) // 2
        text = f"Test {seed}. " + phrase * middle + "Return JSON with status ok."
        messages = [{"role": "user", "content": text}]
        count = _fetch(url + "/tokenize", {"model": model, "messages": messages})[
            "count"
        ]
        if count <= 15000:
            low = middle
        else:
            high = middle
    payload["messages"] = [
        {
            "role": "user",
            "content": f"Test {seed}. " + phrase * low + "Return JSON with status ok.",
        }
    ]
    return payload


def _request(
    url: str, payload: dict[str, Any], phase: str, barrier: threading.Barrier
) -> dict[str, Any]:
    barrier.wait(timeout=60)
    started = time.monotonic()
    row = {"model": payload["model"], "phase": phase, "isPassed": False}
    try:
        value = _fetch(url + "/v1/chat/completions", payload)
        choice = value["choices"][0]
        row.update(
            isPassed=json.loads(choice["message"]["content"]) == {"status": "ok"}
            and choice["finish_reason"] == "stop",
            usage=value["usage"],
            finish=choice["finish_reason"],
        )
    except Exception as error:
        row["error"] = type(error).__name__
        if isinstance(error, urllib.error.HTTPError):
            row["httpStatus"] = error.code
            row["detail"] = error.read().decode()[:500]
    row["seconds"] = round(time.monotonic() - started, 2)
    print(json.dumps(row), flush=True)
    return row


def main() -> int:
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument(
        "--profile", type=Path, default=Path("/opt/doglyad/inference/profile.json")
    )
    parser.add_argument("--output", type=Path, required=True)
    args = parser.parse_args()
    args.output.mkdir(parents=True, exist_ok=True)
    profile = json.loads(args.profile.read_text())
    containers = _containers()
    lookup = {row["service"]: row for row in containers}
    models = [
        (m["modelId"], "http://" + lookup[m["service"]]["ip"] + ":8000")
        for m in profile["models"]
    ]
    report: dict[str, Any] = {
        "started": time.time(),
        "before": _memory(),
        "containersBefore": containers,
        "results": [],
    }
    is_finished = threading.Event()
    is_aborted = threading.Event()

    def sample() -> None:
        consecutive = 0
        with (args.output / "memory.jsonl").open("w") as stream:
            while not is_finished.is_set():
                row = _memory()
                stream.write(json.dumps(row) + "\n")
                stream.flush()
                consecutive = (
                    consecutive + 1 if row["MemAvailable"] < 8 * 1024 * 1024 else 0
                )
                if consecutive >= 3 and not is_aborted.is_set():
                    is_aborted.set()
                    candidate = lookup.get("vllm_medgemma_15_4b") or lookup.get(
                        "vllm_medgemma_4b"
                    )
                    if candidate:
                        subprocess.run(
                            ["docker", "stop", "--timeout", "5", candidate["id"]],
                            capture_output=True,
                            timeout=20,
                            check=False,
                        )
                    print("MEMORY_FLOOR_REACHED_TEST_ABORTED", flush=True)
                is_finished.wait(1)

    sampler = threading.Thread(target=sample, daemon=True)
    sampler.start()
    try:
        for phase, count, images in [
            ("text", 1, 0),
            ("images", 1, 6),
            ("parallel_images_1", 2, 6),
            ("parallel_images_2", 2, 6),
            ("parallel_images_3", 2, 6),
            ("parallel_long_text", 2, 0),
        ]:
            if is_aborted.is_set():
                break
            jobs = []
            for i, (model, url) in enumerate(models):
                for j in range(count):
                    seed = len(report["results"]) * 100 + i * 10 + j
                    payload = (
                        _long_payload(url, model, seed)
                        if phase == "parallel_long_text"
                        else _payload(model, images, seed)
                    )
                    jobs.append((url, payload))
            barrier = threading.Barrier(len(jobs))
            with concurrent.futures.ThreadPoolExecutor(
                max_workers=len(jobs)
            ) as executor:
                futures = [
                    executor.submit(_request, url, payload, phase, barrier)
                    for url, payload in jobs
                ]
                report["results"].extend(f.result() for f in futures)
            (args.output / "results.json").write_text(
                json.dumps(report, indent=2) + "\n"
            )
            if any(not row["isPassed"] for row in report["results"]):
                break
    finally:
        is_finished.set()
        sampler.join(timeout=25)
        report["after"] = _memory()
        report["containersAfter"] = _containers()
        report["isAborted"] = is_aborted.is_set()
        samples = [
            json.loads(line)
            for line in (args.output / "memory.jsonl").read_text().splitlines()
        ]
        report["minimumAvailableGiB"] = (
            min(row["MemAvailable"] for row in samples) / 1024 / 1024
        )
        report["maximumSwapUsedGiB"] = (
            max(row["SwapTotal"] - row["SwapFree"] for row in samples) / 1024 / 1024
        )
        report["finished"] = time.time()
        report["isPassed"] = (
            not report["isAborted"]
            and len(report["results"]) == len(models) * 10
            and all(row["isPassed"] for row in report["results"])
        )
        (args.output / "results.json").write_text(json.dumps(report, indent=2) + "\n")
        print(
            json.dumps(
                {
                    key: report[key]
                    for key in [
                        "isPassed",
                        "isAborted",
                        "minimumAvailableGiB",
                        "maximumSwapUsedGiB",
                    ]
                }
            ),
            flush=True,
        )
    return 0 if report["isPassed"] else 1


if __name__ == "__main__":
    raise SystemExit(main())
