package com.medical.doglyad.ai.tests

import com.medical.doglyad.ai.repository.SharedRepositoryInterface

class LegalSharedRepositoryDouble
constructor(
    private val delegate: SharedRepositoryInterface,
    private val saveConsent: suspend (String) -> Unit,
) : SharedRepositoryInterface by delegate {
    override suspend fun acceptLegal(
        documentDate: String,
    ) {
        saveConsent(
            documentDate,
        )
    }
}
