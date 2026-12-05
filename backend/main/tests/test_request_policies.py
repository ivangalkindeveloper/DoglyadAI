from __future__ import annotations

import asyncio
import base64
import json
from dataclasses import replace
from pathlib import Path
from types import SimpleNamespace
from unittest.mock import AsyncMock
from uuid import UUID

import httpx
import pytest
from fastapi import FastAPI, Request
from fastapi.testclient import TestClient

from app.core.app_check.app_check import AppCheck
from app.core.application.application_factory import ApplicationFactory
from app.core.application.service_dependencies import ServiceDependencies
from app.core.configuration.configuration import Configuration
from app.core.configuration.variables import Variables
from app.core.http.api_error_handler import ApiErrorHandler
from app.core.http.request_body_limit_middleware import RequestBodyLimitMiddleware
from app.core.localization.language_code import LanguageCode
from app.core.localization.localization_dependencies import LocalizationDependencies
from app.error import ApiError
from app.service.configuration.configuration_response_service import ConfigurationResponseService
from app.service.neural_model.neural_model_service import NeuralModelService
from app.service.report.report_generation_jobs import ReportGenerationJobs
from app.service.report.report_generation_service import ReportGenerationService
from app.service.validation.image_request_validator import ImageRequestValidator


@pytest.fixture
def body() -> dict[str, object]:
    return {
        "settingsAI": {},
        "examinationData": {
            "ultrasoundExaminationTypeId": "bladder",
            "photos": [],
            "examinationNumber": "TEST-1",
            "patientName": "Test Patient",
            "patientGender": "female",
            "patientDateOfBirth": "1990-01-01T00:00:00Z",
            "patientComplaints": "No complaints",
            "examinationDescription": "Findings",
            "isPatientPreparedForExamination": True,
            "isPatientConsent": True,
        },
        "isRecommendationsIncluded": False,
        "isPhotoRemarks": False,
        "isDescriptionRemarks": False,
    }


@pytest.mark.parametrize(
    "field",
    ["examinationNumber", "patientName", "patientComplaints", "examinationDescription"],
)
def test_text_fields_at_configured_limit_with_six_photos_are_queued_without_truncation(
    app: FastAPI,
    configuration: Configuration,
    body: dict[str, object],
    field: str,
    report_jobs: ReportGenerationJobs,
) -> None:
    maximum = getattr(
        configuration.modules.scan,
        field + "MaxLength",
    )
    value = "x" * maximum
    examination = body["examinationData"]
    assert isinstance(
        examination,
        dict,
    )
    examination[field] = value
    examination["photos"] = [
        {
            "id": str(
                UUID(
                    int=index + 1,
                ),
            ),
            "data": "QUJD",
        }
        for index in range(
            configuration.photo_max_count,
        )
    ]
    client = TestClient(
        app,
    )
    try:
        response = client.post(
            "/v1/ultrasound/report_generations",
            json={"requestId": "00000000-0000-0000-0000-000000000001", "examination": body},
        )
    finally:
        client.close()
    assert response.status_code == 202, response.text
    stored = report_jobs.store.create.call_args.args[2]["examination"]["examinationData"]
    assert stored[field] == value
    assert (
        len(
            stored["photos"],
        )
        == configuration.photo_max_count
    )


def test_photo_count_comes_from_loaded_application_config(
    configuration: Configuration,
    body: dict[str, object],
) -> None:
    from app.model.ultrasound.ultrasound_examination_request import UltrasoundExaminationRequest

    application = {
        **configuration.application,
        "ultrasound": {**configuration.application["ultrasound"], "scanPhotoMaxNumber": 2},
    }
    configured = replace(
        configuration,
        application=application,
    )
    examination = body["examinationData"]
    assert isinstance(
        examination,
        dict,
    )
    examination["photos"] = [
        {
            "id": str(
                UUID(
                    int=index + 1,
                ),
            ),
            "data": "QUJD",
        }
        for index in range(
            3,
        )
    ]
    model = AsyncMock(
        spec=NeuralModelService,
    )
    with pytest.raises(
        ApiError,
    ) as raised:
        asyncio.run(
            ReportGenerationService(
                configured,
                model,
            ).generate(
                UltrasoundExaminationRequest.model_validate(
                    body,
                ),
                language_code=LanguageCode.EN,
            ),
        )
    assert raised.value.status_code == 422
    model.call.assert_not_called()


@pytest.mark.parametrize(
    "data,status",
    [("!!!", 422), ("", 422), ("YWJjZA==", 413)],
)
def test_invalid_or_oversized_images_are_rejected(
    data: str,
    status: int,
) -> None:
    with pytest.raises(
        ApiError,
    ) as raised:
        ImageRequestValidator(
            max_image_bytes=3,
            max_images=6,
        ).validate(
            [data],
        )
    assert raised.value.status_code == status


def test_image_at_exact_decoded_limit_is_accepted() -> None:
    ImageRequestValidator(
        max_image_bytes=3,
        max_images=6,
    ).validate(
        [
            base64.b64encode(
                b"abc",
            ).decode()
        ],
    )


