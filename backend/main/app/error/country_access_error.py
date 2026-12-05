from __future__ import annotations

from app.error.api_error import ApiError


class CountryAccessError(ApiError):
    code = "countryUnavailable"
    description = "Service unavailable in this country"
    status_code = 403

    def __init__(
        self,
    ) -> None:
        super().__init__()
