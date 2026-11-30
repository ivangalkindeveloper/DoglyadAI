package com.medical.doglyad.ai.database

sealed class DDatabaseError constructor() : Exception() {
    class ExaminationReportNotFound constructor() : DDatabaseError()
}
