from __future__ import annotations

import asyncio

from starlette.requests import Request
from starlette.types import ASGIApp, Message, Receive, Scope, Send

from app.core.http.api_error_handler import ApiErrorHandler
from app.error import ApiError, HttpRequestError, RateLimitExceededError, RequestBodyTooLargeError


class RequestBodyLimitMiddleware:
    """Bound actual received bytes before FastAPI decodes JSON, including chunked requests."""

    def __init__(
        self,
        app: ASGIApp,
        limits: dict[str, int],
        default_limit: int,
        error_handler: ApiErrorHandler,
        max_buffered_bytes: int = 80 * 1024 * 1024,
        body_read_timeout_seconds: float = 115,
    ) -> None:
        self._max_buffered_bytes = max_buffered_bytes
        self._body_read_timeout_seconds = body_read_timeout_seconds
        self._buffered_bytes = 0
        self._app = app
        self._limits = dict(
            limits,
        )
        self._default_limit = default_limit
        self._error_handler = error_handler

    async def __call__(
        self,
        scope: Scope,
        receive: Receive,
        send: Send,
    ) -> None:
        if scope["type"] != "http":
            await self._app(
                scope,
                receive,
                send,
            )
            return
        limit = self._limits.get(
            scope["path"],
            self._default_limit,
        )
        request = Request(
            scope,
        )
        content_length = request.headers.get(
            "content-length",
        )
        if (
            content_length is not None
            and content_length.isdecimal()
            and int(
                content_length,
            )
            > limit
        ):
            await self._error_handler.response(
                RequestBodyTooLargeError(),
                request,
            )(
                scope,
                receive,
                send,
            )
            return
        body = bytearray()
        reserved = 0
        try:
            try:
                async with asyncio.timeout(
                    self._body_read_timeout_seconds,
                ):
                    while True:
                        message = await receive()
                        if message["type"] == "http.disconnect":
                            return
                        chunk = message.get(
                            "body",
                            b"",
                        )
                        if (
                            reserved
                            + len(
                                chunk,
                            )
                            > limit
                        ):
                            raise RequestBodyTooLargeError()
                        if (
                            self._buffered_bytes
                            + len(
                                chunk,
                            )
                            > self._max_buffered_bytes
                        ):
                            raise RateLimitExceededError(
                                retry_after_seconds=1,
                            )
                        self._buffered_bytes += len(
                            chunk,
                        )
                        reserved += len(
                            chunk,
                        )
                        body.extend(
                            chunk,
                        )
                        if not message.get(
                            "more_body",
                            False,
                        ):
                            break
            except (ApiError, TimeoutError) as error:
                response_error = (
                    HttpRequestError(
                        408,
                    )
                    if isinstance(
                        error,
                        TimeoutError,
                    )
                    else error
                )
                await self._error_handler.response(
                    response_error,
                    request,
                )(
                    scope,
                    receive,
                    send,
                )
                return

            is_delivered = False

            async def replay() -> Message:
                nonlocal is_delivered
                if is_delivered:
                    return await receive()
                is_delivered = True
                content = bytes(
                    body,
                )
                body.clear()
                return {"type": "http.request", "body": content, "more_body": False}

            await self._app(
                scope,
                replay,
                send,
            )
        finally:
            self._buffered_bytes -= reserved
