from __future__ import annotations

import re
from typing import Any

import pytest
from fastapi import FastAPI
from fastapi.routing import APIRoute
from pydantic import TypeAdapter, ValidationError

from app.model.ultrasound.ultrasound_examination_ready_made_template_response import (
    UltrasoundExaminationReadyMadeTemplateResponse,
)
from app.model.ultrasound.ultrasound_voice_form_parse_response import UltrasoundVoiceFormParseResponse


def _assert_camel_case_properties(
    value: Any,
) -> None:
    if isinstance(
        value,
        dict,
    ):
        for name in value.get(
            "properties",
            {},
        ):
            assert re.fullmatch(
                r"[a-z][a-zA-Z0-9]*",
                name,
            ), name
        for nested in value.values():
            _assert_camel_case_properties(
                nested,
            )
    elif isinstance(
        value,
        list,
    ):
        for nested in value:
            _assert_camel_case_properties(
                nested,
            )


def test_every_modeled_http_response_has_camel_case_properties(
    app: FastAPI,
) -> None:
    for route in app.routes:
        if (
            isinstance(
                route,
                APIRoute,
            )
            and route.response_model is not None
        ):
            _assert_camel_case_properties(
                TypeAdapter(
                    route.response_model,
                ).json_schema(),
            )


@pytest.mark.parametrize(
    "field",
    ["id", "examinationType", "title", "content"],
)
@pytest.mark.parametrize(
    "blank",
    ["", " ", "\n\t"],
)
def test_template_responses_reject_blank_required_text(
    field: str,
    blank: str,
) -> None:
    data = {"id": "template", "examinationType": "type", "title": "Title", "content": "Content"}
    data[field] = blank
    with pytest.raises(
        ValidationError,
    ):
        UltrasoundExaminationReadyMadeTemplateResponse.model_validate(
            data,
        )


def test_voice_response_uses_field_id_camel_case_without_alias() -> None:
    proposal = {"fieldId": "patient_weight_kg", "value": 72, "evidence": "weight 72", "accuracy": "full"}
    result = UltrasoundVoiceFormParseResponse.model_validate(
        {"proposals": [proposal]},
    )
    assert result.model_dump(
        mode="json",
    ) == {"proposals": [proposal]}
    proposal["field_id"] = proposal.pop(
        "fieldId",
    )
    with pytest.raises(
        ValidationError,
    ):
        UltrasoundVoiceFormParseResponse.model_validate(
            {"proposals": [proposal]},
        )


@pytest.mark.parametrize(
    "field",
    ["value", "evidence"],
)
def test_voice_response_rejects_blank_required_text(
    field: str,
) -> None:
    proposal: dict[str, Any] = {
        "fieldId": "patient_name",
        "value": "Patient",
        "evidence": "patient Patient",
        "accuracy": "full",
    }
    proposal[field] = " \n "
    with pytest.raises(
        ValidationError,
    ):
        UltrasoundVoiceFormParseResponse.model_validate(
            {"proposals": [proposal]},
        )
