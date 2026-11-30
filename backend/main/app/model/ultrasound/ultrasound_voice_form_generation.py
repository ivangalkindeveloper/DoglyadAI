from __future__ import annotations

import json

from pydantic import Field, RootModel

from app.model.ultrasound.ultrasound_voice_birth_date_field_generation import UltrasoundVoiceBirthDateFieldGeneration
from app.model.ultrasound.ultrasound_voice_gender_field_generation import UltrasoundVoiceGenderFieldGeneration
from app.model.ultrasound.ultrasound_voice_numeric_field_generation import UltrasoundVoiceNumericFieldGeneration
from app.model.ultrasound.ultrasound_voice_readiness_field_generation import UltrasoundVoiceReadinessFieldGeneration
from app.model.ultrasound.ultrasound_voice_text_field_generation import UltrasoundVoiceTextFieldGeneration


class UltrasoundVoiceFormGeneration(
    RootModel[
        list[
            UltrasoundVoiceTextFieldGeneration
            | UltrasoundVoiceNumericFieldGeneration
            | UltrasoundVoiceGenderFieldGeneration
            | UltrasoundVoiceBirthDateFieldGeneration
            | UltrasoundVoiceReadinessFieldGeneration
        ]
    ]
):
    root: list[
        UltrasoundVoiceTextFieldGeneration
        | UltrasoundVoiceNumericFieldGeneration
        | UltrasoundVoiceGenderFieldGeneration
        | UltrasoundVoiceBirthDateFieldGeneration
        | UltrasoundVoiceReadinessFieldGeneration
    ] = Field(
        max_length=9,
    )

    @classmethod
    def structured_output(
        cls,
    ) -> str:
        return json.dumps(
            cls.model_json_schema(),
            ensure_ascii=False,
            separators=(",", ":"),
        )
