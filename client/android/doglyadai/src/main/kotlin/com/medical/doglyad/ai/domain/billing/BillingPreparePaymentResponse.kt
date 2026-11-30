package com.medical.doglyad.ai.domain

import com.medical.doglyad.ai.neuralmodel.*
import kotlinx.serialization.Serializable

@Serializable
data class BillingPreparePaymentResponse
constructor(
    val payment: BillingPaymentResponse,
    val checkoutUrl: String? = null,
)
