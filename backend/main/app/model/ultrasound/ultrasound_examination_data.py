from __future__ import annotations

from datetime import datetime
from typing import Literal

from pydantic import BaseModel, Field, field_validator

from app.model.ultrasound.ultrasound_examination_scan_photo import UltrasoundExaminationScanPhoto


class UltrasoundExaminationData(BaseModel):
    ultrasoundExaminationTypeId: str
    photos: list[UltrasoundExaminationScanPhoto]
    examinationNumber: str
    patientName: str
    patientGender: Literal["male", "female"]
    patientDateOfBirth: datetime
    patientHeight: float | None = Field(
        default=None,
        gt=0,
        allow_inf_nan=False,
        strict=True,
    )
    patientWeight: float | None = Field(
        default=None,
        gt=0,
        allow_inf_nan=False,
        strict=True,
    )
    patientComplaints: str | None = None
    examinationDescription: str
    isPatientPreparedForExamination: bool
    isPatientConsent: bool

    @field_validator(
        "photos",
    )
    @classmethod
    def reject_duplicate_photo_ids(
        cls,
        value: list[UltrasoundExaminationScanPhoto],
    ) -> list[UltrasoundExaminationScanPhoto]:
        if len(
            {photo.id for photo in value},
        ) != len(
            value,
        ):
            raise ValueError(
                "Photo IDs must be unique",
            )
        return value

    @field_validator(
        "patientComplaints",
    )
    @classmethod
    def normalize_optional_complaints(
        cls,
        value: str | None,
    ) -> str | None:
        if value is None:
            return None
        return value.strip() or None
