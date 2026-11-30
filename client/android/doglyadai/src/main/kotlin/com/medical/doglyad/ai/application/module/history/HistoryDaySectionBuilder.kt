package com.medical.doglyad.ai.module.history

import com.medical.doglyad.ai.domain.UltrasoundExaminationReport
import com.medical.doglyad.ai.utility.extension.localizedDayTitle
import java.time.Instant
import java.time.ZoneId
import java.util.Locale

class HistoryDaySectionBuilder
constructor(
    private val calendar: ZoneId = ZoneId.systemDefault(),
    private val locale: Locale = Locale.getDefault(),
    private val todayTitle: String,
    private val yesterdayTitle: String,
) {
    fun appending(
        reports: List<UltrasoundExaminationReport>,
        to: List<HistoryDaySection>,
        relativeTo: Instant = Instant.now(),
    ): List<HistoryDaySection> {
        val sections = to.toMutableList()
        for (report in reports) {
            val day =
                Instant.parse(
                        report.date,
                    )
                    .atZone(
                        calendar,
                    )
                    .toLocalDate()
            val last = sections.lastOrNull()
            if (last?.day == day) {
                sections[sections.lastIndex] =
                    last.copy(
                        reports = last.reports + report,
                    )
            } else {
                sections +=
                    HistoryDaySection(
                        day,
                        day.localizedDayTitle(
                            todayTitle,
                            yesterdayTitle,
                            relativeTo,
                            calendar,
                            locale,
                        ),
                        listOf(
                            report,
                        ),
                    )
            }
        }
        return sections
    }
}
