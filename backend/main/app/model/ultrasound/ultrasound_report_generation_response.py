from __future__ import annotations

from datetime import datetime
from uuid import UUID

from pydantic import BaseModel, ConfigDict

from app.model.non_blank_string import NonBlankString
from app.model.ultrasound.ultrasound_examination_model_report_response import UltrasoundExaminationModelReportResponse
from app.model.ultrasound.ultrasound_report_generation_status import UltrasoundReportGenerationStatus
from app.model.ultrasound.ultrasound_report_preview_response import UltrasoundReportPreviewResponse


class UltrasoundReportGenerationResponse(BaseModel):
    model_config = ConfigDict(
        extra="forbid",
    )
    modelId: NonBlankString
    generationId: UUID
    status: UltrasoundReportGenerationStatus
    sequence: int
    expiresAt: datetime
    partialReport: UltrasoundReportPreviewResponse
    report: UltrasoundExaminationModelReportResponse | None = None
    errorCode: NonBlankString | None = None
