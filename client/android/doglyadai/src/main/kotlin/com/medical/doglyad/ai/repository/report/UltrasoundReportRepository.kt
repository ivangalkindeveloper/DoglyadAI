package com.medical.doglyad.ai.repository

import com.medical.doglyad.ai.database.DDatabaseInterface
import com.medical.doglyad.ai.domain.*
import com.medical.doglyad.ai.network.*
import com.medical.doglyad.ai.neuralmodel.*
import kotlinx.coroutines.flow.Flow
import kotlinx.serialization.json.Json

class UltrasoundReportRepository
constructor(
    private val database: DDatabaseInterface,
    private val httpClient: DHttpClientInterface,
    private val json: Json,
) : UltrasoundReportRepositoryInterface {
    override suspend fun prepareGeneration(
        request: UltrasoundReportGenerationRequest,
        photoOptions: ScanPhotoEncodingOptions,
    ): String {
        val examination = request.examination
        val data = examination.examinationData
        val photos =
            data.photos.map { photo ->
                photo.copy(
                    data =
                        photo.encodedJPEGData(
                            photoOptions,
                        ),
                )
            }
        return json.encodeToString(
            request.copy(
                examination =
                    examination.copy(
                        examinationData =
                            data.copy(
                                photos = photos,
                            ),
                    ),
            ),
        )
    }

    override suspend fun startGeneration(
        data: String,
    ): UltrasoundReportGenerationResponse =
        json.decodeFromString(
            httpClient.post(
                endPoint = "/ultrasound/report_generations",
                body = data,
            ),
        )

    override suspend fun generation(
        id: String,
    ): UltrasoundReportGenerationResponse =
        json.decodeFromString(
            httpClient.get(
                "/ultrasound/report_generations/$id",
            ),
        )

    override suspend fun generationEvents(
        id: String,
    ): Flow<DServerEvent> =
        httpClient.serverEvents(
            "/ultrasound/report_generations/$id/events",
        )

    override suspend fun cancelGeneration(
        id: String,
    ): UltrasoundReportGenerationResponse =
        json.decodeFromString(
            httpClient.post(
                endPoint =
                    "/ultrasound/report_generations/$id/cancel",
            ),
        )

    override suspend fun getSelectedExaminationTypeId(): String? =
        database.getSelectedUltrasoundExaminationTypeId()

    override suspend fun setSelectedExaminationTypeId(
        id: String,
    ) =
        database.setSelectedUltrasoundExaminationTypeId(
            id,
        )

    override suspend fun getRecentExaminationTypeIds(): List<String> =
        database.getRecentUltrasoundExaminationTypeIds()

    override suspend fun setRecentExaminationTypeIds(
        ids: List<String>,
    ) =
        database.setRecentUltrasoundExaminationTypeIds(
            ids.take(
                UltrasoundExaminationRecentTypes.maximumCount,
            ),
        )

    override suspend fun recordRecentExaminationTypeId(
        id: String,
    ) =
        setRecentExaminationTypeIds(
            UltrasoundExaminationRecentTypes.recording(
                id,
                getRecentExaminationTypeIds(),
            ),
        )

    override suspend fun getReports(
        limit: Int,
        offset: Int,
    ): List<UltrasoundExaminationReport> =
        database.examinationReports.fetchExaminationReports(
            limit,
            offset,
        ) { models ->
            models.map {
                UltrasoundExaminationReport.fromDB(
                    it,
                )
            }
        }

    override suspend fun interruptPendingGenerations() =
        database.examinationReports.updateGenerations(
            UltrasoundReportGenerationStatus.generating.name,
            UltrasoundReportGenerationStatus.interrupted.name,
        )

    override suspend fun getReportsCount(): Int =
        database.examinationReports.fetchExaminationReportsCount()

    override suspend fun setReport(
        report: UltrasoundExaminationReport,
    ) =
        database.examinationReports.setExaminationReport(
            report.toDB(),
        )

    override suspend fun updateGeneratedReport(
        report: UltrasoundExaminationReport,
    ) {
        val generationId = report.actualModelReport.generation.id ?: return
        database.examinationReports.updateGeneratedReport(
            report.id,
            generationId,
            report.actualModelReport.toDB(),
        )
    }

    override suspend fun updateReport(
        report: UltrasoundExaminationReport,
    ) =
        database.examinationReports.updateExaminationReport(
            report.toDB(),
        )

    override suspend fun clearAllReports() =
        database.examinationReports.clearAllExaminationReports()

    override suspend fun clearAll() = database.clearAll()

    override suspend fun parseAudio(
        audio: ByteArray,
        selectedNeuralModelId: String,
        examinationTypeId: String,
    ): UltrasoundAudioParseResponse =
        json.decodeFromString(
            httpClient.post(
                endPoint = "/ultrasound/parse_audio",
                data = audio,
                queryParameters =
                    mapOf(
                        "selectedNeuralModelId" to
                            selectedNeuralModelId,
                        "ultrasoundExaminationTypeId" to
                            examinationTypeId,
                    ),
                headers =
                    mapOf(
                        "Content-Type" to
                            "application/octet-stream",
                    ),
            ),
        )

    override suspend fun parseTranscript(
        selectedNeuralModelId: String,
        examinationTypeId: String,
        transcript: String,
    ): DNeuralUltrasoundVoiceFormParseResponseDTO =
        json.decodeFromString(
            httpClient.post(
                endPoint = "/ultrasound/parse_transcript",
                body =
                    json.encodeToString(
                        UltrasoundVoiceFormParseRequest(
                            selectedNeuralModelId,
                            examinationTypeId,
                            transcript,
                        ),
                    ),
            ),
        )
}
