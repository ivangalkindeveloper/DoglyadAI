package com.medical.doglyad.ai.database

interface DDatabaseUserSettingsInterface {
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
        value: String?,
    )

    suspend fun getIsNeedPatientConsent(): Boolean

    suspend fun setIsNeedPatientConsent(
        isNeedPatientConsent: Boolean,
    )

    suspend fun getIsRecommendationsIncluded(): Boolean

    suspend fun setIsRecommendationsIncluded(
        isIncluded: Boolean,
    )
}
