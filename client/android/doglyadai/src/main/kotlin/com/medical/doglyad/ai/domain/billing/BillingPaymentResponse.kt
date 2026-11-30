package com.medical.doglyad.ai.domain

import com.medical.doglyad.ai.neuralmodel.*
import kotlinx.serialization.Serializable

@Serializable
data class BillingPaymentResponse
constructor(
    val id: String,
    val planId: String,
    val status: BillingPaymentState,
    private val confirmationUrl: String? = null,
    private val paymentMethodType: String? = null,
    val recoveryKey: String? = null,
)
