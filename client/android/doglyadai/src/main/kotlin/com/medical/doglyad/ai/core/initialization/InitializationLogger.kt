package com.medical.doglyad.ai.core.initialization

import android.util.Log
import com.medical.doglyad.ai.application.l10n.L10NError

object InitializationLogger {
    fun logFailure(
        step: String?,
        error: Throwable,
    ) {

        Log.e(
            "Initialization",
            "Initialization failed: step=${step ?: "unnamed"} reason=${failureDescription(error)}",
        )
    }

    internal fun failureDescription(
        error: Throwable,
    ): String =
        when (error) {
            is L10NError.MissingKey -> "missing localization key: ${error.key.name}"
            else -> error.javaClass.name
        }
}
