package com.medical.doglyad.ai.domain

import kotlinx.serialization.Serializable

@Serializable
data class BillingPendingPayment
constructor(
    val ownerId: String,
    val paymentId: String,
    val plan: SubscriptionPlan,
)
