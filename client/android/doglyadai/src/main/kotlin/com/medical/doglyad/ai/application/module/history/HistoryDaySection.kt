package com.medical.doglyad.ai.module.history

import com.medical.doglyad.ai.domain.UltrasoundExaminationReport
import java.time.LocalDate

data class HistoryDaySection
constructor(
    val day: LocalDate,
    val title: String,
    val reports: List<UltrasoundExaminationReport>,
) {
    val id: LocalDate
        get() = day
}
