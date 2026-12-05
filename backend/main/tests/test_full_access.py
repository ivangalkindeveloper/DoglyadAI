from __future__ import annotations

import asyncio
from dataclasses import replace
from pathlib import Path
from uuid import uuid4

import pytest
from pydantic import ValidationError
from sqlalchemy import func, select

from app.core.configuration.configuration import Configuration
from app.core.localization.language_code import LanguageCode
from app.database.billing_usage_db import BillingUsageDB
from app.error.billing_purchase_error import BillingPurchaseError
from app.model.subscription_mode import SubscriptionMode
from app.model.subscription_mode_type import SubscriptionModeType
from app.model.subscription_tier import SubscriptionTier
from app.model.ultrasound.ultrasound_examination_request import UltrasoundExaminationRequest
from tests.support.billing.billing_test_context import BillingTestContext


def test_full_access_needs_no_paid_period_or_quota(
    tmp_path: Path,
    configuration: Configuration,
) -> None:
    configuration = replace(
        configuration,
        subscription_mode=SubscriptionMode(
            type=SubscriptionModeType.FULL_ACCESS,
            tier=SubscriptionTier.PRO,
        ),
    )

    async def run() -> None:
        async with BillingTestContext(
            tmp_path,
            configuration,
        ) as ctx:
            owner = str(
                (await ctx.service.register()).ownerId,
            )
            for feature in ("formCompletionViaMicrophone", "sendingReportByEmail", "settingsAI"):
                await ctx.service.require_feature(
                    owner,
                    feature,
                )
            body = UltrasoundExaminationRequest.model_validate(
                {
                    "settingsAI": {"isMarkdown": True},
                    "examinationData": {
                        "ultrasoundExaminationTypeId": "bladder",
                        "examinationNumber": "1",
                        "patientName": "Test",
                        "patientGender": "female",
                        "patientDateOfBirth": "1990-01-01T00:00:00Z",
                        "examinationDescription": "test",
                        "isPatientPreparedForExamination": True,
                        "isPatientConsent": True,
                        "photos": [],
                    },
                },
            )
            await ctx.service.require_report(
                owner,
                body,
            )
            for _ in range(
                configuration.application["entitlements"]["pro"]["requestCountPerDay"] + 1,
            ):
                await ctx.service.reserve(
                    owner,
                    str(
                        uuid4(),
                    ),
                )
            async with ctx.database.session() as session:
                assert (
                    await session.scalar(
                        select(
                            func.count(),
                        ).select_from(
                            BillingUsageDB,
                        ),
                    )
                    == 0
                )
            assert (
                await ctx.service.status(
                    owner,
                )
                is None
            )
            with pytest.raises(
                BillingPurchaseError,
            ):
                await ctx.checkout.prepare(
                    owner,
                    "monthly",
                    LanguageCode.EN,
                    legal_date=configuration.legal_date,
                )
            assert not ctx.requests

    asyncio.run(
        run(),
    )


@pytest.mark.parametrize(
    "value",
    [
        {"type": "fullAccess"},
        {"type": "standard", "tier": "pro"},
        {"type": "standard", "tier": "base"},
        {"type": "fullAccess", "tier": "base"},
    ],
)
def test_invalid_subscription_modes(
    value: dict[str, str],
) -> None:
    with pytest.raises(
        ValidationError,
    ):
        SubscriptionMode.model_validate(
            value,
        )
