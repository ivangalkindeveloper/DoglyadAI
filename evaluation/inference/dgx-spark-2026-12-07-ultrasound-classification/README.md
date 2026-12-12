# Breast ultrasound classification — DGX Spark, 2026-12-07

Status: completed. All **1,078 requests** finished: 1,056 primary requests,
20 visual controls and two unconstrained probes. The working stack is restored
and verified. This is the corrected real-image comparison for the current
MedGemma 4B and 27B against MedGemma 2 E4B and 26B-A4B. Application catalogs and
working model profiles remain unchanged.

## Results

All four models completed 264 primary requests with HTTP 200, complete output,
valid JSON, exact array length and correct image IDs. Protocol validity does not
establish medical correctness. Counts below use all 252 lesion images.

| Model | Correct lesion class | Benign recall | Malignant recall | Balanced accuracy | Lesions called normal |
|---|---:|---:|---:|---:|---:|
| Current MedGemma 4B, BF16 | 19/252 (7.5%) | 13/154 (8.4%) | 6/98 (6.1%) | 7.3% | 219/252 |
| Current MedGemma 27B, NVFP4 | 0/252 (0.0%) | 0/154 (0.0%) | 0/98 (0.0%) | 0.0% | 250/252 |
| MedGemma 2 E4B, BF16, n-gram 8 | 35/252 (13.9%) | 31/154 (20.1%) | 4/98 (4.1%) | 12.1% | 196/252 |
| MedGemma 2 26B-A4B, BF16 | 156/252 (61.9%) | 82/154 (53.2%) | 74/98 (75.5%) | 64.4% | 26/252 |

Every model classified the four normal cases correctly. Four cases cannot establish
normal-case specificity. The unusually low scores of the first three configurations
are reproducible outputs of this prompt/engine protocol, not established estimates
of their general medical capability. Their cause has not been isolated. Model
precision, runner, speculative decoding and visual preprocessing are not identical
across architectures. The basic visual controls alone cannot resolve those factors.

26B-A4B is clearly the strongest tested configuration on this task, but it misses
24/98 malignant cases: 17 are called benign and seven normal. It also calls 53/154
benign lesions malignant. Its ordinary accuracy is only slightly above the
61.1% constant-benign baseline; balanced accuracy improves from that baseline's
50.0% to 64.4%. Malignant recall has a Wilson 95% interval of 66.1–83.0%.

E4B improves ordinary accuracy over current 4B by 16 cases, but malignant recall
falls from 6/98 to 4/98. Its paired balanced-accuracy change is +4.82 percentage
points, with bootstrap 95% interval 0.00–9.79 points. The 26B-A4B versus current
27B change is +64.38 points, with interval 58.67–70.18 points. Full confusion
tables, paired discordance and unadjusted exact McNemar results are in `summary.json`.
These intervals describe this fixed public cohort and do not address training overlap.

Multi-image responses are structurally valid but semantically unstable:

| Model | Correct class in groups | Agreement with its single-image answer | Agreement after reversing image order |
|---|---:|---:|---:|
| Current 4B | 7/32 | 6/32 | 4/16 |
| Current 27B | 3/32 | 20/32 | 4/16 |
| MedGemma 2 E4B | 4/32 | 23/32 | 9/16 |
| MedGemma 2 26B-A4B | 18/32 | 16/32 | 10/16 |

Basic visual controls score 4/5 for current 4B and 5/5 for each other model.
Current 4B correctly identifies both ultrasound images and both solid colors,
but calls a solid-red nonmedical image a radiograph instead of `other`.
These controls provide limited input-path evidence, not medical validation.

The two unconstrained 26B-A4B probes preserve their primary classifications:
case 001 is benign and case 200 malignant, although both references are benign.
Without the grammar the model returns a fenced root array instead of the requested
object containing `images`. This two-case check does not show a classification
change from removing the grammar, and cannot diagnose the other models' failures.

