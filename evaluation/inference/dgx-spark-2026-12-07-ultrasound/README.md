# Real ultrasound comparison on DGX Spark — 2026-12-07

Status: **interrupted protocol pilot**. Do not use these scores to rank models or
decide replacements. The request to estimate benign/malignant class was potentially
contradicted by “Do not infer patient history or pathology.” The descriptor
vocabulary also needed clearer instructions. Outputs are preserved as diagnostic
evidence. The corrected image-first, classification-only comparison on all 256
images is in `../dgx-spark-2026-12-07-ultrasound-classification/`.

This pilot supplements the earlier synthetic/text comparison in
`../dgx-spark-2026-12-07-medgemma2/`; it does not change application model catalogs.

## Dataset and provenance

The repository previously contained synthetic inference pictures and simulated
ultrasound UI fixtures, but no labeled real ultrasound benchmark. This study uses
all **256 BrEaST breast ultrasound images**, one image per patient: **154 benign,
98 malignant and 4 normal** cases. The collection supplies radiologist annotations,
lesion masks and biopsy/follow-up verification. These are dataset reference labels,
not diagnoses independently reassessed for this evaluation.

Sources and attribution:

- Pawłowska, A., Ćwierz-Pieńkowska, A., Domalik, A., Jaguś, D., Kasprzak, P.,
  Matkowski, R., Fura, Ł., Nowicki, A., and Zolek, N. (2024).
  [A Curated Benchmark Dataset for Ultrasound Based Breast Lesion Analysis,
  version 1](https://doi.org/10.7937/9WKK-Q141), TCIA, **CC BY 4.0**.
- [Dataset paper, Scientific Data 11, 148](https://doi.org/10.1038/s41597-024-02984-z).
- [Author-maintained image/annotation viewer](https://best.ippt.pan.pl/datasets/breast/).
- [Downloaded mirror, Kaggle version 1](https://www.kaggle.com/datasets/rabeasaleh2/breast-lesions-usg/versions/1).

The primary TCIA download host timed out from this network. The mirror contains
the original-named December 15, 2023 XLSX and PNG files. All 256 classification,
shape, margin, echogenicity, posterior-feature and BI-RADS labels were checked
against the authors' viewer. Margin comparison normalizes spaces around `&`.
Image identity is matched by filename stem because the viewer serves JPEG copies
for some cases. This label check does not assert byte identity with TCIA images.
The archive, clinical table, author JavaScript, each original PNG, each lesion
mask, the dataset manifest and request manifest have recorded SHA-256 hashes.

`provenance.json` records sources and verification; `dataset.json` contains
reference labels, masks and image checksums. Original image and mask bytes stay
in the ignored cache `build/evaluation/ultrasound/breast-v1/`. No crop, resize,
augmentation or mask overlay was applied before sending images. Engine-owned
preprocessing still differs between model generations. All 256 source PNG hashes
are distinct. The 252 lesion images each have one supplied tumor-mask file; a mask
can cover more than one component.

## Frozen protocol

Each primary model receives the same **264 requests**:

- 256 single-image requests using image evidence only.
- 8 multi-image requests: two fixed pairs and two fixed six-image groups, each
  presented in forward and reverse order. Groups contain equal benign and
  malignant counts, selected by a fixed SHA-256 ranking before inference.

The response schema asks for the most likely image-based class, shape, binary
margin category, echogenicity, posterior features, and one normalized point
inside the principal lesion. `uncertain` is available. Model requests never
contain ground-truth labels, biopsy results, BI-RADS, source case numbers,
original filenames or segmentation masks. Data URLs carry original PNG bytes.

All primary requests use temperature 0, top-p 1, top-k 0, seed 42, repetition
penalty 1, and an output budget of `256 × image_count + 128` tokens. Thinking is
disabled for both MedGemma 2 variants. Text precedes the labeled images.

An additional **264-request images-first suite** is predeclared for each new
model in `experiments.json`, frozen before either new model starts. It keeps
the same images, order, schema, output budget and decoding settings, but places
all images before the instruction and supplies their ordered IDs in the text.
This follows Google's modality-order recommendation. The two downloaded model
snapshots already set `max_soft_tokens=1120` in their image processor and
`default_output_length=1120` in the vision configuration; this is not a switch
from 280 to 1120. The secondary suite changes order only. It does not use Google's
temperature-1 sampling recipe, which was investigated in the prior study.

Total planned: **1,584 requests** across four models and six suites. Primary and
secondary results remain separate. No prompt or case selection is tuned using
candidate answers.

A separate post hoc **four-case descriptor diagnostic per model** was added
after the completed original 4B suite selected `not_applicable` for every margin
and posterior-feature field. It explicitly enumerates the schema's descriptor
vocabulary in the prompt. The four images are the two already-frozen mixed-class
pairs, evaluated individually. It adds 16 requests and is not included in the
primary ranking. The primary classification choices were already explicit in
the prompt; its descriptor vocabulary was enforced by the output grammar without
being fully listed in the prompt. Descriptor agreement therefore measures this
specific prompt/schema combination and must not be generalized to an independent
clinical assessment of all feature-recognition ability.

## Engines and memory

| Suite | Weights | Runtime |
|---|---|---|
| `4b` | Current MedGemma 4B, BF16 | Existing deployed vLLM configuration, n-gram 8 |
| `27b` | Current MedGemma 27B, NVFP4 | Existing deployed vLLM configuration, n-gram 8 |
| `e4b-ngram` | MedGemma 2 E4B, BF16 | vLLM 0.28.0, n-gram 8 |
| `26b` | MedGemma 2 26B-A4B, BF16 | vLLM 0.28.0, default runner |

Candidate revisions are pinned in `run_study.py`; their cached weights were
SHA-256 verified in the previous study. Both candidates use context 16,384,
maximum 2 sequences, 2,048 batched tokens, 4 GiB KV cache, six images and a
0.5 GiB multimodal processor cache. The existing 27B uses its deployed 8 GiB KV
cache. This compares deployable configurations, not equal-precision architectures.

Only one engine runs at a time. The managed working stack is stopped once,
then restored in the runner's `finally` block. An 8 GiB available-memory guard
applies before requests and during startup. The existing bounded idle observer
is interrupted with its data preserved as `idle-before.jsonl`; after restoration,
a fresh 24-hour observation starts. API authentication, private bindings, model
catalogs and profiles are preserved. Temporary candidate containers are removed.

The approximately 10-hour idle segment before this study had available RAM
18.797 → 19.235 GiB, with a range of 18.797–19.311 GiB. This segment does not show
progressive loss of available RAM. It is not a completed 24-hour or multi-day
stability test.

## Scoring and interpretation

`analyze.py` uses reference labels and binary masks; no LLM judges the answers.
Invalid JSON/schema, HTTP failures, incomplete generation, missing/repeated image
IDs and image-order violations are errors. Abstentions are retained as errors
in accuracy denominators. They are also counted separately.

- Primary diagnostic comparison: class accuracy and balanced class accuracy on
  all 252 lesion images. Balanced accuracy is the mean of benign-class recall
  and malignant-class recall. Each class recall and its Wilson interval is saved.
- The four normal images are reported separately; they cannot establish reliable
  normal-case specificity. Overall three-class accuracy is also saved.
- Feature agreement uses all 252 lesion images, including incorrectly classified
  or uncertain ones. Compound margin labels are reduced to circumscribed versus
  not circumscribed; other scored descriptors use their stated categories.
- Point localization counts any point inside the original tumor mask. Null,
  out-of-range points and failed responses count as misses on lesion cases.
  This metric is not segmentation quality. Image-center and uniform-random
  baselines are supplied because many lesions are near the image center.
- Multi-image classification and point scores retain the original image identity.
  Agreement with the corresponding single-image answer is reported separately.
- Paired candidate comparisons include corrected/regressed case counts, an exact
  McNemar statistic, and 10,000 paired class-stratified bootstrap replicates
  with seed 42 for the balanced-accuracy difference interval.
- Latency is wall-clock streaming completion time and time to first content token.
  Every request and startup phase records host memory; cache and process memory
  are not conflated with model parameter size.

These are retrospective image-reading results on one public breast dataset.
Training overlap is unknown. A single selected frame is not a complete clinical
examination; difficult cases may need history, other views, Doppler, elastography,
or biopsy. This does not validate thyroid, abdominal, obstetric or other ultrasound
examinations, Russian report generation, or the full authenticated application
workflow. It cannot alone justify a production model replacement.

## Artifacts and reproduction

- `prepare.py`: extract the cached mirror, verify author labels, freeze primary
  requests and masks/image provenance.
- `cases.json`, `cases-images-first.json`: frozen requests without embedded images.
- `benchmark.py`: bounded streaming requests and separate secondary-suite dispatch.
- `runtime.py`, `run_study.py`: isolated startup, memory guard and restoration.
- `*.jsonl`: raw public-benchmark responses and memory observations.
- `runtime.json`: engine commands, startup/restoration state, OOM counters and
  before/after profile checksums.
- `summary.json`, `scored-singles.json`: reproducible scoring and per-case evidence.

Use a new study directory for a new run. Do not overwrite this run's responses.
Preparation requires the source archive, clinical table and extracted author
viewer annotations in the cache. Local preparation/analysis uses Python 3.11,
Pillow, NumPy and jsonschema. DGX inference uses Python stdlib only. To recalculate
scores from recorded responses, run from the repository root:

```bash
.venv311/bin/python evaluation/inference/dgx-spark-2026-12-07-ultrasound/analyze.py
```

Google reference: [MedGemma 2 model card — best practices](https://huggingface.co/google/medgemma-2-E4B-it#best-practices).
