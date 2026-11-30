package com.medical.doglyad.ai.module.storageclearspeechmodel

class StorageClearSpeechModelDefaultState constructor() : StorageClearSpeechModelStateInterface {
    override fun equals(
        other: Any?,
    ): Boolean = other is StorageClearSpeechModelDefaultState

    override fun hashCode(): Int = javaClass.hashCode()
}
