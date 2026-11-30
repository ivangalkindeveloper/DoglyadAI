package com.medical.doglyad.ai.module.storageclearall

class StorageClearAllDefaultState constructor() : StorageClearAllStateInterface {
    override fun equals(
        other: Any?,
    ): Boolean = other is StorageClearAllDefaultState

    override fun hashCode(): Int = javaClass.hashCode()
}
