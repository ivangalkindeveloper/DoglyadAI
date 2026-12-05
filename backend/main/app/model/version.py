from __future__ import annotations

import re
from dataclasses import dataclass
from typing import Self

_COMPONENT = r"(?:0|[1-9][0-9]{0,8})"
_VERSION = re.compile(
    rf"({_COMPONENT})\.({_COMPONENT})\.({_COMPONENT})",
)


@dataclass(
    frozen=True,
    order=True,
)
class Version:
    major: int
    minor: int
    patch: int

    @classmethod
    def parse(
        cls,
        value: object,
    ) -> Self:
        if isinstance(
            value,
            cls,
        ):
            return value
        match = (
            _VERSION.fullmatch(
                value,
            )
            if isinstance(
                value,
                str,
            )
            else None
        )
        if match is None:
            raise ValueError(
                "Expected a major.minor.patch app version",
            )
        return cls(
            major=int(
                match[1],
            ),
            minor=int(
                match[2],
            ),
            patch=int(
                match[3],
            ),
        )

    def __str__(
        self,
    ) -> str:
        return f"{self.major}.{self.minor}.{self.patch}"
