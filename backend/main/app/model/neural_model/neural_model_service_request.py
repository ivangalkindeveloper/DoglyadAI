from __future__ import annotations

from dataclasses import dataclass, field

from app.core.localization.language_code import LanguageCode
from app.model.neural_model.neural_model_service_operation import NeuralModelServiceOperation
from app.model.ultrasound.ultrasound_examination_scan_photo import UltrasoundExaminationScanPhoto


@dataclass(
    frozen=True,
)
class NeuralModelServiceRequest:
    """Inputs prepared by the main backend for one model-service operation."""

    operation: NeuralModelServiceOperation
    language_code: LanguageCode
    model_id: str
    system_prompt: str
    prompt: str
    structured_output: str
    temperature: float | None = None
    max_tokens: int | None = None
    repetition_penalty: float | None = None
    photos: list[UltrasoundExaminationScanPhoto] = field(
        default_factory=list,
    )
    app_check_token: str | None = None
    request_id: str | None = None
    report_measurements: tuple[str, ...] = ()
