from __future__ import annotations

from typing import Literal

from pydantic import BaseModel, ConfigDict, Field

from app.model.ultrasound.ultrasound_voice_field_accuracy import UltrasoundVoiceFieldAccuracy
from app.model.ultrasound.ultrasound_voice_field_id import UltrasoundVoiceFieldId


class UltrasoundVoiceReadinessFieldGeneration(BaseModel):
    model_config = ConfigDict(
        extra="forbid",
    )
    field_id: Literal[UltrasoundVoiceFieldId.IS_PATIENT_PREPARED_FOR_EXAMINATION]
    value: Literal["true", "false"]
    evidence: str = Field(
        min_length=1,
    )
    accuracy: UltrasoundVoiceFieldAccuracy
