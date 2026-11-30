package com.medical.doglyad.ai.database

import kotlinx.serialization.json.Json

class DExaminationTemplatesStore
constructor(
    private val storage: DKeyValueStoreInterface,
) {
    suspend fun <T> fetchExaminationTemplates(
        transform:
            (List<UltrasoundExaminationTemplateDB>) -> T,
    ): T =
        transform(
            storage
                .readAll(
                    "template.",
                )
                .values
                .map {
                    Json.decodeFromString<
                        UltrasoundExaminationTemplateDB
                    >(
                        it,
                    )
                }
                .sortedBy { it.ultrasoundExaminationTypeId },
        )

    suspend fun upsertExaminationTemplate(
        value: UltrasoundExaminationTemplateDB,
    ) =
        storage.write(
            "template.${value.id}",
            Json.encodeToString(
                value,
            ),
        )

    suspend fun deleteExaminationTemplate(
        id: String,
    ) =
        storage.remove(
            "template.$id",
        )

    suspend fun clearAllExaminationTemplates() =
        storage.removeAll(
            "template.",
        )
}
