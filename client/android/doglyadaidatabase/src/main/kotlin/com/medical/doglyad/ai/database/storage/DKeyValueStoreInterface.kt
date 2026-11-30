package com.medical.doglyad.ai.database

interface DKeyValueStoreInterface {
    suspend fun read(
        key: String,
    ): String?

    suspend fun write(
        key: String,
        value: String,
    )

    suspend fun remove(
        key: String,
    )

    suspend fun readAll(
        prefix: String,
    ): Map<String, String>

    suspend fun removeAll(
        prefix: String,
    )

    suspend fun clear()

    suspend fun <T> transaction(
        action: (MutableMap<String, String>) -> T,
    ): T
}
