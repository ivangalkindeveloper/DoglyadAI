package com.medical.doglyad.ai.database

interface DDatabaseLegalInterface {
    suspend fun getAcceptedLegalDocumentDate(): String?

    suspend fun getLegalAcceptedAt(): String?

    suspend fun setAcceptedLegal(
        documentDate: String,
        acceptedAt: String,
    )
}
