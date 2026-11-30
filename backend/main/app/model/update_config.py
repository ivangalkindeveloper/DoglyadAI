from __future__ import annotations

from typing import Annotated

from pydantic import BaseModel, ConfigDict, HttpUrl, UrlConstraints


class UpdateConfig(BaseModel):
    model_config = ConfigDict(
        frozen=True,
        extra="forbid",
    )

    appleUpdateUrl: Annotated[
        HttpUrl,
        UrlConstraints(
            allowed_schemes=["https"],
        ),
    ]
    ruStoreUpdateUrl: Annotated[
        HttpUrl,
        UrlConstraints(
            allowed_schemes=["https"],
        ),
    ]
    googlePlayUpdateUrl: Annotated[
        HttpUrl,
        UrlConstraints(
            allowed_schemes=["https"],
        ),
    ]
