package com.medical.doglyad.ai.tests

import com.medical.doglyad.ai.domain.UltrasoundExaminationReport
import com.medical.doglyad.ai.utility.mock.UltrasoundExaminationReportPreviewFactory
import java.time.LocalDate
import java.time.ZoneId
import java.util.Locale

object HistoryRegressionFixture {
    suspend fun seed(
        write: suspend (UltrasoundExaminationReport) -> Unit,
    ) {
        val zone = ZoneId.systemDefault()
        val today =
            LocalDate.now(
                zone,
            )
        for (index in 1..41) {
            val day =
                when {
                    index >= 28 -> today
                    index >= 14 ->
                        today.minusDays(
                            1,
                        )
                    else ->
                        LocalDate.of(
                            2020,
                            1,
                            2,
                        )
                }
            val number =
                String.format(
                    Locale.ROOT,
                    "%03d",
                    index,
                )
            val date =
                day.atStartOfDay(
                        zone,
                    )
                    .toInstant()
                    .plusSeconds(
                        3600L + index,
                    )
            val sample =
                UltrasoundExaminationReportPreviewFactory
                    .makeReport(
                        date,
                        "History $number",
                    )
            write(
                sample.copy(
                    id =
                        "00000000-0000-4000-8000-" +
                            String.format(
                                Locale.ROOT,
                                "%012d",
                                index,
                            ),
                    examinationData =
                        sample.examinationData.copy(
                            examinationNumber =
                                "HISTORY-$number",
                        ),
                ),
            )
        }
    }
}
