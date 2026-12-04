from __future__ import annotations

import asyncio
from ipaddress import IPv4Address

from fastapi import Header, Request
from firebase_admin import app_check

from app.core.http_header import HttpHeader
from app.error import AppCheckAccessDeniedError, InvalidAppCheckTokenError, MissingAppCheckTokenError

APP_CHECK_HEADER = HttpHeader.FIREBASE_APP_CHECK.value


async def verify_app_check(
    request: Request,
    x_firebase_app_check: str | None = Header(
        default=None,
        alias=APP_CHECK_HEADER,
    ),
) -> None:
    """Require the connection peer to be a configured main node and verify the forwarded app token."""
    if not x_firebase_app_check:
        raise MissingAppCheckTokenError()
    if request.client is None:
        raise AppCheckAccessDeniedError()
    try:
        peer = IPv4Address(
            request.client.host,
        )
    except ValueError as error:
        raise AppCheckAccessDeniedError() from error
    if peer not in request.app.state.variables.main_tailscale_ips:
        raise AppCheckAccessDeniedError()
    try:
        await asyncio.to_thread(
            app_check.verify_token,
            x_firebase_app_check,
        )
    except ValueError as error:
        raise InvalidAppCheckTokenError() from error
