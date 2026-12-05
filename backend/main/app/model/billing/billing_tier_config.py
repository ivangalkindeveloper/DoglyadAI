from __future__ import annotations

from pydantic import BaseModel, ConfigDict, Field

from app.model.billing.billing_product_config import BillingProductConfig
from app.model.non_blank_string import NonBlankString
from app.model.subscription_tier import SubscriptionTier


class BillingTierConfig(BaseModel):
    model_config = ConfigDict(
        extra="forbid",
        frozen=True,
        str_strip_whitespace=True,
    )

    id: SubscriptionTier
    titleLocaleKey: NonBlankString
    featureLocaleKeys: list[NonBlankString] = Field(
        min_length=1,
    )
    products: list[BillingProductConfig]
