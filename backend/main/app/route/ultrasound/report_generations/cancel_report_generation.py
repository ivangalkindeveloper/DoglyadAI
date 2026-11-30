from __future__ import annotations

from typing import Annotated
from uuid import UUID

from fastapi import APIRouter, Depends

from app.core.application.service_dependencies import ServiceDependencies
from app.core.billing.billing_dependencies import BillingDependencies
from app.model.ultrasound.ultrasound_report_generation_response import UltrasoundReportGenerationResponse
from app.service.report.report_generation_jobs import ReportGenerationJobs

router = APIRouter()


@router.post(
    "/{generation_id}/cancel",
    response_model=UltrasoundReportGenerationResponse,
)
async def cancel_report_generation(
    generation_id: UUID,
    owner: Annotated[
        str,
        Depends(
            BillingDependencies.owner,
        ),
    ],
    jobs: Annotated[
        ReportGenerationJobs,
        Depends(
            ServiceDependencies.report_jobs,
        ),
    ],
) -> UltrasoundReportGenerationResponse:
    return await jobs.store.cancel(
        owner,
        str(
            generation_id,
        ),
    )
