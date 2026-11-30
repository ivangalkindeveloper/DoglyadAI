package com.medical.doglyad.ai.domain

import com.medical.doglyad.ai.neuralmodel.*
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
enum class SubscriptionFeatureAvailability {
    @SerialName(
        "Unavailable",
    )
    unavailable,
    @SerialName(
        "Offered",
    )
    offered,
    @SerialName(
        "Available",
    )
    available,
}
