from __future__ import annotations

from typing import Any

import pytest
from fastapi import FastAPI
from fastapi.testclient import TestClient
from pydantic import ValidationError

from app.model.ultrasound.ultrasound_examination_data import UltrasoundExaminationData
from app.service.report.report_generation_jobs import ReportGenerationJobs


@pytest.fixture
def examination() -> dict[str, Any]:
    return {
        "ultrasoundExaminationTypeId": "bladder",
        "photos": [],
        "examinationNumber": "TEST-1",
        "patientName": "Test Patient",
        "patientGender": "female",
        "patientDateOfBirth": "1990-01-01T00:00:00Z",
        "examinationDescription": "Synthetic examination",
        "isPatientPreparedForExamination": True,
        "isPatientConsent": True,
    }


@pytest.mark.parametrize(
    "is_patient_consent",
    [False, True],
)
def test_patient_consent_round_trip_is_explicit(
    examination: dict[str, Any],
    is_patient_consent: bool,
) -> None:
    examination["isPatientConsent"] = is_patient_consent
    value = UltrasoundExaminationData.model_validate(
        examination,
    )
    assert value.isPatientConsent is is_patient_consent
    assert value.model_dump()["isPatientConsent"] is is_patient_consent


def test_patient_consent_cannot_be_invented_for_a_missing_value(
    examination: dict[str, Any],
) -> None:
    examination.pop(
        "isPatientConsent",
    )
    with pytest.raises(
        ValidationError,
    ):
        UltrasoundExaminationData.model_validate(
            examination,
        )


@pytest.mark.parametrize(
    "gender",
    ["male", "female"],
)
@pytest.mark.parametrize(
    "measurement",
    [None, 0.1, 65, 170.5],
)
def test_supported_gender_and_positive_optional_measurements(
    examination: dict[str, Any],
    gender: str,
    measurement: float | None,
) -> None:
    examination.update(
        patientGender=gender,
        patientHeight=measurement,
        patientWeight=measurement,
    )
    value = UltrasoundExaminationData.model_validate(
        examination,
    )
    assert value.patientGender == gender
    assert value.patientHeight == measurement
    assert value.patientWeight == measurement


@pytest.mark.parametrize(
    "field",
    ["patientHeight", "patientWeight"],
)
@pytest.mark.parametrize(
    "value",
    [
        0,
        -1,
        float(
            "nan",
        ),
        float(
            "inf",
        ),
        float(
            "-inf",
        ),
        True,
        "170",
    ],
)
def test_measurements_reject_non_positive_non_finite_and_non_numeric_values(
    examination: dict[str, Any],
    field: str,
    value: object,
    report_jobs: ReportGenerationJobs,
) -> None:
    examination[field] = value
    with pytest.raises(
        ValidationError,
    ) as raised:
        UltrasoundExaminationData.model_validate(
            examination,
        )
    assert raised.value.errors()[0]["loc"] == (field,)


@pytest.mark.parametrize(
    "field,value",
    [("patientGender", "unknown"), ("patientHeight", -1), ("patientWeight", 0)],
)
def test_invalid_examination_returns_field_error_before_generation(
    app: FastAPI,
    examination: dict[str, Any],
    field: str,
    value: object,
    report_jobs: ReportGenerationJobs,
) -> None:
    examination[field] = value
    client = TestClient(
        app,
    )
    try:
        response = client.post(
            "/v1/ultrasound/report_generations",
            json={
                "requestId": "00000000-0000-0000-0000-000000000001",
                "examination": {
                    "settingsAI": {},
                    "examinationData": examination,
                    "isRecommendationsIncluded": False,
                    "isPhotoRemarks": False,
                    "isDescriptionRemarks": False,
                },
            },
        )
    finally:
        client.close()
    assert response.status_code == 422
    assert response.json()["code"] == "invalidRequest"
    assert response.json()["fields"][0]["location"] == ["body", "examination", "examinationData", field]
    report_jobs.store.create.assert_not_called()