| Model | Single-image median / p95 | RAM increment when ready | Largest observed inference increment |
|---|---:|---:|---:|
| Current 4B | 0.918 / 0.957 s | 18.9 GiB | 19.3 GiB |
| Current 27B | 1.903 / 1.994 s | 32.7 GiB | 33.1 GiB |
| MedGemma 2 E4B | 1.575 / 1.626 s | 25.5 GiB | 26.3 GiB |
| MedGemma 2 26B-A4B | 2.841 / 2.851 s | 59.7 GiB | 61.0 GiB |

These RAM increments are measured against each isolated model's stopped baseline.
They are host available-memory deltas, not exclusive process RSS. 26B-A4B startup
took 467.7 seconds and briefly reduced available memory to **17.1 GiB**, despite
running without the other models. Maximum recorded swap use in that startup was
0.3165 GiB. E4B startup took 202.4 seconds and reached 81.9 GiB available.
The kernel OOM counter stayed at zero through the primary runs.

## Replacement decision

The [earlier text and synthetic-image comparison](../dgx-spark-2026-12-07-medgemma2/README.md)
is complementary evidence. Its colored fixtures did not test real ultrasound.

Do not replace either working model on this evidence alone. E4B has not shown the
required image-quality improvement, especially for malignant cases and image groups.
26B-A4B is the stronger candidate for further validation, including the actual
application report workflow and independently reviewed ultrasound cases.

The tested 26B-A4B BF16 configuration needs about **27.1 GiB more ready-state RAM**
than the deployed NVFP4 27B. The existing full stack had only about 19 GiB available
before testing. A simple replacement therefore has no demonstrated memory reserve,
and the observed startup peak makes simultaneous loading particularly problematic.
This is a projection from isolated measurements; unsafe full-stack cohosting was
not attempted. A different memory configuration requires its own quality and load
evaluation before changing the catalog. Working catalogs and profiles are preserved.

## Protocol correction

The earlier multi-field run in `../dgx-spark-2026-12-07-ultrasound/` is preserved
as an **interrupted protocol pilot**, not a model ranking. Its prompt asked for
a benign/malignant estimate while also saying not to infer pathology. That wording
was potentially contradictory. Its descriptor categories were also enforced by
the grammar without being fully enumerated in the instruction. The low pilot
scores cannot isolate model capability from those prompt issues.

This new run uses one unambiguous classification task. All four models receive
the same explicit definitions of benign, malignant, normal and uncertain. The
prompt asks for an image-based estimate, without a conflicting prohibition. It
does not ask for descriptors, localization, patient history or histological
subtypes. Images precede text for every model. Scores are not pooled with the
pilot, and no cases are excluded because of pilot answers.

## Data

All **256 original BrEaST images** are used, one per patient: **154 benign,
98 malignant and 4 normal** cases. The primary lesion comparison therefore has
252 cases. The four normal images are reported separately and are too few to
establish reliable normal-case specificity.

