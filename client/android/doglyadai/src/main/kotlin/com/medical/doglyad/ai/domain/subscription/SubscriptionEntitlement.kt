package com.medical.doglyad.ai.domain

import com.medical.doglyad.ai.neuralmodel.*
import kotlinx.serialization.Serializable

@Serializable
data class SubscriptionEntitlement
constructor(
    val requestCountPerDay: Int,
    val formCompletionViaMicrophone:
        SubscriptionFeatureAvailability,
    val sendingReportByEmail:
        SubscriptionFeatureAvailability,
    val settingsAI: SubscriptionFeatureAvailability,
)
