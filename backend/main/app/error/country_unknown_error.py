from __future__ import annotations

from app.error.api_error import ApiError


class CountryUnknownError(ApiError):
    code = "countryUnknown"
    description = "The country of the connection could not be determined"
    status_code = 403

    def __init__(
        self,
    ) -> None:
        super().__init__()
