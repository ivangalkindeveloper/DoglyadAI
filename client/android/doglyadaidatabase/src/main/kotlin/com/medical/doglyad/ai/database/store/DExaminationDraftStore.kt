package com.medical.doglyad.ai.database

import kotlinx.serialization.json.Json

class DExaminationDraftStore
constructor(
    private val storage: DKeyValueStoreInterface,
) {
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
        value: UltrasoundExaminationDraftDB,
    ) =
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
                            previous?.photos ?: value.photos,
                    ),
                )
        }

    suspend fun replaceDraftPhotos(
        values: List<UltrasoundExaminationDraftPhotoDB>,
        currentForm: UltrasoundExaminationDraftDB,
    ) =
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

    suspend fun clearDraft() =
        storage.remove(
            "draft",
        )
}
