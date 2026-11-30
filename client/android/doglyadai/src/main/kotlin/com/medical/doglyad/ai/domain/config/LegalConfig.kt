package com.medical.doglyad.ai.domain

import kotlinx.serialization.Serializable

@Serializable
data class LegalConfig constructor(
    val legalDate: String,
    val privacyPolicyUrl: String,
    val termsAndConditionsUrl: String,
)
