from __future__ import annotations

from unittest.mock import patch

import pytest
from fastapi import FastAPI
from fastapi.testclient import TestClient

from app.core.app_check.app_check import AppCheck
from app.core.application.application_factory import ApplicationFactory
from app.core.configuration.variables import Variables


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


def test_missing_token_is_rejected(
    app: FastAPI,
) -> None:
    client = TestClient(
        app,
    )
    try:
        response = client.get(
            "/v1/application_config",
        )
    finally:
        client.close()
    assert response.status_code == 401
    assert response.json()["code"] == "missingAppCheckToken"


def test_header_name_matches_the_one_the_inference_service_reads() -> None:
    assert AppCheck.HEADER == "X-Firebase-AppCheck"


@pytest.mark.parametrize(
    "environment",
    ["production", "development"],
)
def test_accepts_only_registered_apps_for_environment(
    app: FastAPI,
    environment: str,
) -> None:
    production = ApplicationFactory.create_main(
        Variables(
            environment="production",
        ),
    )
    production.state.container = app.state.container
    prod_ids = set(
        production.state.server_config.firebase_app_ids,
    )
    dev_ids = set(
        app.state.server_config.firebase_app_ids,
    )
    assert (
        len(
            prod_ids,
        )
        == 2
        and len(
            dev_ids,
        )
        == 4
        and prod_ids.isdisjoint(
            dev_ids,
        )
    )
    assert {
        app_id.split(
            ":",
        )[2]
        for app_id in prod_ids
    } == {"ios", "android"}
    allowed = prod_ids if environment == "production" else dev_ids
    client = TestClient(
        production if environment == "production" else app,
    )
    try:
        for app_id in [*prod_ids, *dev_ids, "unregistered", None]:
            with patch(
                "app.core.app_check.app_check.app_check.verify_token",
                return_value={"sub": app_id} if app_id else {},
            ) as verify:
                response = client.get(
                    "/v1/application_config",
                    headers={"X-Firebase-AppCheck": "fixture"},
                )
                verify.assert_called_once_with(
                    "fixture",
                )
            if app_id in allowed:
                assert response.status_code == 200
            else:
                assert response.status_code == 403
                assert response.json()["code"] == "appCheckAccessDenied"
    finally:
        client.close()
