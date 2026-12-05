from __future__ import annotations

from pydantic import BaseModel, ConfigDict

from app.model.non_blank_string import NonBlankString
from app.model.subscription_tier import SubscriptionTier
from app.model.ultrasound.ultrasound_examination_neural_model_accessibility import (
    UltrasoundExaminationNeuralModelAccessibility,
)


class UltrasoundExaminationNeuralModel(BaseModel):
    """Neural model stored in the backend configuration and used for selection."""

    model_config = ConfigDict(
        extra="forbid",
    )

    id: NonBlankString
    title: NonBlankString
    format: NonBlankString
    entitlement: SubscriptionTier
    accessibility: UltrasoundExaminationNeuralModelAccessibility
    contextLength: int
    descriptionLocaleKey: NonBlankString
