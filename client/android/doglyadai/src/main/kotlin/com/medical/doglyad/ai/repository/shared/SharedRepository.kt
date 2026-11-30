package com.medical.doglyad.ai.repository

import com.medical.doglyad.ai.database.DDatabaseInterface

class SharedRepository
constructor(
    private val database: DDatabaseInterface,
) : SharedRepositoryInterface {
    override suspend fun isOnBoardingCompleted(): Boolean = database.getOnBoardingCompleted()

    override suspend fun setOnBoardingCompleted(
        isCompleted: Boolean,
    ) =
        database.setOnBoardingCompleted(
            isCompleted,
        )

    override suspend fun getAcceptedLegalDocumentDate(): String? =
        database.getAcceptedLegalDocumentDate()

    override suspend fun getLegalAcceptedAt(): String? = database.getLegalAcceptedAt()

    override suspend fun acceptLegal(
        documentDate: String,
    ) =
        database.setAcceptedLegal(
            documentDate,
            java.time.Instant.now().toString(),
        )
}
