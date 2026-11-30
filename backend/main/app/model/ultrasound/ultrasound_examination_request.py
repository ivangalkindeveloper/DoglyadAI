from __future__ import annotations

from pydantic import BaseModel, field_validator

from app.model.settings_ai import SettingsAI
from app.model.ultrasound.ultrasound_examination_data import UltrasoundExaminationData


class UltrasoundExaminationRequest(BaseModel):
    settingsAI: SettingsAI
    examinationData: UltrasoundExaminationData
    template: str | None = None
    isRecommendationsIncluded: bool = True
    isPhotoRemarks: bool = True
    isDescriptionRemarks: bool = True

    @field_validator(
        "template",
    )
    @classmethod
    def normalize_optional_template(
        cls,
        value: str | None,
    ) -> str | None:
        if value is None:
            return None
        return value.strip() or None
