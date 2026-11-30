from __future__ import annotations

import re

from app.model.ultrasound.ultrasound_voice_source_localization import UltrasoundVoiceSourceLocalization
from app.service.dictation.has_examination_identifier_evidence import has_examination_identifier_evidence


def has_examination_number_evidence(
    transcript: str,
    evidence: str,
    value: str,
    *,
    localization: UltrasoundVoiceSourceLocalization,
) -> bool:
    labels_in_quote = list(
        localization.pattern(
            "numberLabel",
        ).finditer(
            evidence,
        ),
    )
    if labels_in_quote:
        return len(
            labels_in_quote,
        ) == 1 and has_examination_identifier_evidence(
            evidence[labels_in_quote[0].end() :],
            value,
            localization=localization,
        )
    occurrence = re.search(
        re.escape(
            evidence,
        ),
        transcript,
        re.IGNORECASE,
    )
    if occurrence is None:
        return False
    prefix = transcript[: occurrence.start()]
    labels = list(
        localization.pattern(
            "numberLabel",
        ).finditer(
            prefix,
        ),
    )
    if not labels:
        return False
    return not prefix[labels[-1].end() :].strip(
        " \t\n:#№.",
    ) and has_examination_identifier_evidence(
        evidence,
        value,
        localization=localization,
    )
