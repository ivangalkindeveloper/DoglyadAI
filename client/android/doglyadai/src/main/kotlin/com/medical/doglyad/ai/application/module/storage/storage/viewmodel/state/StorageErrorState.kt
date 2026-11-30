package com.medical.doglyad.ai.module.storage

data class StorageErrorState
constructor(
    private val error: Throwable,
) : StorageStateInterface
