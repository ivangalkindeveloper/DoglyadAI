package com.medical.doglyad.ai.domain

import kotlinx.serialization.Serializable

@Serializable
data class NetworkConfig constructor(
    val timeoutIntervalForRequest: Double,
    val timeoutIntervalForResource: Double,
) {
    companion object {
        val default = NetworkConfig(timeoutIntervalForRequest = 300.0, timeoutIntervalForResource = 300.0)
    }
}
