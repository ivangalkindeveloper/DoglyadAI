from __future__ import annotations

from typing import Annotated

from fastapi import APIRouter, Depends, Response

from app.core.application.service_dependencies import ServiceDependencies
from app.core.http.country_access import CountryAccess
from app.core.localization.language_code import LanguageCode
from app.core.localization.localization_dependencies import LocalizationDependencies
from app.model.service_availability import ServiceAvailability
from app.route.config_document_response import config_document_response
from app.service.configuration.configuration_response_service import ConfigurationResponseService

router = APIRouter()


@router.get(
    "/application_config",
)
async def application_config(
    availability: Annotated[
        ServiceAvailability,
        Depends(
            CountryAccess.resolve,
        ),
    ],
    service: Annotated[
        ConfigurationResponseService,
        Depends(
            ServiceDependencies.configuration_responses,
        ),
    ],
    language: Annotated[
        LanguageCode,
        Depends(
            LocalizationDependencies.language,
        ),
    ],
) -> Response:
    response = config_document_response(
        service.application_document(
            language,
            availability,
        ),
        language,
    )
    response.headers["Cache-Control"] = "private, no-store"
    return response
