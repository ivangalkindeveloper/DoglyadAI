from __future__ import annotations

from pydantic import BaseModel, ConfigDict, Field

from app.model.non_blank_string import NonBlankString
from app.model.ultrasound.ultrasound_examination_type import UltrasoundExaminationType


class UltrasoundExaminationTypeGroup(BaseModel):
    model_config = ConfigDict(
        extra="forbid",
    )

    id: NonBlankString
    titleLocaleKey: NonBlankString
    examinationTypes: list[UltrasoundExaminationType] = Field(
        min_length=1,
    )
