package com.medical.doglyad.ai.domain

import com.medical.doglyad.ai.neuralmodel.*
import kotlinx.serialization.Serializable

@Serializable
data class BillingProductsResponse
constructor(
    val products: List<BillingProductResponse>,
    val tiers: List<SubscriptionTier>,
)
