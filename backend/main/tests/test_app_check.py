from __future__ import annotations

import asyncio

import pytest
from fastapi import FastAPI

from app.core.app_check.app_check import AppCheck
from app.error import ApiError


def test_every_v1_route_is_behind_app_check(
    app: FastAPI,
) -> None:
    routes = [
        route
        for route in app.routes
        if str(
            getattr(
                route,
                "path",
                "",
            ),
        ).startswith(
            "/v1/",
        )
    ]
    assert routes

    for route in routes:
        dependencies = [call.call for call in route.dependant.dependencies]  # type: ignore[attr-defined]
        assert AppCheck.verify in dependencies, f"{route.path} is not behind App Check"


def test_missing_token_is_rejected() -> None:
    with pytest.raises(
        ApiError,
    ) as error:
        asyncio.run(
            AppCheck.verify(
                None,
            ),
        )

    assert error.value.status_code == 401


def test_header_name_matches_the_one_the_inference_service_reads() -> None:
    assert AppCheck.HEADER == "X-Firebase-AppCheck"
