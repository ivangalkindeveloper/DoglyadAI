package com.medical.doglyad.ai.database

import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.serialization.json.Json

class DExaminationDraftStore
constructor(
    private val storage: DKeyValueStoreInterface,
) {
    private val mutex = Mutex()
    @Volatile
    var generation = 0
        private set

    suspend fun <T> fetchDraft(
        transform: (UltrasoundExaminationDraftDB?) -> T,
    ): T =
        transform(
            storage
                .read(
                    "draft",
                )
                ?.let {
                    Json.decodeFromString(
                        it,
                    )
                },
        )

    suspend fun upsertDraftForm(
        generation: Int,
        value: UltrasoundExaminationDraftDB,
    ) =
        mutex.withLock {
            checkGeneration(
                generation,
            )
            storage.transaction { values ->
                val previous =
                    values["draft"]?.let {
                        Json.decodeFromString<
                            UltrasoundExaminationDraftDB
                        >(
                            it,
                        )
                    }
                values["draft"] =
                    Json.encodeToString(
                        value.copy(
                            photos =
                                previous?.photos
                                    ?: value.photos,
                        ),
                    )
            }
        }

    suspend fun replaceDraftPhotos(
        generation: Int,
        values: List<UltrasoundExaminationDraftPhotoDB>,
        currentForm: UltrasoundExaminationDraftDB,
    ) =
        mutex.withLock {
            checkGeneration(
                generation,
            )
            storage.transaction { snapshot ->
                val form =
                    snapshot["draft"]?.let {
                        Json.decodeFromString<
                            UltrasoundExaminationDraftDB
                        >(
                            it,
                        )
                    } ?: currentForm
                snapshot["draft"] =
                    Json.encodeToString(
                        form.copy(
                            photos = values,
                        ),
                    )
            }
        }

    suspend fun clearDraft(
        generation: Int,
    ) =
        mutex.withLock {
            checkGeneration(
                generation,
            )
            storage.remove(
                "draft",
            )
        }

    internal suspend fun clearAll() =
        mutex.withLock {
            kotlinx.coroutines.withContext(
                kotlinx.coroutines.NonCancellable,
            ) {
                storage.clear()
                generation += 1
            }
        }

    private fun checkGeneration(
        generation: Int,
    ) {
        if (this.generation != generation) throw CancellationException()
    }
}
