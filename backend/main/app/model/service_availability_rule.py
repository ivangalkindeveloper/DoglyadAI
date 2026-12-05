from __future__ import annotations

from typing import Annotated, Self

from pydantic import BaseModel, BeforeValidator, ConfigDict, Field, PlainSerializer, model_validator

from app.model.app_platform import AppPlatform
from app.model.version import Version

AppVersion = Annotated[
    Version,
    BeforeValidator(
        Version.parse,
        json_schema_input_type=str,
    ),
    PlainSerializer(
        str,
        return_type=str,
    ),
]
CountryCode = Annotated[
    str,
    Field(
        pattern=r"^[A-Z]{2}$",
    ),
]


class ServiceAvailabilityRule(BaseModel):
    model_config = ConfigDict(
        extra="forbid",
        frozen=True,
    )

    platform: AppPlatform
    version: AppVersion | None = None
    versionFrom: AppVersion | None = None
    versionBelow: AppVersion | None = None
    allowedCountryCodes: frozenset[CountryCode] | None

    @property
    def lower(
        self,
    ) -> Version:
        return (
            self.version
            or self.versionFrom
            or Version(
                major=0,
                minor=0,
                patch=0,
            )
        )

    @model_validator(
        mode="after",
    )
    def validate_interval(
        self,
    ) -> Self:
        if self.version is not None and (self.versionFrom is not None or self.versionBelow is not None):
            raise ValueError(
                "Specify an exact version or a range",
            )
        if self.versionBelow is not None and self.lower >= self.versionBelow:
            raise ValueError(
                "Empty version range",
            )
        return self

    def matches(
        self,
        platform: AppPlatform,
        version: Version,
    ) -> bool:
        if self.platform is not platform:
            return False
        if self.version is not None:
            return self.version == version
        return self.lower <= version and (self.versionBelow is None or version < self.versionBelow)
