"""Calibrate language-layer NVFP4 for the frozen MedGemma 2 MoE checkpoint."""

from __future__ import annotations

import argparse
import hashlib
import importlib.metadata
import json
import time
from pathlib import Path
from typing import Any

import torch
from datasets import Dataset
from llmcompressor import oneshot
from llmcompressor.modifiers.quantization import QuantizationModifier
from llmcompressor.utils import load_context
from transformers import AutoProcessor, Gemma4ForConditionalGeneration


def _collate(batch: list[dict[str, Any]]) -> dict[str, torch.Tensor]:
    if len(batch) != 1:
        raise ValueError("Calibration requires one example per batch")
    return {key: torch.tensor([value]) for key, value in batch[0].items()}


def _sha(path: Path) -> str:
    with path.open("rb") as stream:
        return hashlib.file_digest(stream, "sha256").hexdigest()


def main() -> int:
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--model", type=Path, required=True)
    parser.add_argument("--calibration", type=Path, required=True)
    parser.add_argument("--output", type=Path, required=True)
    parser.add_argument("--offload", type=Path, required=True)
    args = parser.parse_args()
    if args.output.exists() or args.offload.exists():
        raise FileExistsError("Quantization outputs must use new directories")
    args.offload.mkdir(parents=True)
    started = time.time()
    torch.manual_seed(42)
    torch.set_num_threads(8)
    if not torch.cuda.is_available():
        raise RuntimeError("CUDA is required for this calibrated export")
    processor = AutoProcessor.from_pretrained(args.model, local_files_only=True)
    rows = json.loads(args.calibration.read_text())
    if len(rows) != 20:
        raise ValueError("Frozen calibration must contain 20 examples")
    encoded_rows = []
    lengths = []
    for row in rows:
        messages = [
            {
                "role": message["role"],
                "content": [{"type": "text", "text": message["content"]}],
            }
            for message in row["messages"]
        ]
        encoded = processor.apply_chat_template(
            messages,
            tokenize=True,
            return_dict=True,
            return_tensors="pt",
            padding=False,
            truncation=True,
            max_length=8192,
            add_generation_prompt=False,
            enable_thinking=False,
        )
        encoded_rows.append(
            {key: value.squeeze(0).tolist() for key, value in encoded.items()}
        )
        lengths.append(len(encoded_rows[-1]["input_ids"]))
    with load_context(Gemma4ForConditionalGeneration, load_mtp=False):
        model = Gemma4ForConditionalGeneration.from_pretrained(
            args.model,
            dtype=torch.bfloat16,
            local_files_only=True,
            attn_implementation="sdpa",
            device_map="auto_offload",
            max_memory={"cpu": 16 * 1024**3},
            offload_folder=str(args.offload),
        )
    ignore = [
        "lm_head",
        "re:.*embed.*",
        "re:.*router.*",
        "re:.*vision_tower.*",
        "re:.*multi_modal_projector.*",
    ]
    recipe = QuantizationModifier(targets="Linear", scheme="NVFP4", ignore=ignore)
    print(
        json.dumps({"event": "model_loaded", "time": time.time(), "lengths": lengths}),
        flush=True,
    )
    is_original_cache_enabled = model.config.get_text_config().use_cache
    model.config.get_text_config().use_cache = False
    oneshot(
        model=model,
        processor=processor,
        dataset=Dataset.from_list(encoded_rows),
        data_collator=_collate,
        recipe=recipe,
        max_seq_length=8192,
        num_calibration_samples=len(rows),
        shuffle_calibration_samples=False,
    )
    model.config.get_text_config().use_cache = is_original_cache_enabled
    quantized_names = [
        name
        for name, module in model.named_modules()
        if getattr(module, "quantization_scheme", None) is not None
    ]
    if not quantized_names or any(
        any(part in name for part in ["embed", "vision_tower", "router", "lm_head"])
        for name in quantized_names
    ):
        raise RuntimeError("Unexpected quantization target inventory")
    print(
        json.dumps({"event": "saving", "quantizedModules": len(quantized_names)}),
        flush=True,
    )
    model.save_pretrained(args.output, save_compressed=True, max_shard_size="4GB")
    processor.save_pretrained(args.output)
    metadata = {
        "started": started,
        "completed": time.time(),
        "source": str(args.model),
        "recipe": "Calibrated NVFP4 W4A4, language linear layers and MoE experts",
        "ignore": ignore,
        "calibrationSha256": _sha(args.calibration),
        "calibrationCount": len(rows),
        "tokenLengths": lengths,
        "seed": 42,
        "maxSequenceLength": 8192,
        "cpuOffloadBudgetGiB": 16,
        "quantizedModules": quantized_names,
        "versions": {
            name: importlib.metadata.version(name)
            for name in [
                "torch",
                "transformers",
                "llmcompressor",
                "compressed-tensors",
                "accelerate",
                "datasets",
            ]
        },
        "gpu": torch.cuda.get_device_name(),
        "peakAllocatedBytes": torch.cuda.max_memory_allocated(),
        "scriptSha256": _sha(Path(__file__)),
        "files": {
            path.name: {"bytes": path.stat().st_size, "sha256": _sha(path)}
            for path in sorted(args.output.iterdir())
            if path.is_file()
        },
    }
    (args.output / "quantization-run.json").write_text(
        json.dumps(metadata, indent=2) + "\n"
    )
    print(
        json.dumps({"event": "complete", "seconds": time.time() - started}), flush=True
    )
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
