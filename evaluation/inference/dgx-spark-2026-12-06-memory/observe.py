"""Record bounded host memory observations without retaining samples in RAM."""

from __future__ import annotations

import argparse
import json
import time
from pathlib import Path


def _sample() -> dict:
    memory = {
        line.split(":")[0]: int(line.split()[1])
        for line in Path("/proc/meminfo").read_text().splitlines()
        if line.split(":")[0]
        in {"MemAvailable", "AnonPages", "Cached", "Slab", "SwapTotal", "SwapFree"}
    }
    processes = []
    for path in Path("/proc").glob("[0-9]*/status"):
        try:
            fields = dict(line.split(":", 1) for line in path.read_text().splitlines())
            processes.append(
                {
                    "pid": int(path.parent.name),
                    "name": fields["Name"].strip(),
                    "rssKiB": int(fields.get("VmRSS", "0 kB").split()[0]),
                    "swapKiB": int(fields.get("VmSwap", "0 kB").split()[0]),
                }
            )
        except (OSError, ValueError, KeyError):
            continue
    processes.sort(key=lambda row: row["rssKiB"] + row["swapKiB"], reverse=True)
    return {"time": time.time(), "memory": memory, "processes": processes[:10]}


def main() -> int:
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--output", type=Path, required=True)
    parser.add_argument("--duration", type=int, default=86400)
    parser.add_argument("--interval", type=int, default=60)
    args = parser.parse_args()
    if args.duration < 1 or args.interval < 1:
        raise ValueError("Duration and interval must be positive")
    deadline = time.monotonic() + args.duration
    with args.output.open("x") as stream:
        while True:
            stream.write(json.dumps(_sample()) + "\n")
            stream.flush()
            remaining = deadline - time.monotonic()
            if remaining <= 0:
                break
            time.sleep(min(args.interval, remaining))
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
