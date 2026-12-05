from __future__ import annotations

from pydantic import BaseModel

from app.model.non_blank_string import NonBlankString
from app.model.subscription_tier import SubscriptionTier
from app.model.ultrasound.ultrasound_examination_neural_model_accessibility import (
    UltrasoundExaminationNeuralModelAccessibility,
)


class UltrasoundExaminationNeuralModelResponse(BaseModel):
    """Client response with the description resolved for one language."""

    id: NonBlankString
    title: NonBlankString
    format: NonBlankString
    entitlement: SubscriptionTier
    accessibility: UltrasoundExaminationNeuralModelAccessibility
    contextLength: int
    description: NonBlankString
