package com.medical.doglyad.ai.domain

import kotlinx.serialization.Serializable

@Serializable
data class Version constructor(
    val major: Int,
    private val minor: Int,
    private val patch: Int,
) {
    companion object {
        val default = Version(major = 1, minor = 0, patch = 0)
    }
}
