from __future__ import annotations

from pathlib import Path

import maxminddb
from fastapi import Request

from app.core.http.http_header import HttpHeader
from app.error.invalid_request_error import InvalidRequestError
from app.model.app_platform import AppPlatform
from app.model.service_availability import ServiceAvailability
from app.model.service_availability_config import ServiceAvailabilityConfig
from app.model.version import Version


class AvailabilityService:
    def __init__(
        self,
        config: ServiceAvailabilityConfig,
        database_path: Path,
    ) -> None:
        self._config = config
        self._database_path = database_path
        self._reader: maxminddb.Reader | None = None

    def open(
        self,
    ) -> None:
        if self._config.defaultAllowedCountryCodes or any(
            (rule.allowedCountryCodes for rule in self._config.overrides),
        ):
            self._reader = maxminddb.open_database(
                self._database_path,
            )

    def close(
        self,
    ) -> None:
        if self._reader is not None:
            self._reader.close()
            self._reader = None

    def resolve(
        self,
        request: Request,
        verified_app_id: str,
    ) -> ServiceAvailability:
        countries = self._config.defaultAllowedCountryCodes
        if self._config.overrides:
            try:
                platform = AppPlatform(
                    request.headers.get(
                        HttpHeader.APP_PLATFORM,
                        "",
                    ),
                )
                verified_platform = AppPlatform(
                    verified_app_id.split(
                        ":",
                    )[2],
                )
                version = Version.parse(
                    request.headers.get(
                        HttpHeader.APP_VERSION,
                        "",
                    ),
                )
            except ValueError as error:
                raise InvalidRequestError() from error
            if platform is not verified_platform:
                raise InvalidRequestError()
            for rule in self._config.overrides:
                if rule.matches(
                    platform,
                    version,
                ):
                    countries = rule.allowedCountryCodes
                    break
        if countries is None:
            return ServiceAvailability.AVAILABLE
        if not countries:
            return ServiceAvailability.COUNTRY_UNAVAILABLE
        country = (
            self._country(
                request.client.host,
            )
            if request.client
            else None
        )
        if country is None:
            return ServiceAvailability.COUNTRY_UNKNOWN
        return ServiceAvailability.AVAILABLE if country in countries else ServiceAvailability.COUNTRY_UNAVAILABLE

    def _country(
        self,
        address: str,
    ) -> str | None:
        if self._reader is None:
            return None
        try:
            record = self._reader.get(
                address,
            )
        except ValueError:
            return None
        country = (
            record.get(
                "country",
            )
            if isinstance(
                record,
                dict,
            )
            else None
        )
        code = (
            country.get(
                "iso_code",
            )
            if isinstance(
                country,
                dict,
            )
            else None
        )
        return (
            code
            if isinstance(
                code,
                str,
            )
            else None
        )
