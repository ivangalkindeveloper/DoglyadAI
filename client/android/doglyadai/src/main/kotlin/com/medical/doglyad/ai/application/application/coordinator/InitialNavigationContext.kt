package com.medical.doglyad.ai.application.coordinator

import com.medical.doglyad.ai.domain.ApplicationConfig
import com.medical.doglyad.ai.domain.SubscriptionStatus
import java.time.Instant

data class InitialNavigationContext
constructor(
    val applicationConfig: ApplicationConfig,
    val isOnBoardingCompleted: Boolean,
    val selectedUltrasoundExaminationTypeId: String?,
    val acceptedLegalDocumentDate: Instant?,
    val conclusionsCount: Int,
    val subscriptionStatus: SubscriptionStatus?,
)
