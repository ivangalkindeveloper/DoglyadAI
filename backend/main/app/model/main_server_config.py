from __future__ import annotations

from pydantic import BaseModel, ConfigDict, Field

from app.model.billing.billing_service_config import BillingServiceConfig
from app.model.email_config import EmailConfig
from app.model.endpoint_config import EndpointConfig
from app.model.http_client_config import HttpClientConfig
from app.model.speech.t_one_config import TOneConfig
from app.model.ultrasound.ultrasound_report_generation_config import UltrasoundReportGenerationConfig
from app.model.ultrasound.ultrasound_voice_form_parsing_config import UltrasoundVoiceFormParsingConfig


class MainServerConfig(BaseModel):
    model_config = ConfigDict(
        extra="forbid",
        frozen=True,
    )

    report_generation: UltrasoundReportGenerationConfig = Field(
        default_factory=UltrasoundReportGenerationConfig,
    )
    speech: TOneConfig = Field(
        default_factory=TOneConfig,
    )
    endpoints: dict[str, EndpointConfig]
    billing: BillingServiceConfig
    inference: HttpClientConfig
    email: EmailConfig
    voice_form_parsing: UltrasoundVoiceFormParsingConfig
    max_image_bytes: int = Field(
        gt=0,
    )
    default_max_body_bytes: int = Field(
        gt=0,
    )
