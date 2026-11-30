package com.medical.doglyad.ai.application.error

import com.medical.doglyad.ai.core.initialization.InitializationError

data class ErrorRootServiceUnavailableErrorState
constructor(
    override val error: Throwable,
) : ErrorRootStateInterface {
    val email: String
        get() = (error as InitializationError.serviceUnavailable).email
}
