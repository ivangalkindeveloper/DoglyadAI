"""Build the experts-only variant after the first candidate finishes its measured requests."""

from __future__ import annotations

import json
import subprocess
import time

from run_quantization import SNAPSHOT
from runtime import IMAGE, ROOT


def main() -> int:
    deadline = time.monotonic() + 7200
    while time.monotonic() < deadline:
        state = json.loads((ROOT / "quality-01/runtime.json").read_text())
        if state.get("error"):
            raise RuntimeError("Quality suite failed before hybrid export preparation")
        if state.get("models") and state["models"][0].get("completed"):
            break
        time.sleep(3)
    else:
        raise TimeoutError("First candidate did not finish within two hours")
    runtime = {
        "started": time.time(),
        "qualityStageAtStart": [
            {key: value.get(key) for key in ["slug", "ready", "completed"]}
            for value in state["models"]
        ],
        "image": IMAGE,
        "memoryLimitGiB": 1,
        "isGpuUsed": False,
    }
    base = [
        "docker",
        "run",
        "--rm",
        "--network",
        "none",
        "--memory",
        "1g",
        "--memory-swap",
        "1g",
        "--cpus",
        "2",
        "--mount",
        "type=volume,source=doglyad-dgx-huggingface,target=/root/.cache/huggingface,readonly",
        "--mount",
        f"type=bind,source={ROOT},target=/study",
        "--entrypoint",
        "python3",
        IMAGE,
    ]
    try:
        with (ROOT / "hybrid-builder.log").open("x") as output:
            subprocess.run(
                [
                    *base,
                    "/study/derive_expert_export.py",
                    "--source",
                    SNAPSHOT,
                    "--parent",
                    "/study/nvfp4-preserved",
                    "--output",
                    "/study/nvfp4-experts-bf16-dense",
                ],
                stdout=output,
                stderr=subprocess.STDOUT,
                check=True,
                timeout=1800,
            )
            subprocess.run(
                [
                    *base,
                    "/study/audit_export.py",
                    "--source",
                    SNAPSHOT,
                    "--export",
                    "/study/nvfp4-experts-bf16-dense",
                    "--output",
                    "/study/export-audit-hybrid.json",
                    "--scope",
                    "experts",
                    "--parent",
                    "/study/nvfp4-preserved",
                ],
                stdout=output,
                stderr=subprocess.STDOUT,
                check=True,
                timeout=1800,
            )
        runtime["completed"] = time.time()
    except Exception as error:
        runtime["error"] = type(error).__name__ + ": " + str(error)
        raise
    finally:
        (ROOT / "hybrid-builder-runtime.json").write_text(
            json.dumps(runtime, indent=2) + "\n"
        )
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
