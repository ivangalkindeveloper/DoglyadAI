from __future__ import annotations

from datetime import datetime

from app.model.non_blank_string import NonBlankString
from app.model.ultrasound.ultrasound_examination_report import UltrasoundExaminationReport


class UltrasoundExaminationModelReportResponse(UltrasoundExaminationReport):
    date: datetime
    modelId: NonBlankString
