from __future__ import annotations

from enum import StrEnum


class ServiceAvailability(StrEnum):
    AVAILABLE = "available"
    COUNTRY_UNAVAILABLE = "countryUnavailable"
    COUNTRY_UNKNOWN = "countryUnknown"
