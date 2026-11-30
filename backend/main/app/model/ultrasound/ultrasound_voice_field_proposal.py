from __future__ import annotations

from pydantic import BaseModel, ConfigDict, field_validator

from app.model.non_blank_string import NonBlankString
from app.model.ultrasound.ultrasound_voice_field_accuracy import UltrasoundVoiceFieldAccuracy
from app.model.ultrasound.ultrasound_voice_field_id import UltrasoundVoiceFieldId


class UltrasoundVoiceFieldProposal(BaseModel):
    model_config = ConfigDict(
        extra="forbid",
    )

    fieldId: UltrasoundVoiceFieldId
    value: NonBlankString | float
    evidence: NonBlankString
    accuracy: UltrasoundVoiceFieldAccuracy

    @field_validator(
        "value",
        mode="before",
    )
    @classmethod
    def reject_boolean_value(
        cls,
        value: object,
    ) -> object:
        if isinstance(
            value,
            bool,
        ):
            raise ValueError(
                "A field value must be a string or number",
            )
        return value
