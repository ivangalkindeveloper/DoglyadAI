package com.medical.doglyad.ai.domain

import com.medical.doglyad.ai.neuralmodel.*
import kotlinx.serialization.Serializable

@Serializable
data class BillingCheckPaymentRequest
constructor(
    private val paymentId: String,
    private val isAbandoned: Boolean,
)
