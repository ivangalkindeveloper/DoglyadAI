package com.medical.doglyad.ai.domain

import com.medical.doglyad.ai.neuralmodel.*
import kotlinx.serialization.Serializable

@Serializable
data class BillingStatusResponse
constructor(
    val type: SubscriptionType,
    val source: SubscriptionSource? = null,
    val planId: String,
    val expiresAt: String? = null,
    val isAutoRenewing: Boolean,
    val recoveryKey: String? = null,
    val availableCountPerDay: Int,
)
