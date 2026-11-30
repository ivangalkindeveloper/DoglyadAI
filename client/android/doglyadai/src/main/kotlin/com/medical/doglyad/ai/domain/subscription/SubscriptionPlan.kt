package com.medical.doglyad.ai.domain

import com.medical.doglyad.ai.neuralmodel.*
import kotlinx.serialization.Serializable

@Serializable
data class SubscriptionPlan
constructor(
    val id: String,
    val source: SubscriptionSource,
    val type: SubscriptionType,
    val period: SubscriptionPeriod,
    val title: String,
    val price: String,
    val oldPrice: String? = null,
    val billingPrice: BillingPrice? = null,
)
