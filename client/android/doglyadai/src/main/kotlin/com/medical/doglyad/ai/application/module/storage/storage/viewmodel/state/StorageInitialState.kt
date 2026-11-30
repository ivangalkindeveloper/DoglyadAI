package com.medical.doglyad.ai.module.storage

class StorageInitialState constructor() : StorageStateInterface {
    override fun equals(
        other: Any?,
    ): Boolean = other is StorageInitialState

    override fun hashCode(): Int = javaClass.hashCode()
}
