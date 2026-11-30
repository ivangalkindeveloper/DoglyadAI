from __future__ import annotations

from pydantic import BaseModel, ConfigDict

from app.model.ultrasound.ultrasound_voice_field_proposal import UltrasoundVoiceFieldProposal


class UltrasoundVoiceFormParseResponse(BaseModel):
    model_config = ConfigDict(
        extra="forbid",
    )

    proposals: list[UltrasoundVoiceFieldProposal]
