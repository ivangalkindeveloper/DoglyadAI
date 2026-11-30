package com.medical.doglyad.ai.domain

import com.medical.doglyad.ai.neuralmodel.*
import kotlinx.serialization.Serializable

@Serializable
enum class SubscriptionPeriod {
    annual,
    sixMonth,
    monthly,
    weekly,
}
