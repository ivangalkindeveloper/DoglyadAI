from __future__ import annotations

from collections.abc import Iterable
from ipaddress import IPv4Address, IPv4Network
from pathlib import Path
from typing import Any, Self

from pydantic import AnyHttpUrl, Field, field_validator, model_validator
from pydantic_settings import BaseSettings, SettingsConfigDict

from app.model.non_blank_string import NonBlankString


class Variables(BaseSettings):
    model_config = SettingsConfigDict(
        extra="ignore",
    )

    log_dir: Path | None = None
    log_retention_days: int = 365
    firebase_credentials_path: Path | None = None
    main_tailscale_ips: frozenset[IPv4Address] = Field(
        min_length=1,
    )
    served_model_id: NonBlankString | None = None
    vllm_endpoints: dict[NonBlankString, AnyHttpUrl] | None = None
    vllm_base_url: AnyHttpUrl = AnyHttpUrl(
        "http://vllm:8000",
    )
    config_dir: Path | None = None

    @property
    def model_endpoints(
        self,
    ) -> dict[str, str]:
        if self.vllm_endpoints is not None:
            return {
                model_id: str(
                    url,
                ).rstrip(
                    "/",
                )
                for model_id, url in self.vllm_endpoints.items()
            }
        if self.served_model_id is None:
            raise ValueError(
                "An inference model configuration is required",
            )
        return {
            self.served_model_id: str(
                self.vllm_base_url,
            ).rstrip(
                "/",
            )
        }

    @property
    def configuration_directory(
        self,
    ) -> Path:
        return (
            self.config_dir
            or Path(
                __file__,
            )
            .resolve()
            .parents[2]
            / "config"
        )

    @field_validator(
        "main_tailscale_ips",
    )
    @classmethod
    def validate_main_addresses(
        cls,
        addresses: frozenset[IPv4Address],
    ) -> frozenset[IPv4Address]:
        network = IPv4Network(
            "100.64.0.0/10",
        )
        if any(
            (address not in network for address in addresses),
        ):
            raise ValueError(
                "MAIN_TAILSCALE_IPS must contain individual main node Tailscale IPv4 addresses",
            )
        return addresses

    @field_validator(
        "served_model_id",
        mode="before",
    )
    @classmethod
    def clear_empty_model_id(
        cls,
        value: Any,
    ) -> Any:
        return None if value == "" else value

    @model_validator(
        mode="after",
    )
    def validate_model_routes(
        self,
    ) -> Self:
        urls: Iterable[AnyHttpUrl]
        if self.vllm_endpoints is not None:
            if not self.vllm_endpoints or self.served_model_id is not None:
                raise ValueError(
                    "Set nonempty VLLM_ENDPOINTS and clear SERVED_MODEL_ID",
                )
            urls = self.vllm_endpoints.values()
        else:
            if self.served_model_id is None:
                raise ValueError(
                    "Set SERVED_MODEL_ID or VLLM_ENDPOINTS",
                )
            urls = [self.vllm_base_url]
        for url in urls:
            if (
                url.username is not None
                or url.password is not None
                or url.query is not None
                or url.fragment is not None
            ):
                raise ValueError(
                    "vLLM URLs must not contain credentials, query strings or fragments",
                )
        return self
