from __future__ import annotations

from datetime import datetime

from pydantic import BaseModel, ConfigDict, Field

from app.model.non_blank_string import NonBlankString
from app.model.subscription_tier import SubscriptionTier


class BillingStatusResponse(BaseModel):
    model_config = ConfigDict(
        extra="forbid",
        frozen=True,
        str_strip_whitespace=True,
    )

    type: SubscriptionTier
    source: str | None = None
    planId: NonBlankString
    expiresAt: datetime | None = None
    isAutoRenewing: bool = False
    recoveryKey: NonBlankString | None = None
    availableCountPerDay: int = Field(
        ge=0,
    )
