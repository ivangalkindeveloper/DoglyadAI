package com.medical.doglyad.ai.database

import android.content.Context
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import android.util.AtomicFile
import java.io.File
import java.security.KeyStore
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json

class DEncryptedStore
constructor(
    context: Context,
    name: String = "clinical",
) : DKeyValueStoreInterface {
    private val file =
        AtomicFile(
            File(
                context.noBackupFilesDir,
                "$name.db",
            ),
        )
    private val keyAlias = "doglyad.$name"
    private val mutex = Mutex()
    private val json = Json

    override suspend fun read(
        key: String,
    ): String? =
        withContext(
            Dispatchers.IO,
        ) {
            mutex.withLock { load()[key] }
        }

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
        withContext(
            Dispatchers.IO,
        ) {
            mutex.withLock {
                load().filterKeys {
                    it.startsWith(
                        prefix,
                    )
                }
            }
        }

    override suspend fun removeAll(
        prefix: String,
    ) = transaction { values ->
        values.keys.removeAll {
            it.startsWith(
                prefix,
            )
        }
        Unit
    }

    override suspend fun clear() = transaction { it.clear() }

    override suspend fun <T> transaction(
        action: (MutableMap<String, String>) -> T,
    ): T {
        return withContext(
            Dispatchers.IO,
        ) {
            mutex.withLock {
                val values = load().toMutableMap()
                kotlinx.coroutines.currentCoroutineContext().ensureActive()
                val result =
                    action(
                        values,
                    )
                val cipher =
                    Cipher.getInstance(
                        "AES/GCM/NoPadding",
                    )
                cipher.init(
                    Cipher.ENCRYPT_MODE,
                    getKey(),
                )
                val encrypted =
                    cipher.doFinal(
                        json
                            .encodeToString(
                                values,
                            )
                            .toByteArray(),
                    )
                withContext(
                    NonCancellable,
                ) {
                    val stream = file.startWrite()
                    try {
                        stream.write(
                            byteArrayOf(
                                cipher.iv.size.toByte(),
                            ),
                        )
                        stream.write(
                            cipher.iv,
                        )
                        stream.write(
                            encrypted,
                        )
                        file.finishWrite(
                            stream,
                        )
                    } catch (
                    error: Exception,
                    ) {
                        file.failWrite(
                            stream,
                        )
                        throw error
                    }
                }
                result
            }
        }
    }

    private fun load(): Map<String, String> {
        if (
            !file.baseFile.exists() &&
                !File(
                        file.baseFile.path + ".bak",
                    )
                    .exists()
        )
            return emptyMap()
        val bytes = file.openRead().use { it.readBytes() }
        require(
            bytes.isNotEmpty() &&
                bytes[0].toInt() in 12..16 &&
                bytes.size > bytes[0].toInt() + 1,
        )
        val ivLength = bytes[0].toInt()
        val cipher =
            Cipher.getInstance(
                "AES/GCM/NoPadding",
            )
        cipher.init(
            Cipher.DECRYPT_MODE,
            getKey(),
            GCMParameterSpec(
                128,
                bytes.copyOfRange(
                    1,
                    ivLength + 1,
                ),
            ),
        )
        return json.decodeFromString(
            cipher
                .doFinal(
                    bytes.copyOfRange(
                        ivLength + 1,
                        bytes.size,
                    ),
                )
                .decodeToString(),
        )
    }

    private fun getKey(): SecretKey {
        val store =
            KeyStore.getInstance(
                    "AndroidKeyStore",
                )
                .apply {
                    load(
                        null,
                    )
                }
        (store.getKey(
                keyAlias,
                null,
            ) as? SecretKey)
            ?.let {
                return it
            }
        return KeyGenerator.getInstance(
                KeyProperties.KEY_ALGORITHM_AES,
                "AndroidKeyStore",
            )
            .apply {
                init(
                    KeyGenParameterSpec.Builder(
                            keyAlias,
                            KeyProperties.PURPOSE_ENCRYPT or
                                KeyProperties.PURPOSE_DECRYPT,
                        )
                        .setBlockModes(
                            KeyProperties.BLOCK_MODE_GCM,
                        )
                        .setEncryptionPaddings(
                            KeyProperties
                                .ENCRYPTION_PADDING_NONE,
                        )
                        .build(),
                )
            }
            .generateKey()
    }
}
