package com.medical.doglyad.ai.application.error

data class ErrorRootOfflineErrorState
constructor(
    override val error: Throwable,
) : ErrorRootStateInterface {}
