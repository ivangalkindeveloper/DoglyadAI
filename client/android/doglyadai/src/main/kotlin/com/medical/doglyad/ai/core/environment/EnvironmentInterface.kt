package com.medical.doglyad.ai.core.environment

interface EnvironmentInterface {
    val type: EnvironmentType
    val baseUrl: String
    val baseVersionPrefix: String
}
