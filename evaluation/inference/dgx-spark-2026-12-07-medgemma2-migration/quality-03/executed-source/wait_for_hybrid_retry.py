"""Retry the audited hybrid after the documented fused-QKV startup failure is restored."""

from __future__ import annotations

import fcntl
import json
import os
import sys
import time

from run_quantization import INFERENCE
from runtime import ROOT


def main() -> int:
    deadline = time.monotonic() + 7200
    while time.monotonic() < deadline:
        state = json.loads((ROOT / "quality-02/runtime.json").read_text())
        if state.get("restorationError"):
            raise RuntimeError("Prior restoration failed; retry cancelled")
        audit_path = ROOT / "export-audit-hybrid-vllm.json"
        if (
            state.get("restored")
            and state.get("newIdleObservation")
            and audit_path.exists()
        ):
            if (
                state.get("error")
                != "RuntimeError: Engine exited: doglyad-migration-2-26b-hybrid"
            ):
                raise RuntimeError("Unexpected prior failure; retry cancelled")
            log = (ROOT / "quality-02/interrupted-engine.log").read_text()
            if (
                "different quantization schemes" not in log
                or "self_attn.qkv_proj" not in log
            ):
                raise RuntimeError("Expected fused-QKV failure is absent")
            compatibility = json.loads(
                (
                    ROOT / "nvfp4-experts-bf16-dense-vllm/vllm-compatibility.json"
                ).read_text()
            )
            if (
                not compatibility["isPassed"]
                or not compatibility["isAllWeightFilesHardlinked"]
            ):
                raise RuntimeError("Compatibility checks failed")
            with (INFERENCE / "evaluation.lock").open("a") as lock:
                try:
                    fcntl.flock(lock, fcntl.LOCK_EX | fcntl.LOCK_NB)
                except BlockingIOError:
                    time.sleep(3)
                    continue
            print(
                json.dumps({"event": "hybrid_retry_starting", "time": time.time()}),
                flush=True,
            )
            os.execv(
                sys.executable,
                [
                    sys.executable,
                    str(ROOT / "run_quality.py"),
                    "--attempt",
                    "3",
                    "--models",
                    "26b-hybrid",
                    "--quantized-directory",
                    str(ROOT / "nvfp4-experts-bf16-dense-vllm"),
                    "--export-audit",
                    str(audit_path),
                ],
            )
        time.sleep(3)
    raise TimeoutError("Hybrid retry prerequisite wait exceeded two hours")


if __name__ == "__main__":
    raise SystemExit(main())
