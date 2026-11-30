package com.medical.doglyad.ai.application.error

data class ErrorRootUnknownErrorState
constructor(
    override val error: Throwable,
) : ErrorRootStateInterface {}
