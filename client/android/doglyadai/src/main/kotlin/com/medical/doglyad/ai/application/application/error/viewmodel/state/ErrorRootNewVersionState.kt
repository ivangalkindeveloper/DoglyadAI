package com.medical.doglyad.ai.application.error

import com.medical.doglyad.ai.core.initialization.InitializationError
import com.medical.doglyad.ai.domain.UpdateConfig
import com.medical.doglyad.ai.utility.store.StoreType

data class ErrorRootNewVersionState
constructor(
    override val error: Throwable,
    val store: StoreType?,
) : ErrorRootStateInterface {
    val update: UpdateConfig
        get() = (error as InitializationError.newVersion).update
}
