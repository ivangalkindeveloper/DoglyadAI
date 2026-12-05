package com.medical.doglyad.ai.domain

import kotlinx.serialization.Serializable

@Serializable
data class SubscriptionMode
constructor(
    val type: Mode,
    val tier: SubscriptionType? = null,
) {
    @Serializable
    enum class Mode {
        standard,
        fullAccess,
    }

    init {
        require(
            (type == Mode.standard && tier == null) ||
                (type == Mode.fullAccess &&
                    tier == SubscriptionType.pro),
        )
    }

    val isFullAccess: Boolean
        get() = type == Mode.fullAccess

    fun availability(
        feature: SubscriptionPaidFeature,
        status: SubscriptionStatus?,
    ): SubscriptionFeatureAvailability =
        if (isFullAccess) SubscriptionFeatureAvailability.available
        else
            status?.availability(
                feature,
            ) ?: SubscriptionFeatureAvailability.unavailable
}
