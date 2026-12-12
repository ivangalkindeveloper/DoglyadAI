from __future__ import annotations

import asyncio
import logging
import os
from pathlib import Path
from unittest.mock import AsyncMock, patch

import pytest
from cryptography.fernet import Fernet

from app.core.application.local_application import LocalApplication
from app.core.configuration.variables import Variables


def test_local_key_survives_restart_and_is_private(
    tmp_path: Path,
    monkeypatch: pytest.MonkeyPatch,
) -> None:
    monkeypatch.setenv(
        "REPORT_GENERATION_ENCRYPTION_KEY",
        "",
    )
    variables = Variables(
        environment="development",
        database_url="postgresql+asyncpg://local@127.0.0.1:5433/doglyad_database",
    )
    path = tmp_path / "private" / "report.key"
    first = LocalApplication(
        variables,
        path,
    ).prepare()
    token = Fernet(
        first.report_generation_encryption_key.encode(),
    ).encrypt(
        b"synthetic",
    )
    second = LocalApplication(
        variables,
        path,
    ).prepare()
    assert (
        Fernet(
            second.report_generation_encryption_key.encode(),
        ).decrypt(
            token,
        )
        == b"synthetic"
    )
    assert os.environ["REPORT_GENERATION_ENCRYPTION_KEY"] == second.report_generation_encryption_key
    assert path.stat().st_mode & 0o777 == 0o600
    assert (
        first.log_dir
        == Path(
            __file__,
        )
        .resolve()
        .parents[1]
        / "logs"
        / "local"
    )


@pytest.mark.parametrize(
    "environment,url",
    [
        ("production", "postgresql://localhost/doglyad_database"),
        ("development", "postgresql://remote.example/doglyad_database"),
        ("development", ""),
    ],
)
def test_local_launcher_rejects_nonlocal_configuration(
    tmp_path: Path,
    environment: str,
    url: str,
) -> None:
    variables = Variables.model_validate(
        {"environment": environment, "database_url": url},
    )
    path = tmp_path / "report.key"
    with pytest.raises(
        ValueError,
        match="loopback",
    ):
        LocalApplication(
            variables,
            path,
        ).prepare()
    assert not path.exists()


def test_stopping_api_stops_local_worker(
    tmp_path: Path,
    monkeypatch: pytest.MonkeyPatch,
) -> None:
    monkeypatch.setenv(
        "REPORT_GENERATION_ENCRYPTION_KEY",
        "",
    )
    variables = Variables(
        environment="development",
        database_url="postgresql+asyncpg://local@127.0.0.1:5433/doglyad_database",
    )

    async def run() -> None:
        started = asyncio.Event()
        stopped = asyncio.Event()

        async def worker_run() -> None:
            started.set()
            try:
                await asyncio.Event().wait()
            finally:
                stopped.set()

        async def api_run() -> None:
            await started.wait()

        with (
            patch(
                "app.core.application.local_application.ApplicationFactory.create_main",
            ),
            patch(
                "app.core.application.local_application.LoggingConfigurator.configure",
            ),
            patch(
                "app.core.application.local_application.uvicorn.Server",
            ) as server,
            patch(
                "app.core.application.local_application.ReportGenerationWorker.run",
                side_effect=worker_run,
            ) as worker,
        ):
            server.return_value.serve = AsyncMock(
                side_effect=api_run,
            )
            await LocalApplication(
                variables,
                tmp_path / "key",
            ).run()
            worker.assert_awaited_once()
            assert stopped.is_set()
            assert server.return_value.should_exit

    asyncio.run(
        run(),
    )


def test_local_launcher_preserves_console_and_file_logs(
    tmp_path: Path,
    monkeypatch: pytest.MonkeyPatch,
    capsys: pytest.CaptureFixture[str],
) -> None:
    monkeypatch.setenv(
        "REPORT_GENERATION_ENCRYPTION_KEY",
        "",
    )
    log_dir = tmp_path / "logs"
    log_dir.mkdir()
    log_file = log_dir / "backend.log"
    log_file.write_text(
        "Previous local run\n",
    )
    variables = Variables(
        environment="development",
        database_url="postgresql+asyncpg://local@127.0.0.1:5433/doglyad_database",
        log_dir=log_dir,
        log_retention_days=14,
    )
    for name in ("uvicorn", "uvicorn.error", "uvicorn.access"):
        logger = logging.getLogger(
            name,
        )
        monkeypatch.setattr(
            logger,
            "handlers",
            [],
        )
        monkeypatch.setattr(
            logger,
            "propagate",
            True,
        )

    async def api_run() -> None:
        logging.getLogger(
            "uvicorn.error",
        ).error(
            "Local server error",
        )
        logging.getLogger(
            "uvicorn.access",
        ).info(
            '%s - "%s %s HTTP/%s" %d',
            "127.0.0.1:12345",
            "GET",
            "/v1/application_config",
            "1.1",
            200,
        )

    async def worker_run() -> None:
        logging.getLogger(
            "app.service.report.report_generation_worker",
        ).warning(
            "Local worker warning",
        )
        await asyncio.Event().wait()

    root = logging.getLogger()
    with (
        patch.object(
            root,
            "handlers",
            [],
        ),
        patch.object(
            root,
            "level",
            root.level,
        ),
        patch(
            "app.core.application.local_application.ApplicationFactory.create_main",
        ),
        patch(
            "app.core.application.local_application.uvicorn.Server",
        ) as server,
        patch(
            "app.core.application.local_application.ReportGenerationWorker.run",
            side_effect=worker_run,
        ),
    ):
        server.return_value.serve = AsyncMock(
            side_effect=api_run,
        )
        try:
            asyncio.run(
                LocalApplication(
                    variables,
                    tmp_path / "key",
                ).run(),
            )
        finally:
            for handler in root.handlers:
                handler.close()

    output = capsys.readouterr().out
    recorded = log_file.read_text()
    assert recorded.startswith(
        "Previous local run\n",
    )
    for message in ("Local server error", "GET /v1/application_config HTTP/1.1", "Local worker warning"):
        assert message in output
        assert (
            recorded.count(
                message,
            )
            == 1
        )
    assert "request_id=-" in recorded