@pytest.mark.parametrize(
    "mode",
    ["content-length", "chunked", "incorrect-content-length"],
)
def test_body_limit_checks_actual_bytes_before_json_parsing(
    mode: str,
) -> None:
    application = FastAPI()
    calls: list[bytes] = []

    @application.post(
        "/body",
    )
    async def endpoint(
        request: Request,
    ) -> dict[str, object]:
        calls.append(
            await request.body(),
        )
        return await request.json()

    application.add_middleware(
        RequestBodyLimitMiddleware,
        limits={"/body": 8},
        default_limit=8,
        error_handler=ApiErrorHandler(),
    )

    async def run() -> httpx.Response:
        async def chunks():
            yield b"not-json"
            yield b"more"

        async with httpx.AsyncClient(
            transport=httpx.ASGITransport(
                app=application,
            ),
            base_url="http://test",
        ) as client:
            if mode == "chunked":
                return await client.post(
                    "/body",
                    content=chunks(),
                )
            headers = {"Content-Length": "1"} if mode == "incorrect-content-length" else {}
            return await client.post(
                "/body",
                content=b"not-json-more",
                headers=headers,
            )

    assert (
        asyncio.run(
            run(),
        ).status_code
        == 413
    )
    assert calls == []


def test_concurrent_body_budget_and_read_deadline_release_capacity() -> None:
    async def run() -> None:
        app = FastAPI()

        @app.post(
            "/body",
        )
        async def endpoint(
            request: Request,
        ) -> dict[str, int]:
            return {
                "size": len(
                    await request.body(),
                )
            }

        app.add_middleware(
            RequestBodyLimitMiddleware,
            limits={},
            default_limit=8,
            max_buffered_bytes=8,
            body_read_timeout_seconds=0.25,
            error_handler=ApiErrorHandler(),
        )
        waiting = asyncio.Event()

        async def slow_upload():
            yield b"12345678"
            waiting.set()
            await asyncio.Event().wait()

        async with httpx.AsyncClient(
            transport=httpx.ASGITransport(
                app=app,
            ),
            base_url="http://test",
        ) as client:
            interrupted = asyncio.create_task(
                client.post(
                    "/body",
                    content=slow_upload(),
                ),
            )
            await waiting.wait()
            assert (
                await client.post(
                    "/body",
                    content=b"a",
                )
            ).status_code == 429
            assert (await interrupted).status_code == 408
            assert (
                await client.post(
                    "/body",
                    content=b"12345678",
                )
            ).json() == {"size": 8}

    asyncio.run(
        run(),
    )


def test_body_at_exact_limit_is_delivered_unchanged() -> None:
    application = FastAPI()

    @application.post(
        "/body",
    )
    async def endpoint(
        request: Request,
    ) -> dict[str, object]:
        return await request.json()

    payload = json.dumps(
        {"text": "Unicode: \u0410\u0411\u0412"},
        ensure_ascii=False,
    ).encode()
    application.add_middleware(
        RequestBodyLimitMiddleware,
        limits={
            "/body": len(
                payload,
            )
        },
        default_limit=8,
        error_handler=ApiErrorHandler(),
    )
    client = TestClient(
        application,
    )
    try:
        response = client.post(
            "/body",
            content=payload,
        )
    finally:
        client.close()
    assert response.status_code == 200
    assert response.json() == json.loads(
        payload,
    )


@pytest.mark.parametrize(
    "path",
    ["/v1/application_config", "/payments/return"],
)
def test_endpoint_rate_is_loaded_from_json_and_counters_are_per_application(
    configuration: Configuration,
    tmp_path: Path,
    path: str,
) -> None:
    directory = tmp_path / "development"
    directory.mkdir()
    (directory / "service_availability.json").write_text(
        json.dumps(
            {"defaultAllowedCountryCodes": None, "overrides": []},
        ),
    )
    server = configuration.server.model_dump()
    server["endpoints"][path]["requests_per_minute"] = 1
    (directory / "server.json").write_text(
        json.dumps(
            server,
        ),
    )
    clients = []
    factory = (
        ApplicationFactory.create_main
        if path.startswith(
            "/v1/",
        )
        else ApplicationFactory.create_payment
    )
    for _ in range(
        2,
    ):
        application = factory(
            Variables(
                environment="development",
                config_dir=tmp_path,
            ),
        )
        application.state.container = SimpleNamespace(
            configuration=configuration,
        )
        application.dependency_overrides[AppCheck.verify] = lambda: None
        application.dependency_overrides[ServiceDependencies.configuration_responses] = (
            lambda: ConfigurationResponseService(
                configuration,
            )
        )
        application.dependency_overrides[LocalizationDependencies.language] = lambda: LanguageCode.EN
        clients.append(
            TestClient(
                application,
                follow_redirects=False,
            ),
        )
    try:
        assert clients[0].get(
            path,
        ).status_code == (
            200
            if path.startswith(
                "/v1/",
            )
            else 303
        )
        response = clients[0].get(
            path,
        )
        assert response.status_code == 429
        assert response.headers["Retry-After"] == "60"
        assert clients[1].get(
            path,
        ).status_code == (
            200
            if path.startswith(
                "/v1/",
            )
            else 303
        )
    finally:
        for client in clients:
            client.close()


def test_payment_body_limit_is_loaded_from_shared_endpoint_config(
    configuration: Configuration,
    tmp_path: Path,
) -> None:
    directory = tmp_path / "development"
    directory.mkdir()
    server = configuration.server.model_dump()
    server["endpoints"]["/webhooks/apple"]["max_body_bytes"] = 8
    (directory / "server.json").write_text(
        json.dumps(
            server,
        ),
    )
    application = ApplicationFactory.create_payment(
        Variables(
            environment="development",
            config_dir=tmp_path,
        ),
    )
    client = TestClient(
        application,
    )
    try:
        response = client.post(
            "/webhooks/apple",
            content=b"not-json!",
        )
        assert response.status_code == 413
        response = client.post(
            "/webhooks/apple",
            content=b"not-json",
        )
        assert response.status_code == 400
    finally:
        client.close()
