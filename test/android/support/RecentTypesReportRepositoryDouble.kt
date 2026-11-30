package com.medical.doglyad.ai.tests

import com.medical.doglyad.ai.repository.UltrasoundReportRepositoryInterface

class RecentTypesReportRepositoryDouble
constructor(
    private val delegate:
        UltrasoundReportRepositoryInterface,
    private val readRecent: suspend () -> List<String>,
    private val recordRecent: suspend (String) -> Unit,
) : UltrasoundReportRepositoryInterface by delegate {
    override suspend fun getRecentExaminationTypeIds(): List<String> = readRecent()

    override suspend fun recordRecentExaminationTypeId(
        id: String,
    ) {
        recordRecent(
            id,
        )
    }
}
