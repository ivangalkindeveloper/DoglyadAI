package com.medical.doglyad.ai.domain

import com.medical.doglyad.ai.application.l10n.*
import com.medical.doglyad.ai.database.*
import com.medical.doglyad.ai.neuralmodel.*
import kotlinx.serialization.Serializable

@Serializable
data class UltrasoundExaminationModelReport
constructor(
    val id: String = java.util.UUID.randomUUID().toString(),
    val date: String,
    val modelId: String,
    val description: String,
    val conclusion: String,
    val recommendations: String? = null,
    val descriptionRemarks: String? = null,
    val photoRemarks: List<UltrasoundExaminationPhotoRemarks> =
        emptyList(),
    val generation: UltrasoundReportGeneration =
        UltrasoundReportGeneration(),
) {
    fun plainText(
        l10n: L10N,
    ): String {
        val sections = mutableListOf<String>()
        if (description.isNotEmpty())
            sections += "${l10n[L10NKey.reportDescriptionTitle]}\n$description"
        if (conclusion.isNotEmpty())
            sections += "${l10n[L10NKey.reportConclusionTitle]}\n$conclusion"
        if (recommendations != null)
            sections += "${l10n[L10NKey.reportRecommendationsTitle]}\n$recommendations"
        if (descriptionRemarks != null)
            sections += "${l10n[L10NKey.reportDescriptionRemarksTitle]}\n$descriptionRemarks"
        return sections.joinToString(
            "\n\n",
        )
    }

    fun markdownText(
        l10n: L10N,
    ): String {
        val sections = mutableListOf<String>()
        if (description.isNotEmpty())
            sections += "### ${l10n[L10NKey.reportDescriptionTitle]}\n$description"
        if (conclusion.isNotEmpty())
            sections += "### ${l10n[L10NKey.reportConclusionTitle]}\n$conclusion"
        if (recommendations != null)
            sections += "### ${l10n[L10NKey.reportRecommendationsTitle]}\n$recommendations"
        if (descriptionRemarks != null)
            sections += "### ${l10n[L10NKey.reportDescriptionRemarksTitle]}\n$descriptionRemarks"
        return sections.joinToString(
            "\n\n",
        )
    }

    fun toDB(): UltrasoundExaminationModelReportDB =
        UltrasoundExaminationModelReportDB(
            id,
            date,
            modelId,
            description,
            conclusion,
            recommendations,
            descriptionRemarks,
            photoRemarks.map { it.toDB() },
            UltrasoundReportGenerationDB(
                generation.status.name,
                generation.id,
                generation.requestData,
                generation.sequence,
            ),
        )

    companion object {
        fun fromDB(
            db: UltrasoundExaminationModelReportDB,
        ): UltrasoundExaminationModelReport =
            UltrasoundExaminationModelReport(
                db.id,
                db.date,
                db.modelId,
                db.reportDescription,
                db.conclusion,
                db.recommendations,
                db.descriptionRemarks,
                db.photoRemarks.map {
                    UltrasoundExaminationPhotoRemarks.fromDB(
                        it,
                    )
                },
                UltrasoundReportGeneration(
                    UltrasoundReportGenerationStatus.entries.firstOrNull {
                        it.name == (db.generation?.status ?: "completed")
                    }
                        ?: UltrasoundReportGenerationStatus
                            .interrupted,
                    db.generation?.id,
                    db.generation?.requestData,
                    db.generation?.sequence ?: -1,
                ),
            )
    }
}
