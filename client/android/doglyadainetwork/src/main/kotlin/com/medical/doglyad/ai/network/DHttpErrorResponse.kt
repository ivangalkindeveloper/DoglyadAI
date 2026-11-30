package com.medical.doglyad.ai.network

import kotlinx.serialization.Serializable

@Serializable
data class DHttpErrorResponse
constructor(
    val code: String,
    private val detail: String,
    val requestId: String? = null,
)
