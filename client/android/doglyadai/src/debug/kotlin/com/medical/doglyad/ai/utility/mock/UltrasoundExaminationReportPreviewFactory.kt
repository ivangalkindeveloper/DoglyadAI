package com.medical.doglyad.ai.utility.mock

import android.graphics.Bitmap
import android.util.Base64
import com.medical.doglyad.ai.domain.*
import java.time.Instant

object UltrasoundExaminationReportPreviewFactory {
    const val description =
        "Щитовидная железа расположена обычно. Контуры ровные, чёткие.\nПравая доля: 45 × 16 × 17 мм. Левая доля: 43 × 15 × 16 мм. Перешеек: 3 мм.\nЭхогенность обычная, структура однородная. Очаговые образования не выявлены."
    const val conclusion =
        "Ультразвуковых признаков структурных изменений щитовидной железы не выявлено."

    fun makeReport(
        date: Instant = Instant.now(),
        patientName: String = "Тестовый пациент",
        isPhotosIncluded: Boolean = false,
        modelReport: UltrasoundExaminationModelReport? = null,
    ): UltrasoundExaminationReport =
        UltrasoundExaminationReport(
            date = date.toString(),
            settingsAI =
                SettingsAI(
                    TranscriberType.speechRecognizer,
                    TranscriptParserType.server,
                    "google/medgemma-2-E4B-it",
                    true,
                ),
            examinationData =
                UltrasoundExaminationData(
                    ultrasoundExaminationTypeId =
                        "thyroidGland",
                    photos =
                        if (isPhotosIncluded)
                            listOf(
                                makePhoto(),
                            )
                        else emptyList(),
                    examinationNumber = "PREVIEW-001",
                    patientName = patientName,
                    patientGender = PatientGender.female,
                    patientDateOfBirth =
                        "1990-01-01T00:00:00Z",
                    patientHeight = 168.0,
                    patientWeight = 62.0,
                    examinationDescription = description,
                    isPatientPreparedForExamination = true,
                    isPatientConsent = true,
                ),
            actualModelReport =
                modelReport
                    ?: UltrasoundExaminationModelReport(
                        date = date.toString(),
                        modelId = "google/medgemma-2-E4B-it",
                        description = description,
                        conclusion = conclusion,
                    ),
            previousModelReports = emptyList(),
        )

    private fun makePhoto(): UltrasoundExaminationScanPhoto {
        val image =
            com.medical.doglyad.ai.camera.SimulatorCameraImageFactory
                .makeImage(
                    1,
                )
        try {
            val output = java.io.ByteArrayOutputStream()
            check(
                image.compress(
                    Bitmap.CompressFormat.PNG,
                    100,
                    output,
                ),
            )
            return UltrasoundExaminationScanPhoto(
                data =
                    Base64.encodeToString(
                        output.toByteArray(),
                        Base64.NO_WRAP,
                    ),
            )
        } finally {
            image.recycle()
        }
    }
}
