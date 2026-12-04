from __future__ import annotations

import asyncio
import json
import re

import httpx
import pytest
from fastapi import FastAPI
from fastapi.testclient import TestClient

from app.core.variables import Variables
from app.error import ApiError
from app.model.inference_server_config import InferenceServerConfig
from tests.support.vllm_stream_response import vllm_stream_response


def test_app_exposes_routes(
    app: FastAPI,
) -> None:
    paths = {
        getattr(
            route,
            "path",
            None,
        )
        for route in app.routes
    }
    assert "/v1/generation" in paths


def test_inference_preserves_valid_request_id_and_replaces_invalid_one(
    app: FastAPI,
) -> None:
    async def run() -> tuple[str, str]:
        async with httpx.AsyncClient(
            transport=httpx.ASGITransport(
                app=app,
            ),
            base_url="http://test",
        ) as client:
            valid = await client.post(
                "/v1/generation",
                headers={"X-Request-ID": "a" * 32},
                json={},
            )
            invalid = await client.post(
                "/v1/generation",
                headers={"X-Request-ID": "client-supplied"},
                json={},
            )
        assert valid.status_code == invalid.status_code == 401
        return valid.headers["X-Request-ID"], invalid.headers["X-Request-ID"]

    valid_id, replacement_id = asyncio.run(
        run(),
    )
    assert valid_id == "a" * 32
    assert re.fullmatch(
        r"[0-9a-f]{32}",
        replacement_id,
    )
    assert replacement_id != valid_id


def test_no_route_is_reachable_without_app_check(
    app: FastAPI,
) -> None:
    from app.core.verify_app_check import verify_app_check

    for route in app.routes:
        path = str(
            getattr(
                route,
                "path",
                "",
            ),
        )
        assert path.startswith(
            "/v1/",
        ), f"{path} is outside the protected versioned router"
        dependencies = [call.call for call in route.dependant.dependencies]  # type: ignore[attr-defined]
        assert verify_app_check in dependencies, f"{path} is not behind App Check"


@pytest.mark.parametrize(
    "path",
    ["/docs", "/redoc", "/openapi.json"],
)
def test_inference_does_not_expose_public_documentation(
    app: FastAPI,
    path: str,
) -> None:
    async def run() -> httpx.Response:
        async with httpx.AsyncClient(
            transport=httpx.ASGITransport(
                app=app,
            ),
            base_url="http://test",
        ) as client:
            return await client.get(
                path,
            )

    assert (
        asyncio.run(
            run(),
        ).status_code
        == 404
    )


def test_generation_is_behind_app_check(
    app: FastAPI,
) -> None:
    from app.core.verify_app_check import verify_app_check

    route = next(
        (
            route
            for route in app.routes
            if getattr(
                route,
                "path",
                None,
            )
            == "/v1/generation"
        ),
    )
    dependencies = [call.call for call in route.dependant.dependencies]  # type: ignore[attr-defined]
    assert verify_app_check in dependencies


def test_missing_token_is_rejected(
    app: FastAPI,
) -> None:
    client = TestClient(
        app,
    )
    try:
        response = client.post(
            "/v1/generation",
            json={},
        )
    finally:
        client.close()
    assert response.status_code == 401
    assert response.json()["code"] == "missingAppCheckToken"


def test_generate_rejects_another_model(
    server_config: InferenceServerConfig,
) -> None:
    from app.model.generation_request import GenerationRequest
    from app.service.vllm_service import VLLMService

    async def run() -> None:
        async with httpx.AsyncClient() as client:
            service = VLLMService(
                client,
                Variables(),
                server_config,
            )
            request = GenerationRequest(
                modelId="example/other-model",
                systemPrompt="system",
                prompt="prompt",
                structuredOutput='{"type":"object"}',
            )
            with pytest.raises(
                ApiError,
            ) as error:
                await service.generate(
                    request,
                )
            assert error.value.status_code == 400

    asyncio.run(
        run(),
    )


