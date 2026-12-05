from __future__ import annotations

from pydantic import BaseModel, ConfigDict, Field

from app.model.non_blank_string import NonBlankString
from app.model.subscription_tier import SubscriptionTier


class BillingTierResponse(BaseModel):
    model_config = ConfigDict(
        extra="forbid",
        frozen=True,
        str_strip_whitespace=True,
    )

    id: SubscriptionTier
    title: NonBlankString
    features: list[NonBlankString] = Field(
        min_length=1,
    )
