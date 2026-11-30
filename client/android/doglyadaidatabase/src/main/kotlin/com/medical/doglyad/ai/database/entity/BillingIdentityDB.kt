package com.medical.doglyad.ai.database

import kotlinx.serialization.Serializable

@Serializable
data class BillingIdentityDB
constructor(
    val ownerId: String,
    val accessToken: String,
    val recoveryKey: String? = null,
)
