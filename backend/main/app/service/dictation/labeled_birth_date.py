from __future__ import annotations

import re

from app.model.ultrasound.ultrasound_voice_source_localization import UltrasoundVoiceSourceLocalization
from app.service.dictation.source_birth_date import source_birth_date


def labeled_birth_date(
    transcript: str,
    *,
    localization: UltrasoundVoiceSourceLocalization,
) -> tuple[str, str] | None:
    """Recover a missed date only when exactly one explicit birth cue exists."""
    labels = list(
        localization.pattern(
            "birthLabel",
        ).finditer(
            transcript,
        ),
    )
    if (
        len(
            labels,
        )
        != 1
    ):
        return None
    marker = labels[0]
    tail = re.split(
        r";|\.(?=\s|$)|\n",
        transcript[marker.end() :],
        maxsplit=1,
    )[0]
    value = source_birth_date(
        tail,
        localization=localization,
    )
    return (value, transcript[marker.start() : marker.end()] + tail) if value is not None else None
