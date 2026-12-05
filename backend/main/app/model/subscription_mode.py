from __future__ import annotations

from typing import Self

from pydantic import BaseModel, ConfigDict, model_validator

from app.model.subscription_mode_type import SubscriptionModeType
from app.model.subscription_tier import SubscriptionTier


class SubscriptionMode(BaseModel):
    model_config = ConfigDict(
        frozen=True,
        extra="forbid",
    )

    type: SubscriptionModeType
    tier: SubscriptionTier | None = None

    @property
    def is_full_access(
        self,
    ) -> bool:
        return self.type is SubscriptionModeType.FULL_ACCESS

    @model_validator(
        mode="after",
    )
    def validate_tier(
        self,
    ) -> Self:
        expected_tier = SubscriptionTier.PRO if self.is_full_access else None
        if self.tier is not expected_tier:
            raise ValueError(
                "Only fullAccess requires the full feature tier",
            )
        return self
