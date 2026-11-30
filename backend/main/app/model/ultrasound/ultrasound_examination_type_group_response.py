from __future__ import annotations

from pydantic import BaseModel, Field

from app.model.non_blank_string import NonBlankString
from app.model.ultrasound.ultrasound_examination_type_response import UltrasoundExaminationTypeResponse


class UltrasoundExaminationTypeGroupResponse(BaseModel):
    id: NonBlankString
    title: NonBlankString
    examinationTypes: list[UltrasoundExaminationTypeResponse] = Field(
        min_length=1,
    )
