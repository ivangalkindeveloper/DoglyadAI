package com.medical.doglyad.ai.repository

interface SharedRepositoryInterface {
    suspend fun isOnBoardingCompleted(): Boolean

    suspend fun setOnBoardingCompleted(
        isCompleted: Boolean,
    )

    suspend fun getAcceptedLegalDocumentDate(): String?

    suspend fun getLegalAcceptedAt(): String?

    suspend fun acceptLegal(
        documentDate: String,
    )
}
