from __future__ import annotations

from uuid import UUID

from pydantic import BaseModel, ConfigDict

from app.model.ultrasound.ultrasound_examination_request import UltrasoundExaminationRequest


class UltrasoundReportGenerationRequest(BaseModel):
    model_config = ConfigDict(
        extra="forbid",
    )
    requestId: UUID
    examination: UltrasoundExaminationRequest
    replacesGenerationId: UUID | None = None
