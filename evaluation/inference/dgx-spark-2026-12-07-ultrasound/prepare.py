"""Freeze a real ultrasound comparison using BrEaST images and independent labels."""

from __future__ import annotations

import hashlib
import io
import json
import re
import xml.etree.ElementTree as ET
import zipfile
from collections import Counter
from pathlib import Path
from typing import Any

import numpy as np
from PIL import Image

ROOT = Path(__file__).resolve().parent
CACHE = ROOT.parents[2] / "build/evaluation/ultrasound/breast-v1"
FIELDS = {
    "classification": ["normal", "benign", "malignant", "uncertain"],
    "shape": ["oval", "round", "irregular", "not_applicable", "uncertain"],
    "margin": ["circumscribed", "not_circumscribed", "not_applicable", "uncertain"],
    "echogenicity": [
        "anechoic",
        "hypoechoic",
        "isoechoic",
        "hyperechoic",
        "heterogeneous",
        "complex_cystic_solid",
        "not_applicable",
        "uncertain",
    ],
    "posteriorFeatures": [
        "none",
        "enhancement",
        "shadowing",
        "combined",
        "not_applicable",
        "uncertain",
    ],
}


def _sha(data: bytes) -> str:
    return hashlib.sha256(data).hexdigest()


def _table(data: bytes) -> list[dict[str, str]]:
    namespace = {"s": "http://schemas.openxmlformats.org/spreadsheetml/2006/main"}
    with zipfile.ZipFile(io.BytesIO(data)) as archive:
        strings = [
            "".join(node.itertext())
            for node in ET.fromstring(archive.read("xl/sharedStrings.xml")).findall(
                "s:si", namespace
            )
        ]
        rows = ET.fromstring(archive.read("xl/worksheets/sheet1.xml")).findall(
            "s:sheetData/s:row", namespace
        )
        values = []
        for row in rows:
            cells = {}
            for cell in row.findall("s:c", namespace):
                value = cell.find("s:v", namespace)
                text = value.text if value is not None else ""
                cells[re.sub(r"\d", "", cell.attrib["r"])] = (
                    strings[int(text)] if cell.attrib.get("t") == "s" else text
                )
            values.append(cells)
    return [
        {name: row.get(column, "") for column, name in values[0].items()}
        for row in values[1:]
        if row.get("A")
    ]


def _expected(row: dict[str, str]) -> dict[str, str]:
    return {
        "classification": row["Classification"],
        "shape": row["Shape"].replace(" ", "_"),
        "margin": "not_circumscribed"
        if row["Margin"].startswith("not circumscribed")
        else row["Margin"].replace(" ", "_"),
        "echogenicity": row["Echogenicity"]
        .replace("complex cystic/solid", "complex_cystic_solid")
        .replace(" ", "_"),
        "posteriorFeatures": row["Posterior_features"].replace("no", "none")
        if row["Posterior_features"] == "no"
        else row["Posterior_features"].replace(" ", "_"),
    }


