package com.medical.doglyad.ai.domain

import com.medical.doglyad.ai.neuralmodel.*
import kotlinx.serialization.Serializable

@Serializable
data class BillingPreparePaymentRequest
constructor(
    val planId: String,
    val price: BillingPrice,
    val isAutoRenewing: Boolean,
    val legalDate: String,
)
