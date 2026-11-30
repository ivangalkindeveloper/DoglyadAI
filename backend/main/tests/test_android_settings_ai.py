from __future__ import annotations

import pytest
from pydantic import ValidationError

from app.model.settings_ai import SettingsAI
from app.model.transcriber_type import TranscriberType
from app.model.transcript_parser_type import TranscriptParserType


def test_android_engine_names_are_part_of_the_shared_settings_contract() -> None:
    settings = SettingsAI.model_validate(
        {"transcriberType": "speechRecognizer", "transcriptParserType": "geminiNano"},
    )
    assert settings.transcriberType == TranscriberType.SPEECH_RECOGNIZER
    assert settings.transcriptParserType == TranscriptParserType.GEMINI_NANO
    assert (
        settings.model_dump(
            mode="json",
        )["transcriptParserType"]
        == "geminiNano"
    )


def test_unknown_parser_is_rejected_instead_of_selecting_server() -> None:
    with pytest.raises(
        ValidationError,
    ):
        SettingsAI.model_validate(
            {"transcriberType": "speechRecognizer", "transcriptParserType": "unknown"},
        )