@pytest.mark.parametrize(
    "repetition_penalty",
    [None, 1.05],
)
def test_generate_forwards_images_and_json_schema(
    server_config: InferenceServerConfig,
    repetition_penalty: float | None,
) -> None:
    from app.model.generation_image import GenerationImage
    from app.model.generation_request import GenerationRequest
    from app.service.vllm_service import VLLMService

    seen: dict[str, object] = {}
    schema = {
        "type": "object",
        "properties": {"value": {"type": "string"}},
        "required": ["value"],
        "additionalProperties": False,
    }

    def handler(
        request: httpx.Request,
    ) -> httpx.Response:
        seen.update(
            json.loads(
                request.content,
            ),
        )
        return vllm_stream_response(
            '{"value":"generated"}',
        )

    async def run() -> str:
        async with httpx.AsyncClient(
            transport=httpx.MockTransport(
                handler,
            ),
        ) as client:
            service = VLLMService(
                client,
                Variables(),
                server_config,
            )
            return await service.generate(
                GenerationRequest(
                    modelId="example/served-model",
                    systemPrompt="system",
                    prompt="prompt",
                    structuredOutput=json.dumps(
                        schema,
                    ),
                    images=[
                        GenerationImage(
                            data="QUJD",
                        )
                    ],
                    repetitionPenalty=repetition_penalty,
                ),
            )

    assert (
        asyncio.run(
            run(),
        )
        == '{"value":"generated"}'
    )
    assert seen["response_format"] == {
        "type": "json_schema",
        "json_schema": {"name": "structured_response", "schema": schema},
    }
    if repetition_penalty is None:
        assert "repetition_penalty" not in seen
    else:
        assert seen["repetition_penalty"] == repetition_penalty
    messages = seen["messages"]
    assert isinstance(
        messages,
        list,
    )
    assert messages[1]["content"][1] == {
        "type": "image_url",
        "image_url": {"url": "data:image/jpeg;base64,QUJD"},
    }


def test_generate_omits_optional_fields_and_accepts_plain_text(
    server_config: InferenceServerConfig,
) -> None:
    from app.model.generation_request import GenerationRequest
    from app.service.vllm_service import VLLMService

    seen: dict[str, object] = {}

    def handler(
        request: httpx.Request,
    ) -> httpx.Response:
        seen.update(
            json.loads(
                request.content,
            ),
        )
        return vllm_stream_response(
            "Generated text.",
        )

    async def run() -> str:
        async with httpx.AsyncClient(
            transport=httpx.MockTransport(
                handler,
            ),
        ) as client:
            service = VLLMService(
                client,
                Variables(),
                server_config,
            )
            return await service.generate(
                GenerationRequest(
                    modelId="example/served-model",
                    prompt="prompt",
                ),
            )

    assert (
        asyncio.run(
            run(),
        )
        == "Generated text."
    )
    assert seen == {
        "model": "example/served-model",
        "stream": True,
        "messages": [
            {
                "role": "user",
                "content": [{"type": "text", "text": "prompt"}],
            }
        ],
    }


@pytest.mark.parametrize(
    "path",
    ["/v1/generation", "/v1/generation/stream"],
)
@pytest.mark.parametrize(
    "peer, expected",
    [("100.64.0.11", 200), ("100.64.0.12", 403)],
)
def test_generation_requires_configured_connection_peer(
    app: FastAPI,
    path: str,
    peer: str,
    expected: int,
) -> None:
    from unittest.mock import Mock, patch

    from app.service.vllm_service import VLLMService

    async def run() -> None:
        engine = Mock(
            return_value=vllm_stream_response(
                "fixture result",
            ),
        )
        async with (
            httpx.AsyncClient(
                transport=httpx.MockTransport(
                    engine,
                ),
            ) as upstream,
            httpx.AsyncClient(
                transport=httpx.ASGITransport(
                    app=app,
                    client=(peer, 1234),
                ),
                base_url="http://test",
            ) as client,
        ):
            app.state.vllm_service = VLLMService(
                upstream,
                app.state.variables,
                app.state.server_config,
            )
            with patch(
                "app.core.verify_app_check.app_check.verify_token",
                return_value={"sub": "fixture"},
            ) as verify:
                response = await client.post(
                    path,
                    json={"modelId": "example/served-model", "prompt": "Synthetic input"},
                    headers={"X-Firebase-AppCheck": "fixture", "X-Forwarded-For": "100.64.0.11"},
                )
            assert response.status_code == expected
            if expected == 403:
                verify.assert_not_called()
                engine.assert_not_called()
            else:
                verify.assert_called_once_with(
                    "fixture",
                )
                engine.assert_called_once()
                assert "fixture result" in response.text

    asyncio.run(
        run(),
    )


@pytest.mark.parametrize(
    "addresses",
    [[], ["0.0.0.0"], ["192.168.1.1"], ["100.64.0.0/10"]],
)
def test_main_addresses_require_individual_tailscale_nodes(
    monkeypatch: pytest.MonkeyPatch,
    addresses: list[str],
) -> None:
    monkeypatch.setenv(
        "MAIN_TAILSCALE_IPS",
        json.dumps(
            addresses,
        ),
    )
    with pytest.raises(
        ValueError,
    ):
        Variables()
