package com.medical.doglyad.ai.domain

import com.medical.doglyad.ai.application.l10n.*
import com.medical.doglyad.ai.database.*
import com.medical.doglyad.ai.neuralmodel.*
import com.medical.doglyad.ai.utility.extension.localized
import java.time.Instant
import kotlinx.serialization.Serializable

@Serializable
data class UltrasoundExaminationReport
constructor(
    val id: String = java.util.UUID.randomUUID().toString(),
    val date: String,
    private val settingsAI: SettingsAI,
    val examinationData: UltrasoundExaminationData,
    val actualModelReport: UltrasoundExaminationModelReport,
    val previousModelReports:
        List<UltrasoundExaminationModelReport>,
) {
    fun replacingModelReport(
        model: UltrasoundExaminationModelReport,
        isNewAttempt: Boolean = false,
        settings: SettingsAI? = null,
    ): UltrasoundExaminationReport =
        copy(
            settingsAI = settings ?: settingsAI,
            actualModelReport = model,
            previousModelReports =
                if (isNewAttempt)
                    listOf(
                        actualModelReport,
                    ) + previousModelReports
                else previousModelReports,
        )

    suspend fun makeEmail(
        recipientEmail: String,
        examinationTypesById:
            Map<String, UltrasoundExaminationType>,
        scanPhotoEncodingOptions: ScanPhotoEncodingOptions,
        l10n: L10N,
    ): ReportEmail =
        ReportEmail(
            recipientEmail,
            shareSubject(
                examinationTypesById,
                l10n,
            ),
            shareMessage(
                l10n,
            ),
            examinationData.photos.mapIndexed { index, photo ->
                ReportEmailAttachment(
                    "ultrasound-${index + 1}.jpg",
                    "image/jpeg",
                    photo.encodedJPEGData(
                        scanPhotoEncodingOptions,
                    ),
                )
            },
        )

    fun shareSubject(
        examinationTypesById:
            Map<String, UltrasoundExaminationType>,
        l10n: L10N,
    ): String =
        "${l10n[L10NKey.applicationNameLabel]}: ${Instant.parse(date).localized(l10n.locale)} ${examinationData.patientName} ${examinationTypesById[examinationData.ultrasoundExaminationTypeId]?.title.orEmpty()}"

    fun shareMessage(
        l10n: L10N,
    ): String {
        val lines =
            mutableListOf(
                "${l10n[L10NKey.scanExaminationDateLabel]}\n${Instant.parse(date).localized(l10n.locale)}",
                "${l10n[L10NKey.scanExaminationNumberLabel]}\n${examinationData.examinationNumber}",
                "${l10n[L10NKey.scanPatientNameLabel]}\n${examinationData.patientName}",
                "${l10n[L10NKey.scanPatientGenderLabel]}\n${l10n[when (examinationData.patientGender) { PatientGender.male -> L10NKey.scanGenderMaleLabel
 PatientGender.female -> L10NKey.scanGenderFemaleLabel }]}",
                "${l10n[L10NKey.scanPatientDateOfBirthLabel]}\n${Instant.parse(examinationData.patientDateOfBirth).localized(l10n.locale)}",
                "${l10n[L10NKey.scanExaminationDescriptionLabel]}\n${examinationData.examinationDescription}",
            )
        examinationData.patientComplaints
            ?.takeIf { it.isNotEmpty() }
            ?.let { lines += "${l10n[L10NKey.scanPatientComplaintsLabel]}\n$it" }
        lines +=
            "${l10n[L10NKey.reportActualModelResponseTitle]}\n${actualModelReport.plainText(l10n)}"
        if (
            previousModelReports.any {
                it.generation.status == UltrasoundReportGenerationStatus.completed
            }
        ) {
            lines += l10n[L10NKey.reportPreviousModelResponsesTitle]
            previousModelReports
                .filter { it.generation.status == UltrasoundReportGenerationStatus.completed }
                .forEach {
                    lines +=
                        it.plainText(
                            l10n,
                        )
                }
        }
        return lines.joinToString(
            "\n\n",
        )
    }

    fun toDB(): UltrasoundExaminationReportDB =
        UltrasoundExaminationReportDB(
            id,
            date,
            settingsAI.toDB(),
            examinationData.toDB(),
            actualModelReport.toDB(),
            previousModelReports.map { it.toDB() },
        )

    companion object {
        fun fromDB(
            db: UltrasoundExaminationReportDB,
        ): UltrasoundExaminationReport =
            UltrasoundExaminationReport(
                db.id,
                db.date,
                SettingsAI.fromDB(
                    db.settingsAI,
                ),
                UltrasoundExaminationData.fromDB(
                    db.examinationData,
                ),
                UltrasoundExaminationModelReport.fromDB(
                    db.actualModelReport,
                ),
                db.previousModelReports.map {
                    UltrasoundExaminationModelReport.fromDB(
                        it,
                    )
                },
            )
    }
}
