from __future__ import annotations

from pathlib import Path
from unittest.mock import Mock

import httpx
import pytest
from fastapi import FastAPI
from fastapi.testclient import TestClient
from pydantic import ValidationError

from app.core.app_check.app_check import AppCheck
from app.model.app_platform import AppPlatform
from app.model.service_availability_config import ServiceAvailabilityConfig
from app.model.service_availability_rule import ServiceAvailabilityRule
from app.model.version import Version
from app.service.configuration.availability_service import AvailabilityService


def test_matching_country_policy_on_bootstrap_and_working_routes(
    app: FastAPI,
    tmp_path: Path,
    monkeypatch: pytest.MonkeyPatch,
) -> None:
    config = ServiceAvailabilityConfig.model_validate(
        {
            "defaultAllowedCountryCodes": ["RU", "KZ"],
            "overrides": [
                {"platform": "android", "versionBelow": "1.10.0", "allowedCountryCodes": ["RU"]},
                {"platform": "ios", "version": "1.5.0", "allowedCountryCodes": []},
                {"platform": "ios", "versionFrom": "2.0.0", "allowedCountryCodes": None},
            ],
        },
    )
    availability_service = AvailabilityService(
        config,
        tmp_path / "test.mmdb",
    )
    reader = Mock()
    monkeypatch.setattr(
        "maxminddb.open_database",
        lambda path: reader,
    )
    availability_service.open()
    app.state.availability_service = availability_service

    app_ids = {
        app_id.split(
            ":",
        )[2]: app_id
        for app_id in app.state.server_config.firebase_app_ids
    }
    verify_token = Mock(
        side_effect=lambda token: {"sub": app_ids[token]},
    )
    monkeypatch.setattr(
        "app.core.app_check.app_check.app_check.verify_token",
        verify_token,
    )
    client = TestClient(
        app,
        client=("2001:db8::1", 5000),
        headers={AppCheck.HEADER: "android"},
    )

    def request(
        version: str,
        platform: str,
        country: str | None,
        path: str = "/v1/application_config",
    ) -> httpx.Response:
        reader.get.return_value = {"country": {"iso_code": country}} if country else None
        verify_token.reset_mock()
        response = client.get(
            path,
            headers={"X-App-Version": version, "X-App-Platform": platform, AppCheck.HEADER: platform},
        )
        verify_token.assert_called_once_with(
            platform,
        )
        return response

    try:
        assert (
            request(
                "1.9.9",
                "android",
                "KZ",
            ).json()["serviceAvailability"]
            == "countryUnavailable"
        )
        response = request(
            "1.10.0",
            "android",
            "KZ",
        )
        assert response.json()["serviceAvailability"] == "available"
        assert "no-store" in response.headers["Cache-Control"]
        assert "allowedCountryCodes" not in response.text and "overrides" not in response.text
        assert (
            request(
                "1.10.0",
                "android",
                None,
            ).json()["serviceAvailability"]
            == "countryUnknown"
        )
        reader.get.assert_called_with(
            "2001:db8::1",
        )
        assert (
            request(
                "1.9.9",
                "android",
                "KZ",
                "/v1/l10n",
            ).json()["code"]
            == "countryUnavailable"
        )
        assert (
            request(
                "1.9.9",
                "android",
                None,
                "/v1/l10n",
            ).json()["code"]
            == "countryUnknown"
        )
        assert (
            request(
                "1.10.0",
                "android",
                "KZ",
                "/v1/l10n",
            ).status_code
            == 200
        )
        reader.get.reset_mock()
        assert (
            request(
                "1.5.0",
                "ios",
                "RU",
            ).json()["serviceAvailability"]
            == "countryUnavailable"
        )
        assert (
            request(
                "2.0.0",
                "ios",
                None,
            ).json()["serviceAvailability"]
            == "available"
        )
        reader.get.assert_not_called()
        assert (
            client.get(
                "/v1/application_config",
            ).status_code
            == 422
        )
        assert (
            request(
                "1.2",
                "ios",
                "RU",
            ).status_code
            == 422
        )
        for path in ("/v1/application_config", "/v1/l10n"):
            assert (
                client.get(
                    path,
                    headers={"X-App-Platform": "ios", "X-App-Version": "2.0.0"},
                ).status_code
                == 422
            )
    finally:
        availability_service.close()
        client.close()
    reader.close.assert_called_once()


def test_overlapping_rules_are_rejected() -> None:
    with pytest.raises(
        ValidationError,
        match="Overlapping",
    ):
        ServiceAvailabilityConfig.model_validate(
            {
                "defaultAllowedCountryCodes": None,
                "overrides": [
                    {"platform": "ios", "versionFrom": "1.9.0", "allowedCountryCodes": None},
                    {"platform": "ios", "version": "1.10.0", "allowedCountryCodes": []},
                ],
            },
        )


def test_rule_decodes_domain_types_and_round_trips_the_wire_format() -> None:
    raw = {"platform": "ios", "versionFrom": "1.9.9", "versionBelow": "1.10.1", "allowedCountryCodes": None}
    rule = ServiceAvailabilityRule.model_validate(
        raw,
    )
    assert rule.platform is AppPlatform.IOS
    assert rule.versionFrom == Version(
        major=1,
        minor=9,
        patch=9,
    )
    assert (
        rule.model_dump(
            mode="json",
            exclude_unset=True,
        )
        == raw
    )
    assert rule.matches(
        AppPlatform.IOS,
        Version(
            major=1,
            minor=10,
            patch=0,
        ),
    )
    assert not rule.matches(
        AppPlatform.IOS,
        Version(
            major=1,
            minor=10,
            patch=1,
        ),
    )
    assert not rule.matches(
        AppPlatform.ANDROID,
        Version(
            major=1,
            minor=10,
            patch=0,
        ),
    )


@pytest.mark.parametrize(
    "value",
    ["01.1.0", "1.2", "1.0.0-beta", {"major": 1, "minor": 0, "patch": 0}],
)
def test_config_rejects_malformed_version(
    value: object,
) -> None:
    with pytest.raises(
        ValidationError,
    ):
        ServiceAvailabilityRule.model_validate(
            {"platform": "ios", "version": value, "allowedCountryCodes": None},
        )
