package com.medical.doglyad.ai.tests

import com.medical.doglyad.ai.repository.UltrasoundReportRepositoryInterface

class MenuReportRepositoryDouble
constructor(
    private val delegate:
        UltrasoundReportRepositoryInterface,
    private val readCount: suspend () -> Int,
) : UltrasoundReportRepositoryInterface by delegate {
    override suspend fun getReportsCount(): Int = readCount()
}
