from __future__ import annotations

from itertools import combinations
from typing import Self

from pydantic import BaseModel, ConfigDict, model_validator

from app.model.service_availability_rule import CountryCode, ServiceAvailabilityRule


class ServiceAvailabilityConfig(BaseModel):
    model_config = ConfigDict(
        extra="forbid",
        frozen=True,
    )

    defaultAllowedCountryCodes: frozenset[CountryCode] | None
    overrides: tuple[ServiceAvailabilityRule, ...]

    @model_validator(
        mode="after",
    )
    def validate_rules(
        self,
    ) -> Self:
        for first, second in combinations(
            self.overrides,
            2,
        ):
            if first.matches(
                second.platform,
                second.lower,
            ) or second.matches(
                first.platform,
                first.lower,
            ):
                raise ValueError(
                    "Overlapping service availability rules",
                )
        return self
