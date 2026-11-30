package com.medical.doglyad.ai.tests

import com.medical.doglyad.ai.database.DKeyValueStoreInterface
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

class MemoryKeyValueStore constructor() : DKeyValueStoreInterface {
    val values = java.util.concurrent.ConcurrentHashMap<String, String>()
    private val mutex = Mutex()
    var beforeCommit: () -> Unit = {}

    override suspend fun read(
        key: String,
    ): String? = mutex.withLock { values[key] }

    override suspend fun write(
        key: String,
        value: String,
    ) = transaction { it[key] = value }

    override suspend fun remove(
        key: String,
    ) = transaction {
        it.remove(
            key,
        )
        Unit
    }

    override suspend fun readAll(
        prefix: String,
    ): Map<String, String> =
        mutex.withLock {
            values.filterKeys {
                it.startsWith(
                    prefix,
                )
            }
        }

    override suspend fun removeAll(
        prefix: String,
    ) = transaction {
        it.keys.removeAll { key ->
            key.startsWith(
                prefix,
            )
        }
        Unit
    }

    override suspend fun clear() = transaction { it.clear() }

    override suspend fun <T> transaction(
        action: (MutableMap<String, String>) -> T,
    ): T =
        mutex.withLock {
            val next = values.toMutableMap()
            val result =
                action(
                    next,
                )
            beforeCommit()
            values.clear()
            values.putAll(
                next,
            )
            result
        }
}
