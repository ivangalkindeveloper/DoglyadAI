package com.medical.doglyad.ai.tests

import com.medical.doglyad.ai.database.DKeyValueStoreInterface

class UnusedKeyValueStore constructor() : DKeyValueStoreInterface {
    override suspend fun read(
        key: String,
    ): String? =
        error(
            "Unexpected storage read",
        )

    override suspend fun write(
        key: String,
        value: String,
    ): Unit =
        error(
            "Unexpected storage write",
        )

    override suspend fun remove(
        key: String,
    ): Unit =
        error(
            "Unexpected storage removal",
        )

    override suspend fun readAll(
        prefix: String,
    ): Map<String, String> =
        error(
            "Unexpected storage read",
        )

    override suspend fun removeAll(
        prefix: String,
    ): Unit =
        error(
            "Unexpected storage removal",
        )

    override suspend fun clear(): Unit =
        error(
            "Unexpected storage removal",
        )

    override suspend fun <T> transaction(
        action: (MutableMap<String, String>) -> T,
    ): T =
        error(
            "Unexpected storage transaction",
        )
}
