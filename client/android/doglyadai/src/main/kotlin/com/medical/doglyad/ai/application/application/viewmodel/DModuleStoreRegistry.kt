package com.medical.doglyad.ai.application.viewmodel

import androidx.lifecycle.ViewModelStoreOwner

class DModuleStoreRegistry constructor() {
    private val owners = mutableMapOf<String, DModuleStoreOwner>()

    fun owner(
        key: String,
    ): ViewModelStoreOwner =
        owners.getOrPut(
            key,
        ) {
            DModuleStoreOwner()
        }

    fun retain(
        keys: Set<String>,
    ) {
        (owners.keys - keys).forEach {
            owners
                .remove(
                    it,
                )
                ?.viewModelStore
                ?.clear()
        }
    }

    fun clear() {
        owners.values.forEach { it.viewModelStore.clear() }
        owners.clear()
    }
}
