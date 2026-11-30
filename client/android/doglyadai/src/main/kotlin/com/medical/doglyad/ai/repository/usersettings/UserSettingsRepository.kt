package com.medical.doglyad.ai.repository

import com.medical.doglyad.ai.database.DDatabaseInterface
import com.medical.doglyad.ai.domain.ReportEmail
import com.medical.doglyad.ai.network.DHttpClientInterface
import kotlinx.serialization.json.Json

class UserSettingsRepository
constructor(
    private val database: DDatabaseInterface,
    private val httpClient: DHttpClientInterface,
    private val json: Json,
) : UserSettingsRepositoryInterface {
    override suspend fun getIsPhotoRemarks(): Boolean = database.getIsPhotoRemarks()

    override suspend fun setIsPhotoRemarks(
        isEnabled: Boolean,
    ) =
        database.setIsPhotoRemarks(
            isEnabled,
        )

    override suspend fun getIsDescriptionRemarks(): Boolean = database.getIsDescriptionRemarks()

    override suspend fun setIsDescriptionRemarks(
        isEnabled: Boolean,
    ) =
        database.setIsDescriptionRemarks(
            isEnabled,
        )

    override suspend fun getIsRemarksVisible(): Boolean = database.getIsRemarksVisible()

    override suspend fun setIsRemarksVisible(
        isVisible: Boolean,
    ) =
        database.setIsRemarksVisible(
            isVisible,
        )

    override suspend fun getUserEmail(): String? = database.getUserEmail()

    override suspend fun setUserEmail(
        email: String?,
    ) =
        database.setUserEmail(
            email,
        )

    override suspend fun getIsNeedPatientConsent(): Boolean = database.getIsNeedPatientConsent()

    override suspend fun setIsNeedPatientConsent(
        isNeedPatientConsent: Boolean,
    ) =
        database.setIsNeedPatientConsent(
            isNeedPatientConsent,
        )

    override suspend fun getIsRecommendationsIncluded(): Boolean =
        database.getIsRecommendationsIncluded()

    override suspend fun setIsRecommendationsIncluded(
        isIncluded: Boolean,
    ) =
        database.setIsRecommendationsIncluded(
            isIncluded,
        )

    override suspend fun sendEmail(
        email: ReportEmail,
    ) {
        httpClient.post(
            endPoint = sendEmailEndpoint,
            body =
                json.encodeToString(
                    email,
                ),
        )
    }

    companion object {
        private const val sendEmailEndpoint = "/send_report_email"
    }
}
