from __future__ import annotations

import json
from typing import Any

from pydantic import BaseModel, ConfigDict, Field, PrivateAttr

from app.model.generation_image import GenerationImage


def _parse_structured_output(
    value: str,
) -> dict[str, Any]:
    if (
        len(
            value.encode(
                "utf-8",
            ),
        )
        > 131072
    ):
        raise ValueError(
            "structuredOutput exceeds the schema size limit",
        )
    try:
        schema = json.loads(
            value,
        )
    except (json.JSONDecodeError, RecursionError) as error:
        raise ValueError(
            "structuredOutput must contain valid JSON",
        ) from error
    if not isinstance(
        schema,
        dict,
    ):
        raise ValueError(
            "structuredOutput must contain a JSON object",
        )
    pending: list[tuple[Any, int]] = [(schema, 1)]
    count = 0
    while pending:
        node, depth = pending.pop()
        count += 1
        if count > 4096 or depth > 32:
            raise ValueError(
                "structuredOutput exceeds the schema complexity limit",
            )
        if isinstance(
            node,
            dict,
        ):
            pending.extend(
                ((child, depth + 1) for child in node.values()),
            )
        elif isinstance(
            node,
            list,
        ):
            pending.extend(
                ((child, depth + 1) for child in node),
            )
    return schema


class GenerationRequest(BaseModel):
    """A model-agnostic generation request sent by the coordinating service."""

    model_config = ConfigDict(
        frozen=True,
    )
    _schema: dict[str, Any] | None = PrivateAttr(
        default=None,
    )
    modelId: str
    prompt: str
    systemPrompt: str | None = None
    structuredOutput: str | None = Field(
        default=None,
        min_length=2,
    )
    images: list[GenerationImage] | None = None
    temperature: float | None = Field(
        default=None,
        ge=0.0,
        le=2.0,
    )
    maxTokens: int | None = Field(
        default=None,
        gt=0,
        le=4096,
    )
    repetitionPenalty: float | None = Field(
        default=None,
        gt=0.0,
        le=2.0,
    )

    def model_post_init(
        self,
        context: Any,
    ) -> None:
        if self.structuredOutput is not None:
            self._schema = _parse_structured_output(
                self.structuredOutput,
            )

    def structured_output_schema(
        self,
    ) -> dict[str, Any] | None:
        return self._schema