Pawłowska, A., Ćwierz-Pieńkowska, A., Domalik, A., Jaguś, D., Kasprzak, P.,
Matkowski, R., Fura, Ł., Nowicki, A., and Zolek, N. (2024),
[A Curated Benchmark Dataset for Ultrasound Based Breast Lesion Analysis,
version 1](https://doi.org/10.7937/9WKK-Q141), TCIA, **CC BY 4.0**.
See the [dataset paper](https://doi.org/10.1038/s41597-024-02984-z).

The TCIA download host timed out. The original-named December 15, 2023 XLSX and
PNGs were obtained from [Kaggle mirror version 1](https://www.kaggle.com/datasets/rabeasaleh2/breast-lesions-usg/versions/1).
All 256 class labels and the pilot's evaluated annotations were checked against
the [authors' viewer](https://best.ippt.pan.pl/datasets/breast/). Image filenames
were matched by stem because that viewer uses JPEG copies for some cases. This
is annotation verification, not a byte-identity claim against TCIA. Checksums of
the archive, table, author script and original images are in `provenance.json`
and `dataset.json`. All 256 decoded RGB images are also distinct, as recorded
in the pilot's `dataset-audit.json`.

Original PNG bytes are supplied without cropping, resizing, augmentation or mask
overlays. Engine-owned preprocessing remains model-specific. Labels, original
filenames, source IDs, BI-RADS and masks are never included in the model request.
Only data URLs and neutral ordered image IDs are sent. The dataset reference
labels derive from biopsy/follow-up verification; they were not independently
reassessed for this evaluation.

## Runs and scoring

Each model receives **264 requests**: 256 single images and eight multi-image
requests. The latter use two fixed mixed-class pairs and two fixed six-image
groups in both forward and reverse order, totaling 32 image observations.
Those observations reuse 12 distinct images; they are not 32 independent patients.
The subsets were selected by a fixed SHA-256 ranking before the pilot, and are
reused unchanged. Total planned: **1,056 requests**.
Each image is from a different case. These mixed-case batches test per-image
identity and order handling; they are not multi-view examinations of one patient.

After the completed 4B classification run labeled most lesion images as normal,
three post hoc image-input sanity controls were added per model: identify the
imaging modality of fixed cases 001 and 200, and identify the color of an existing
solid-red fixture. These 12 requests are separate from diagnostic accuracy.
They check basic visual input behavior without changing or selecting any primary
classification cases. The 4B controls run after restoration because its primary
worker had already exited. `experiments.json` records this addition and hashes.
Two negative controls per model were then added under a separate frozen file:
a blue image with red first in the color enum, and a nonmedical red image with
ultrasound first in the modality enum. This checks first-choice/default-answer
behavior. Total controls: 20; total requests including classification: 1,076.
The older models run those two negative controls after restoration.

Two further post hoc probes run only on 26B-A4B, which was still active when
the low classification scores were reviewed. They reuse the two preselected
ultrasound sanity images, with the primary prompt and sampling unchanged and
only `response_format` removed. They explore constrained-decoding behavior and
are excluded from all primary scores and visual-control accuracy. These are
two paired examples, not an unconstrained benchmark or evidence about every
model. Including them gives 1,078 planned requests. Their protocol and timestamp
are recorded in `experiments.json`; outputs use `26b-unconstrained.jsonl`.

All requests use temperature 0, top-p 1, top-k 0, repetition penalty 1, seed 42,
and `48 × image_count + 32` output tokens. MedGemma 2 thinking is disabled. The
response schema contains only `imageId` and `classification` for each image.
All allowed classification values are explicitly defined in the prompt.

| Model | Precision | Engine configuration |
|---|---|---|
| Current MedGemma 4B | BF16 | Existing deployed vLLM configuration, n-gram 8 |
| Current MedGemma 27B | NVFP4 | Existing deployed vLLM configuration, n-gram 8 |
| MedGemma 2 E4B | BF16 | vLLM 0.28.0, n-gram 8, 4 GiB KV cache |
| MedGemma 2 26B-A4B | BF16 | vLLM 0.28.0, default runner, 4 GiB KV cache |

This compares actual deployable configurations, not equal-precision architectures.
Candidate revisions are pinned in `run_study.py`; weights were downloaded and
verified in the prior MedGemma 2 study. Both candidates already configure 1120
visual tokens per image. All engines use context 16,384, at most two sequences,
2,048 batched tokens and six images. Requests run one at a time.

`analyze.py` scores against dataset labels without an LLM judge. Invalid JSON,
schema violations, incorrect/repeated image IDs, incomplete responses, HTTP
failures and abstentions are retained as errors in the denominator. Abstentions
and protocol errors are also counted separately. Multi-image items retain their
source image identities; consistency with single-image and reverse-order answers
is measured separately from correctness.

Primary metrics are class accuracy and balanced class accuracy on all 252 lesion
images. Balanced accuracy averages benign-class and malignant-class recall.
Each class recall has a Wilson interval. Paired comparisons report corrected and
regressed case counts, exact McNemar p-values and 10,000 paired, class-stratified
bootstrap replicates with seed 42. A constant benign prediction would score
61.1% ordinary lesion accuracy and 50% balanced accuracy on this class mix.

Latency is wall-clock streaming completion time and time to first content token;
token counts are recorded. RAM measurements are host-level available-memory
changes, not a claim about a process's exclusive memory allocation.

## Runtime safeguards

Only one model runs at a time. An 8 GiB available-memory guard applies before
requests and during startup. The managed stack is restored in `finally`, and
temporary candidate containers are removed. A new bounded 24-hour memory observer
starts after restoration. The briefly restarted observer from the interrupted
pilot is stopped and preserved as `idle-before.jsonl`. The earlier approximately
10-hour idle segment remains in the pilot directory.

`run_post_restore.py` executes the final seven sanity requests for the older models, verifies the
restored containers/API/profile hashes, then restarts the bounded observer under
a new unique filename so its full 24 hours begin after those last requests.
The initial short observation is preserved separately.

Authentication, private API bindings, model catalogs and profiles are preserved.
The run records before/after profile checksums, container states and kernel OOM
counters. Final verification in `final-readiness.json` confirms:

- All four working engines are healthy and the inference backend is running.
- `doglyad-inference.service` is active and enabled; the private API returns the
  expected HTTP 401 without authentication.
- Working profile and server configuration hashes are unchanged. Temporary
  ultrasound candidate containers are removed.
- Kernel OOM count remains zero. All five working containers have zero restarts
  and `OOMKilled=false`.
- Available RAM is 18.47 GiB and used swap is approximately 0.31 GiB at verification.
- The final 24-hour observer is alive after SSH disconnection and has two samples
  one minute apart. Its output is
  `/opt/doglyad/inference/diagnostics/memory-20261207-after-ultrasound-classification-verified-24h.jsonl`.
  The first samples are preserved in `post-restore-observation-snapshot.jsonl`.

The 24-hour observation has started; it has not completed. It is not evidence of
multi-day memory stability. `post-restore.json` records final controls and restoration,
and `completion.json` inventories response counts and evidence checksums.
Four scoring tests, Ruff, Python compilation and the architecture check passed.
`verification.json` and `executed-source-hashes.json` retain their exact scope.

## Limits

This is a retrospective image-only test on one public breast dataset. Training
overlap is unknown. A single selected frame is not a full ultrasound examination;
history, additional views or other modalities may be needed. The test does not
validate other organs, clinical deployment, Russian report generation or the full
authenticated application workflow. It does not evaluate descriptor recognition
or segmentation. The pilot's localization/descriptor results must not be used to
fill those gaps.
Requests are serial, with short classification outputs. This does not establish
memory safety for two simultaneous maximum-context reports or multi-day uptime.

## Reproduction

Use a new directory for a new run. Historical responses must not be overwritten.
`prepare.py` derives the frozen classification requests from the preserved dataset
manifest and preselected image groups. `benchmark.py` performs streaming requests;
`runtime.py` and `run_study.py` own isolation and restoration.
`start_after_pilot.py` waits for the interrupted pilot to restore the stack before
starting this run. Raw responses, per-second memory and runtime evidence are saved
beside these scripts. Original dataset files remain in the ignored cache
`build/evaluation/ultrasound/breast-v1/` and on DGX.

To recalculate recorded results from the repository root:

```bash
.venv311/bin/python evaluation/inference/dgx-spark-2026-12-07-ultrasound-classification/analyze.py
```

The scoring checks cover error/abstention denominators, image identity, incomplete
generation, paired statistics and visual-control transport failures. Basic visual
controls are scored separately under `summary.json.visualControls`.
Model-card reference:
[Google MedGemma 2 best practices](https://huggingface.co/google/medgemma-2-E4B-it#best-practices).
