package com.medical.doglyad.ai.tests

import androidx.lifecycle.*

class PermissionLifecycleOwner constructor() : LifecycleOwner {
    val registry =
        LifecycleRegistry(
            this,
        )

    override val lifecycle: Lifecycle
        get() = registry
}
