package com.medical.doglyad.ai.repository

import com.medical.doglyad.ai.domain.ReportEmail

interface UserSettingsRepositoryInterface {
    suspend fun getIsPhotoRemarks(): Boolean

    suspend fun setIsPhotoRemarks(
        isEnabled: Boolean,
    )

    suspend fun getIsDescriptionRemarks(): Boolean

    suspend fun setIsDescriptionRemarks(
        isEnabled: Boolean,
    )

    suspend fun getIsRemarksVisible(): Boolean

    suspend fun setIsRemarksVisible(
        isVisible: Boolean,
    )

    suspend fun getUserEmail(): String?

    suspend fun setUserEmail(
        email: String?,
    )

    suspend fun getIsNeedPatientConsent(): Boolean

    suspend fun setIsNeedPatientConsent(
        isNeedPatientConsent: Boolean,
    )

    suspend fun getIsRecommendationsIncluded(): Boolean

    suspend fun setIsRecommendationsIncluded(
        isIncluded: Boolean,
    )

    suspend fun sendEmail(
        email: ReportEmail,
    )
}
