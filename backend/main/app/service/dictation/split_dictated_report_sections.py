from __future__ import annotations

import re

from app.model.ultrasound.ultrasound_dictated_report_sections import UltrasoundDictatedReportSections


def split_dictated_report_sections(
    text: str,
    *,
    conclusion_pattern: str,
) -> UltrasoundDictatedReportSections:
    """Separate one explicit heading; preserve ambiguous or repeated sections intact."""
    markers = list(
        re.finditer(
            conclusion_pattern,
            text,
            re.IGNORECASE,
        ),
    )
    if (
        len(
            markers,
        )
        != 1
    ):
        return UltrasoundDictatedReportSections(
            description=text,
        )
    marker = markers[0]
    conclusion = text[marker.end() :].strip()
    if not conclusion:
        return UltrasoundDictatedReportSections(
            description=text,
        )
    return UltrasoundDictatedReportSections(
        description=text[: marker.start()].strip(),
        conclusion=conclusion,
    )
