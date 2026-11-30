from __future__ import annotations

from pydantic import AwareDatetime, BaseModel, ConfigDict, HttpUrl


class LegalConfig(BaseModel):
    model_config = ConfigDict(
        frozen=True,
        extra="forbid",
    )

    legalDate: AwareDatetime
    privacyPolicyUrl: HttpUrl
    termsAndConditionsUrl: HttpUrl
