from __future__ import annotations

from app.core.localization.language_code import LanguageCode
from app.model.settings_ai import SettingsAI
from app.model.ultrasound.ultrasound_examination_data import UltrasoundExaminationData


class FakePromptFactory:
    def __init__(
        self,
        language_code: LanguageCode,
        configuration: object,
    ) -> None:
        assert language_code is LanguageCode.EN

    def system_prompt(
        self,
        settings: SettingsAI,
        is_recommendations_included: bool,
        is_photo_remarks: bool,
        is_description_remarks: bool,
        structured_output: str,
    ) -> str:
        assert settings.selectedNeuralModelId == "google/medgemma-2-E4B-it"
        assert is_recommendations_included is True
        assert is_photo_remarks is False
        assert is_description_remarks is True
        return "system prompt"

    def build_prompt(
        self,
        examination: UltrasoundExaminationData,
        examination_title: str,
        template: str | None = None,
    ) -> str:
        assert examination.examinationNumber == "Examination#0"
        assert examination.patientName == "Patient"
        assert examination.patientComplaints == "Complaint"
        assert examination_title == "Echocardiography"
        assert template == "Template"
        return "user prompt"
