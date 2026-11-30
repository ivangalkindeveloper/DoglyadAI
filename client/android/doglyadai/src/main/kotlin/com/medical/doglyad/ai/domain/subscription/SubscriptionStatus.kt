package com.medical.doglyad.ai.domain

import com.medical.doglyad.ai.neuralmodel.*
import kotlinx.serialization.Serializable

@Serializable
data class SubscriptionStatus
constructor(
    val planId: String,
    val type: SubscriptionType,
    val entitlement: SubscriptionEntitlement,
    val availableCountPerDay: Int,
    val source: SubscriptionSource? = null,
    val expiresAt: String? = null,
    val isAutoRenewing: Boolean = false,
) {
    val requestCountPerDay: Int
        get() = entitlement.requestCountPerDay

    private val formCompletionViaMicrophone: SubscriptionFeatureAvailability
        get() = entitlement.formCompletionViaMicrophone

    private val sendingReportByEmail: SubscriptionFeatureAvailability
        get() = entitlement.sendingReportByEmail

    private val settingsAI: SubscriptionFeatureAvailability
        get() = entitlement.settingsAI

    val isReportGenerationSettingsAvailable: Boolean
        get() =
            when (type) {
                SubscriptionType.base -> false
                SubscriptionType.pro ->
                    when (settingsAI) {
                        SubscriptionFeatureAvailability.available -> true
                        SubscriptionFeatureAvailability.offered,
                        SubscriptionFeatureAvailability.unavailable -> false
                    }
            }

    fun availability(
        feature: SubscriptionPaidFeature,
    ): SubscriptionFeatureAvailability =
        when (feature) {
            SubscriptionPaidFeature.settingsAI -> settingsAI
            SubscriptionPaidFeature.formCompletionViaMicrophone -> formCompletionViaMicrophone
            SubscriptionPaidFeature.sendingReportByEmail -> sendingReportByEmail
        }
}
