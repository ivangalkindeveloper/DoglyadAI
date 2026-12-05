package com.medical.doglyad.ai.domain

import kotlinx.serialization.Serializable

@Serializable
enum class ServiceAvailability {
    available,
    countryUnavailable,
    countryUnknown,
}
