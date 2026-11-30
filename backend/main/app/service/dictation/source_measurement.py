from __future__ import annotations

from app.model.ultrasound.ultrasound_voice_field_id import UltrasoundVoiceFieldId
from app.model.ultrasound.ultrasound_voice_source_localization import UltrasoundVoiceSourceLocalization
from app.service.dictation.labeled_measurement import labeled_measurement


def source_measurement(
    evidence: str,
    field: UltrasoundVoiceFieldId,
    *,
    localization: UltrasoundVoiceSourceLocalization,
) -> float | None:
    """Require a patient-height/weight cue and verify its own number and unit."""
    section = labeled_measurement(
        evidence,
        field,
        localization=localization,
    )
    return section[0] if section is not None else None
