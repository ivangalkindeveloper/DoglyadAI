package com.medical.doglyad.ai.domain

import kotlinx.serialization.Serializable

@Serializable
data class HistoryConfig constructor(
    val pageSize: Int,
) {
    companion object {
        val default = HistoryConfig(pageSize = 20)
    }
}
