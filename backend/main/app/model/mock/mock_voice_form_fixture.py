from __future__ import annotations

from pydantic import BaseModel, ConfigDict, Field

from app.model.ultrasound.ultrasound_voice_form_generation import UltrasoundVoiceFormGeneration


class MockVoiceFormFixture(BaseModel):
    model_config = ConfigDict(
        extra="forbid",
    )

    transcript: str = Field(
        min_length=1,
    )
    generation: UltrasoundVoiceFormGeneration
