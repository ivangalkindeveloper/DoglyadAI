package com.medical.doglyad.ai.domain

import com.medical.doglyad.ai.neuralmodel.*
import kotlinx.serialization.Serializable

@Serializable
data class BillingRecoveredAccessResponse
constructor(
    val identity: BillingIdentityResponse,
    val subscription: BillingStatusResponse? = null,
)
