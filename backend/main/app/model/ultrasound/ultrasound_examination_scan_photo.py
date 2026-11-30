from __future__ import annotations

from uuid import UUID

from pydantic import BaseModel


class UltrasoundExaminationScanPhoto(BaseModel):
    id: UUID
    data: str
