package com.medical.doglyad.ai.tests

import com.medical.doglyad.ai.domain.UltrasoundExaminationReport
import com.medical.doglyad.ai.repository.UltrasoundReportRepositoryInterface

class HistoryReportRepositoryDouble
constructor(
    private val delegate:
        UltrasoundReportRepositoryInterface,
    private val read:
        suspend (Int, Int) -> List<
                UltrasoundExaminationReport
            >,
) : UltrasoundReportRepositoryInterface by delegate {
    override suspend fun getReports(
        limit: Int,
        offset: Int,
    ): List<UltrasoundExaminationReport> =
        read(
            limit,
            offset,
        )
}
