from __future__ import annotations

from typing import Annotated

from fastapi import Depends, Request

from app.core.app_check.app_check import AppCheck
from app.error.country_access_error import CountryAccessError
from app.error.country_unknown_error import CountryUnknownError
from app.model.service_availability import ServiceAvailability
from app.service.configuration.availability_service import AvailabilityService


class CountryAccess:
    def __init__(
        self,
    ) -> None:
        pass

    @staticmethod
    async def resolve(
        request: Request,
        verified_app_id: Annotated[
            str,
            Depends(
                AppCheck.verify,
            ),
        ],
    ) -> ServiceAvailability:
        availability_service: AvailabilityService = request.app.state.availability_service
        return availability_service.resolve(
            request,
            verified_app_id,
        )

    @staticmethod
    async def require(
        availability: Annotated[
            ServiceAvailability,
            Depends(
                CountryAccess.resolve,
            ),
        ],
    ) -> None:
        if availability is ServiceAvailability.COUNTRY_UNKNOWN:
            raise CountryUnknownError()
        if availability is ServiceAvailability.COUNTRY_UNAVAILABLE:
            raise CountryAccessError()
