from __future__ import annotations

from app.model.ultrasound.ultrasound_voice_source_localization import UltrasoundVoiceSourceLocalization


def has_birth_date_cue(
    transcript: str,
    evidence: str,
    *,
    localization: UltrasoundVoiceSourceLocalization,
) -> bool:
    if localization.pattern(
        "birthLabel",
    ).search(
        evidence,
    ) or localization.pattern(
        "birthTrailingLabel",
    ).search(
        evidence,
    ):
        return True
    start = transcript.casefold().find(
        evidence.casefold(),
    )
    labels = list(
        localization.pattern(
            "birthLabel",
        ).finditer(
            transcript[:start],
        ),
    )
    return bool(
        labels,
    ) and not transcript[labels[-1].end() : start].strip(
        " \t\n:",
    )
