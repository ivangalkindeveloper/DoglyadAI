from __future__ import annotations

import re

from app.model.ultrasound.ultrasound_voice_source_localization import UltrasoundVoiceSourceLocalization


def examination_number_markers(
    transcript: str,
    *,
    localization: UltrasoundVoiceSourceLocalization,
) -> list[re.Match[str]]:
    return list(
        localization.pattern(
            "numberLabel",
        ).finditer(
            transcript,
        ),
    )
