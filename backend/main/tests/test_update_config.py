from __future__ import annotations

import json
import shutil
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
def test_update_destinations_are_complete_and_returned_unchanged(
    environment: str,
    language: LanguageCode,
) -> None:
    config = ConfigurationLoader(
        CONFIG / environment,
    ).load()
    document = ConfigurationResponseService(
        config,
    ).application_document(
        language,
    )
    response = (
        json.loads(
            document,
        )
        if isinstance(
            document,
            str,
        )
        else document
    )
    assert response["update"] == config.application["update"]
    assert list(
        config.application,
    )[:6] == [
        "isServiceAvailable",
        "contactEmail",
        "locale",
        "actualVersion",
        "update",
        "legal",
    ]
    assert not {"androidPackage", "appStoreId", "appleUpdateUrl"} & response.keys()
    assert response["update"] == {
        "appleUpdateUrl": "https://apps.apple.com/app/id6794941559",
        "ruStoreUpdateUrl": "https://www.rustore.ru/catalog/app/com.medical.doglyad.ai",
        "googlePlayUpdateUrl": "https://play.google.com/store/apps/details?id=com.medical.doglyad.ai",
    }


@pytest.mark.parametrize(
    "field",
    ["appleUpdateUrl", "ruStoreUpdateUrl", "googlePlayUpdateUrl"],
)
@pytest.mark.parametrize(
    "value",
    [None, "", "   ", "relative/path", "http://store.example.invalid/app", "javascript:alert(1)"],
)
def test_startup_rejects_missing_or_invalid_update_destination(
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
        del document["update"][field]
    else:
        document["update"][field] = value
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


def test_startup_rejects_the_removed_update_schema(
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
    del document["update"]
    document["appleUpdateUrl"] = "https://apps.apple.com/app/id"
    document["appStoreId"] = "6794941559"
    path.write_text(
        json.dumps(
            document,
        ),
    )
    with pytest.raises(
        RuntimeError,
        match="UpdateConfig",
    ):
        ConfigurationLoader(
            tmp_path,
        ).load()
