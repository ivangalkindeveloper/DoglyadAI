package com.medical.doglyad.ai.domain

import com.medical.doglyad.ai.neuralmodel.*
import kotlinx.serialization.Serializable

@Serializable
data class BillingAutoRenewalRequest
constructor(
    private val isAutoRenewing: Boolean,
)
