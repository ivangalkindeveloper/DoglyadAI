from __future__ import annotations

from typing import Literal

from pydantic import BaseModel, ConfigDict, Field, field_validator

from app.model.ultrasound.ultrasound_voice_field_accuracy import UltrasoundVoiceFieldAccuracy
from app.model.ultrasound.ultrasound_voice_field_id import UltrasoundVoiceFieldId


class UltrasoundVoiceNumericFieldGeneration(BaseModel):
    model_config = ConfigDict(
        extra="forbid",
    )

    field_id: Literal[UltrasoundVoiceFieldId.PATIENT_HEIGHT_CM, UltrasoundVoiceFieldId.PATIENT_WEIGHT_KG]
    value: float
    evidence: str = Field(
        min_length=1,
    )
    accuracy: UltrasoundVoiceFieldAccuracy

    @field_validator(
        "value",
        mode="before",
    )
    @classmethod
    def require_json_number(
        cls,
        value: object,
    ) -> object:
        if isinstance(
            value,
            bool,
        ) or not isinstance(
            value,
            (int, float),
        ):
            raise ValueError(
                "A measurement must be a JSON number",
            )
        return value
