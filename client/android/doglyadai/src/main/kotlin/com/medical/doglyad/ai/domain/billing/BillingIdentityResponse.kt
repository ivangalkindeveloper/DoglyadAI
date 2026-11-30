package com.medical.doglyad.ai.domain

import com.medical.doglyad.ai.neuralmodel.*
import kotlinx.serialization.Serializable

@Serializable
data class BillingIdentityResponse
constructor(
    val ownerId: String,
    val accessToken: String,
    val recoveryKey: String? = null,
)
