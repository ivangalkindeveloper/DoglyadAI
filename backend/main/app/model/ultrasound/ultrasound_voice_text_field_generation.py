from __future__ import annotations

from typing import Literal

from pydantic import BaseModel, ConfigDict, Field

from app.model.ultrasound.ultrasound_voice_field_accuracy import UltrasoundVoiceFieldAccuracy
from app.model.ultrasound.ultrasound_voice_field_id import UltrasoundVoiceFieldId


class UltrasoundVoiceTextFieldGeneration(BaseModel):
    model_config = ConfigDict(
        extra="forbid",
    )

    field_id: Literal[
        UltrasoundVoiceFieldId.EXAMINATION_NUMBER,
        UltrasoundVoiceFieldId.PATIENT_NAME,
        UltrasoundVoiceFieldId.PATIENT_COMPLAINTS,
        UltrasoundVoiceFieldId.EXAMINATION_DESCRIPTION,
    ]
    value: str
    evidence: str = Field(
        min_length=1,
    )
    accuracy: UltrasoundVoiceFieldAccuracy
