package com.medical.doglyad.ai.domain

import kotlinx.serialization.Serializable

@Serializable
data class UpdateConfig constructor(
    val ruStoreUpdateUrl: String,
    val googlePlayUpdateUrl: String,
)
