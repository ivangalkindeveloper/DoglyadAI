package com.medical.doglyad.ai.application.error

sealed interface ErrorRootStateInterface {
    val error: Throwable
}
