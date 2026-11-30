package com.medical.doglyad.ai.domain

import kotlinx.serialization.Serializable

@Serializable
data class Localization
constructor(
    val code: String,
    val strings: Map<String, String>,
    val voice: VoiceLocalization,
)
