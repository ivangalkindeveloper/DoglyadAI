package com.medical.doglyad.ai.camera

sealed class DCameraSessionState private constructor() {
    data object Loading : DCameraSessionState()

    data object Running : DCameraSessionState()

    data object Capturing : DCameraSessionState()

    data object Stopped : DCameraSessionState()

    data class Failed
    constructor(
        val error: Throwable,
    ) : DCameraSessionState()
}
