package com.medical.doglyad.ai.database

import java.time.Instant
import kotlinx.serialization.json.Json

class DExaminationReportsStore
constructor(
    private val storage: DKeyValueStoreInterface,
) {
    suspend fun <T> fetchExaminationReports(
        limit: Int,
        offset: Int,
        transform: (List<UltrasoundExaminationReportDB>) -> T,
    ): T {
        if (limit <= 0)
            return transform(
                emptyList(),
            )
        return transform(
            storage
                .readAll(
                    "report.",
                )
                .values
                .map {
                    Json.decodeFromString<
                        UltrasoundExaminationReportDB
                    >(
                        it,
                    )
                }
                .sortedByDescending {
                    Instant.parse(
                        it.date,
                    )
                }
                .drop(
                    offset.coerceAtLeast(
                        0,
                    ),
                )
                .take(
                    limit,
                ),
        )
    }

    suspend fun updateGenerations(
        fromStatus: String,
        toStatus: String,
    ) =
        storage.transaction { snapshot ->
            for ((key, raw) in
                snapshot.filterKeys {
                    it.startsWith(
                        "report.",
                    )
                }) {
                val report =
                    Json.decodeFromString<
                        UltrasoundExaminationReportDB
                    >(
                        raw,
                    )
                val update:
                    (UltrasoundExaminationModelReportDB) -> UltrasoundExaminationModelReportDB =
                    { model ->
                        val generation = model.generation
                        if (generation?.status == fromStatus)
                            model.copy(
                                generation =
                                    generation.copy(
                                        status = toStatus,
                                    ),
                            )
                        else model
                    }
                snapshot[key] =
                    Json.encodeToString(
                        report.copy(
                            actualModelReport =
                                update(
                                    report.actualModelReport,
                                ),
                            previousModelReports =
                                report.previousModelReports
                                    .map(
                                        update,
                                    ),
                        ),
                    )
            }
        }

    suspend fun fetchExaminationReportsCount(): Int =
        storage
            .readAll(
                "report.",
            )
            .size

    suspend fun setExaminationReport(
        value: UltrasoundExaminationReportDB,
    ) =
        storage.write(
            "report.${value.id}",
            Json.encodeToString(
                value,
            ),
        )

    suspend fun updateExaminationReport(
        value: UltrasoundExaminationReportDB,
    ) =
        storage.transaction { snapshot ->
            val key = "report.${value.id}"
            if (
                !snapshot.containsKey(
                    key,
                )
            )
                throw DDatabaseError.ExaminationReportNotFound()
            snapshot[key] =
                Json.encodeToString(
                    value,
                )
        }

    suspend fun updateGeneratedReport(
        reportId: String,
        generationId: String,
        value: UltrasoundExaminationModelReportDB,
    ) =
        storage.transaction { snapshot ->
            val key = "report.$reportId"
            val report =
                snapshot[key]?.let {
                    Json.decodeFromString<
                        UltrasoundExaminationReportDB
                    >(
                        it,
                    )
                } ?: throw DDatabaseError.ExaminationReportNotFound()
            if (report.actualModelReport.generation?.id == generationId)
                snapshot[key] =
                    Json.encodeToString(
                        report.copy(
                            actualModelReport = value,
                        ),
                    )
        }

    suspend fun clearAllExaminationReports() =
        storage.removeAll(
            "report.",
        )
}
