from __future__ import annotations

from uuid import UUID

from pydantic import BaseModel, ConfigDict, Field

from app.model.ultrasound.ultrasound_examination_photo_remark_point import UltrasoundExaminationPhotoRemarkPoint


class UltrasoundExaminationPhotoRemarks(BaseModel):
    model_config = ConfigDict(
        extra="forbid",
    )

    photoId: UUID
    points: list[UltrasoundExaminationPhotoRemarkPoint] = Field(
        min_length=1,
    )
