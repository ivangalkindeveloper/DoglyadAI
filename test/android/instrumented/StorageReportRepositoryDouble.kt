package com.medical.doglyad.ai.tests

import com.medical.doglyad.ai.repository.UltrasoundReportRepositoryInterface

class StorageReportRepositoryDouble
constructor(
    private val delegate:
        UltrasoundReportRepositoryInterface,
    private val onClear: suspend (Boolean) -> Unit,
) : UltrasoundReportRepositoryInterface by delegate {
    override suspend fun clearAllReports() {
        onClear(
            false,
        )
        delegate.clearAllReports()
    }

    override suspend fun clearAll() {
        onClear(
            true,
        )
        delegate.clearAll()
    }
}