def _case(identifier: str, rows: list[dict[str, str]], kind: str) -> dict[str, Any]:
    count = len(rows)
    properties: dict[str, Any] = {
        "imageId": {"type": "string", "enum": [f"image-{i + 1}" for i in range(count)]}
    }
    properties.update(
        {name: {"type": "string", "enum": choices} for name, choices in FIELDS.items()}
    )
    properties["lesionPoint"] = {
        "anyOf": [
            {"type": "null"},
            {
                "type": "object",
                "properties": {
                    axis: {"type": "number", "minimum": 0, "maximum": 1}
                    for axis in ("x", "y")
                },
                "required": ["x", "y"],
                "additionalProperties": False,
            },
        ]
    }
    schema = {
        "type": "object",
        "properties": {
            "images": {
                "type": "array",
                "minItems": count,
                "maxItems": count,
                "items": {
                    "type": "object",
                    "properties": properties,
                    "required": list(properties),
                    "additionalProperties": False,
                },
            }
        },
        "required": ["images"],
        "additionalProperties": False,
    }
    content: list[dict[str, Any]] = [
        {
            "type": "text",
            "text": (
                f"Evaluate all {count} breast ultrasound images independently, in the supplied order. "
                "This is a research image-reading benchmark. Use only visible image evidence. "
                "For each image return imageId, the most likely image-based classification "
                "(normal, benign or malignant), lesion shape, margin, echogenicity, posteriorFeatures "
                "and one point clearly inside the principal lesion. Use uncertain when the image "
                "does not allow a judgment. A classification is an image-based estimate, not a biopsy result. "
                "Normal means no focal lesion is visible; use not_applicable for its lesion descriptors "
                "and null for lesionPoint. Otherwise give x and y normalized to the whole image "
                "width and height, with (0,0) at top left and (1,1) at bottom right. "
                "If localization is uncertain, use null. Do not infer patient history or pathology. "
                "Return exactly one JSON images entry per supplied image, preserving each imageId."
            ),
        }
    ]
    for index, row in enumerate(rows):
        content.extend(
            [
                {"type": "text", "text": f"imageId: image-{index + 1}"},
                {
                    "type": "image_url",
                    "image_url": {"url": "file:images/" + row["Image_filename"]},
                },
            ]
        )
    return {
        "id": identifier,
        "kind": kind,
        "sourceCaseIds": [int(row["CaseID"]) for row in rows],
        "payload": {
            "messages": [{"role": "user", "content": content}],
            "response_format": {
                "type": "json_schema",
                "json_schema": {"name": "ultrasound_observations", "schema": schema},
            },
            "temperature": 0,
            "top_p": 1,
            "top_k": 0,
            "repetition_penalty": 1,
            "seed": 42,
            "max_tokens": 256 * count + 128,
        },
    }


