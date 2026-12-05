from __future__ import annotations

from enum import StrEnum


class HttpHeader(StrEnum):
    APP_PLATFORM = "X-App-Platform"
    APP_VERSION = "X-App-Version"
    ACCEPT_LANGUAGE = "Accept-Language"
    AUTHORIZATION = "Authorization"
    CONTENT_LANGUAGE = "Content-Language"
    CONTENT_TYPE = "Content-Type"
    VARY = "Vary"
    FIREBASE_APP_CHECK = "X-Firebase-AppCheck"
    REQUEST_ID = "X-Request-ID"
