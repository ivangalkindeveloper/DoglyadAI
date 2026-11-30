package com.medical.doglyad.ai.module.storageclearprotocols

class StorageClearProtocolsDefaultState constructor() : StorageClearProtocolsStateInterface {
    override fun equals(
        other: Any?,
    ): Boolean = other is StorageClearProtocolsDefaultState

    override fun hashCode(): Int = javaClass.hashCode()
}
