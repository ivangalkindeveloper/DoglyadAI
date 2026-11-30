from __future__ import annotations

import json
import shutil
from datetime import UTC, datetime
from pathlib import Path

import pytest

from app.core.configuration.configuration_loader import ConfigurationLoader
from app.core.localization.language_code import LanguageCode
from app.service.configuration.configuration_response_service import ConfigurationResponseService

CONFIG = (
    Path(
        __file__,
    )
    .resolve()
    .parents[1]
    / "config"
)


@pytest.mark.parametrize(
    "environment",
    ["development", "production"],
)
@pytest.mark.parametrize(
    "language",
    [LanguageCode.EN, LanguageCode.RU],
)
def test_legal_document_is_nested_and_shared_with_billing(
    environment: str,
    language: LanguageCode,
) -> None:
    config = ConfigurationLoader(
        CONFIG / environment,
    ).load()
    response = json.loads(
        ConfigurationResponseService(
            config,
        ).application_document(
            language,
        ),
    )
    assert response["legal"] == config.application["legal"]
    assert set(
        response["legal"],
    ) == {"legalDate", "privacyPolicyUrl", "termsAndConditionsUrl"}
    assert (
        not set(
            response["legal"],
        )
        & response.keys()
    )
    assert config.legal_date == datetime.fromisoformat(
        response["legal"]["legalDate"],
    ).astimezone(
        UTC,
    )


@pytest.mark.parametrize(
    "field",
    ["legalDate", "privacyPolicyUrl", "termsAndConditionsUrl"],
)
@pytest.mark.parametrize(
    "value",
    [None, "", "not-a-date-or-url"],
)
def test_startup_requires_every_legal_field(
    tmp_path: Path,
    field: str,
    value: str | None,
) -> None:
    shutil.copytree(
        CONFIG / "development",
        tmp_path,
        dirs_exist_ok=True,
    )
    path = tmp_path / "application.json"
    document = json.loads(
        path.read_text(),
    )
    if value is None:
        del document["legal"][field]
    else:
        document["legal"][field] = value
    path.write_text(
        json.dumps(
            document,
        ),
    )
    with pytest.raises(
        RuntimeError,
        match=field,
    ):
        ConfigurationLoader(
            tmp_path,
        ).load()


def test_old_top_level_legal_fields_are_not_a_fallback(
    tmp_path: Path,
) -> None:
    shutil.copytree(
        CONFIG / "development",
        tmp_path,
        dirs_exist_ok=True,
    )
    path = tmp_path / "application.json"
    document = json.loads(
        path.read_text(),
    )
    document.update(
        document.pop(
            "legal",
        ),
    )
    path.write_text(
        json.dumps(
            document,
        ),
    )
    with pytest.raises(
        RuntimeError,
        match="LegalConfig",
    ):
        ConfigurationLoader(
            tmp_path,
        ).load()


def test_legal_date_requires_timezone(
    tmp_path: Path,
) -> None:
    shutil.copytree(
        CONFIG / "development",
        tmp_path,
        dirs_exist_ok=True,
    )
    path = tmp_path / "application.json"
    document = json.loads(
        path.read_text(),
    )
    document["legal"]["legalDate"] = "2026-11-17T05:23:00"
    path.write_text(
        json.dumps(
            document,
        ),
    )
    with pytest.raises(
        RuntimeError,
        match="legalDate",
    ):
        ConfigurationLoader(
            tmp_path,
        ).load()
