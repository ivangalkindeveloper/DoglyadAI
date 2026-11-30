package com.medical.doglyad.ai.repository

import com.medical.doglyad.ai.domain.*
import com.medical.doglyad.ai.network.*
import com.medical.doglyad.ai.neuralmodel.*
import kotlinx.coroutines.flow.Flow

interface UltrasoundReportRepositoryInterface {
    suspend fun prepareGeneration(
        request: UltrasoundReportGenerationRequest,
        photoOptions: ScanPhotoEncodingOptions,
    ): String

    suspend fun startGeneration(
        data: String,
    ): UltrasoundReportGenerationResponse

    suspend fun generation(
        id: String,
    ): UltrasoundReportGenerationResponse

    suspend fun generationEvents(
        id: String,
    ): Flow<DServerEvent>

    suspend fun cancelGeneration(
        id: String,
    ): UltrasoundReportGenerationResponse

    suspend fun getSelectedExaminationTypeId(): String?

    suspend fun setSelectedExaminationTypeId(
        id: String,
    )

    suspend fun getRecentExaminationTypeIds(): List<String>

    suspend fun setRecentExaminationTypeIds(
        ids: List<String>,
    )

    suspend fun recordRecentExaminationTypeId(
        id: String,
    )

    suspend fun getReports(
        limit: Int,
        offset: Int,
    ): List<UltrasoundExaminationReport>

    suspend fun interruptPendingGenerations()

    suspend fun getReportsCount(): Int

    suspend fun setReport(
        report: UltrasoundExaminationReport,
    )

    suspend fun updateGeneratedReport(
        report: UltrasoundExaminationReport,
    )

    suspend fun updateReport(
        report: UltrasoundExaminationReport,
    )

    suspend fun clearAllReports()

    suspend fun clearAll()

    suspend fun parseAudio(
        audio: ByteArray,
        selectedNeuralModelId: String,
        examinationTypeId: String,
    ): UltrasoundAudioParseResponse

    suspend fun parseTranscript(
        selectedNeuralModelId: String,
        examinationTypeId: String,
        transcript: String,
    ): DNeuralUltrasoundVoiceFormParseResponseDTO
}
