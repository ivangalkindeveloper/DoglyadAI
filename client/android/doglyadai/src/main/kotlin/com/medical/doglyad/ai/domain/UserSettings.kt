package com.medical.doglyad.ai.domain

import com.medical.doglyad.ai.neuralmodel.*
import kotlinx.serialization.Serializable

@Serializable
data class UserSettings
constructor(
    val email: String?,
    val isNeedPatientConsent: Boolean = true,
    val isRecommendationsIncluded: Boolean,
    val isPhotoRemarks: Boolean,
    val isDescriptionRemarks: Boolean,
    val isRemarksVisible: Boolean,
) {
    companion object {
        val initial =
            UserSettings(
                email = null,
                isRecommendationsIncluded = true,
                isPhotoRemarks = true,
                isDescriptionRemarks = true,
                isRemarksVisible = true,
            )
    }
}
