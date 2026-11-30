from __future__ import annotations

from pydantic import BaseModel, ConfigDict, Field

from app.model.ultrasound.ultrasound_examination_photo_remark_point import UltrasoundExaminationPhotoRemarkPoint
from app.model.ultrasound.ultrasound_examination_report import UltrasoundExaminationReport


class MockReportFixture(BaseModel):
    model_config = ConfigDict(
        extra="forbid",
    )

    report: UltrasoundExaminationReport
    photoRemarkPoints: list[UltrasoundExaminationPhotoRemarkPoint] = Field(
        min_length=1,
    )