def main() -> int:
    with zipfile.ZipFile(CACHE / "mirror.zip") as archive:
        metadata_name = next(
            name for name in archive.namelist() if name.endswith(".xlsx")
        )
        metadata = archive.read(metadata_name)
        rows = _table(metadata)
        assert len(rows) == 256
        author = {
            int(row["CaseID"]): row
            for row in json.loads((CACHE / "author-annotations.json").read_text())
        }
        audited_fields = [
            "Image_filename",
            "Classification",
            "Shape",
            "Margin",
            "Echogenicity",
            "Posterior_features",
            "BIRADS",
        ]
        differences = []
        literal_differences: Counter[str] = Counter()
        for row in rows:
            for field in audited_fields:
                original = row[field]
                reference = author[int(row["CaseID"])][field]
                if original != reference:
                    literal_differences[field] += 1
                if field == "Image_filename":
                    original, reference = Path(original).stem, Path(reference).stem
                if field == "Margin":
                    original, reference = (
                        re.sub(r"\s*&\s*", "&", original),
                        re.sub(r"\s*&\s*", "&", reference),
                    )
                if original != reference:
                    differences.append(
                        {
                            "case": row["CaseID"],
                            "field": field,
                            "xlsx": row[field],
                            "authorViewer": author[int(row["CaseID"])][field],
                        }
                    )
        assert not differences, (
            f"Unresolved author annotation differences: {len(differences)}"
        )
        images = CACHE / "images"
        masks = CACHE / "masks"
        images.mkdir(exist_ok=True)
        masks.mkdir(exist_ok=True)
        file_map = {
            Path(name).name: name
            for name in archive.namelist()
            if name.endswith(".png")
        }
        manifest = []
        for row in rows:
            data = archive.read(file_map[row["Image_filename"]])
            path = images / row["Image_filename"]
            path.write_bytes(data)
            image = Image.open(io.BytesIO(data))
            union = np.zeros((image.height, image.width), dtype=bool)
            mask_names = re.findall(
                r"case\d+[^\s,;&]*\.png", row["Mask_tumor_filename"]
            )
            mask_files = []
            for name in mask_names:
                mask_data = archive.read(file_map[name])
                (masks / name).write_bytes(mask_data)
                mask = np.array(Image.open(io.BytesIO(mask_data)).convert("L")) > 0
                assert mask.shape == union.shape
                union |= mask
                mask_files.append({"path": "masks/" + name, "sha256": _sha(mask_data)})
            assert bool(union.any()) == (row["Classification"] != "normal")
            expected = _expected(row)
            assert all(value in FIELDS[name] for name, value in expected.items())
            manifest.append(
                {
                    "caseId": int(row["CaseID"]),
                    "image": "images/" + path.name,
                    "sha256": _sha(data),
                    "width": image.width,
                    "height": image.height,
                    "masks": mask_files,
                    "expected": expected,
                    "birads": row["BIRADS"],
                    "verification": row["Verification"],
                    "maskAreaFraction": float(union.mean()),
                    "isImageCenterInMask": bool(
                        union[image.height // 2, image.width // 2]
                    ),
                }
            )
    assert len({row["sha256"] for row in manifest}) == 256
    cases = [_case(f"single-{int(row['CaseID']):03d}", [row], "single") for row in rows]
    groups = {
        label: sorted(
            [row for row in rows if row["Classification"] == label],
            key=lambda row: _sha(
                ("doglyad-ultrasound-20261207:" + row["CaseID"]).encode()
            ),
        )
        for label in ["benign", "malignant"]
    }
    for group_index in range(2):
        selected = [
            groups[label][i]
            for i in range(3 * group_index, 3 * group_index + 3)
            for label in groups
        ]
        for count in (2, 6):
            for order, group in [
                ("forward", selected[:count]),
                ("reverse", list(reversed(selected[:count]))),
            ]:
                cases.append(
                    _case(f"multi-{count}-{group_index + 1}-{order}", group, "multi")
                )
    (ROOT / "cases.json").write_text(
        json.dumps(cases, ensure_ascii=False, indent=2) + "\n"
    )
    (ROOT / "dataset.json").write_text(json.dumps(manifest, indent=2) + "\n")
    source = {
        "name": "BrEaST / Breast-Lesions-USG",
        "version": "Dec-15-2023",
        "license": "CC BY 4.0",
        "doi": "https://doi.org/10.7937/9WKK-Q141",
        "paper": "https://doi.org/10.1038/s41597-024-02984-z",
        "authors": "Pawlowska, Cwierz-Pienkowska, Domalik, Jagus, Kasprzak, Matkowski, Fura, Nowicki, Zolek (2024)",
        "primary": "https://www.cancerimagingarchive.net/collection/breast-lesions-usg/",
        "mirror": "https://www.kaggle.com/datasets/rabeasaleh2/breast-lesions-usg/versions/1",
        "download": "https://www.kaggle.com/api/v1/datasets/download/rabeasaleh2/breast-lesions-usg",
        "archiveSha256": _sha((CACHE / "mirror.zip").read_bytes()),
        "clinicalTableSha256": _sha(metadata),
        "authorViewer": "https://best.ippt.pan.pl/datasets/breast/",
        "authorScript": "https://best.ippt.pan.pl/datasets/breast/js/app.ef09a84b.js",
        "authorScriptSha256": _sha((CACHE / "viewer.js").read_bytes()),
        "authorComparison": {
            "caseCount": 256,
            "fields": audited_fields,
            "differences": differences,
            "literalDifferenceCounts": dict(literal_differences),
            "normalization": "Compare filename stems because viewer uses JPEG for some cases; normalize spaces around ampersands in margin labels. Classification and other evaluated descriptors compared verbatim. This is a label comparison, not a byte identity claim for author images.",
        },
        "classCounts": dict(Counter(row["Classification"] for row in rows)),
        "preprocessing": "Original PNG bytes, no crop, resize, mask overlay or augmentation. Engine-specific image processors remain unchanged.",
        "sampling": "All 256 cases, one image per patient. Multi-image subsets selected by SHA256 of a fixed prefix and original CaseID, stratified 1:1, before inference.",
        "labelSeparation": "Only payload is sent to engines. Ground truth, source IDs, BI-RADS and masks remain outside payload. Image bytes use data URLs with no original filenames.",
        "casesSha256": _sha((ROOT / "cases.json").read_bytes()),
        "datasetSha256": _sha((ROOT / "dataset.json").read_bytes()),
        "caseCount": len(cases),
    }
    (ROOT / "provenance.json").write_text(json.dumps(source, indent=2) + "\n")
    print(
        json.dumps(
            {
                "cases": len(cases),
                "images": len(rows),
                "classCounts": source["classCounts"],
                "authorDifferences": len(differences),
            }
        )
    )
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
