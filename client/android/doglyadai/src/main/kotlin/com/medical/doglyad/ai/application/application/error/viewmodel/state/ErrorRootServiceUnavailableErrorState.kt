package com.medical.doglyad.ai.application.error

data class ErrorRootServiceUnavailableErrorState
constructor(
    override val error: Throwable,
    val email: String,
    val descriptionResource: Int,
) : ErrorRootStateInterface
