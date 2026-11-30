package com.medical.doglyad.ai.domain

import com.medical.doglyad.ai.neuralmodel.*
import kotlinx.serialization.Serializable

@Serializable
data class BillingProductResponse
constructor(
    val id: String,
    val entitlement: SubscriptionType,
    val period: SubscriptionPeriod,
    val price: BillingPrice,
    val title: String,
    val priceTemplate: String,
)
