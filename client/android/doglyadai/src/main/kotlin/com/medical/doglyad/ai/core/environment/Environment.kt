package com.medical.doglyad.ai.core.environment

class EnvironmentBase
constructor(
    override val type: EnvironmentType,
    override val baseUrl: String,
) : EnvironmentInterface {
    override val baseVersionPrefix = "/v1"
}
