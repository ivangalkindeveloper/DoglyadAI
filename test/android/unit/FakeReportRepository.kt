package com.medical.doglyad.ai.tests

import com.medical.doglyad.ai.domain.*
import com.medical.doglyad.ai.network.*
import com.medical.doglyad.ai.neuralmodel.*
import com.medical.doglyad.ai.repository.UltrasoundReportRepositoryInterface
import java.io.IOException
import kotlinx.coroutines.flow.*
import kotlinx.serialization.json.Json

class FakeReportRepository constructor() : UltrasoundReportRepositoryInterface {
    val stored = mutableMapOf<String, UltrasoundExaminationReport>()
    var isWriteFailure = false
    var startCalls = 0
    private var writeCalls = 0
    private var eventSequence = 1
    var isCompletedImmediately = true
    var beforeGeneratedUpdate: suspend (UltrasoundExaminationReport) -> Unit = {}
    var makeEvents: ((String) -> Flow<DServerEvent>)? = null
    private var snapshot: UltrasoundReportGenerationResponse? = null
    private var selectedExaminationTypeId: String? = null

    override suspend fun getSelectedExaminationTypeId(): String? = selectedExaminationTypeId

    override suspend fun setSelectedExaminationTypeId(
        id: String,
    ) {
        selectedExaminationTypeId = id
    }

    override suspend fun getRecentExaminationTypeIds(): List<String> = emptyList()

    override suspend fun setRecentExaminationTypeIds(
        ids: List<String>,
    ) = Unit

    override suspend fun recordRecentExaminationTypeId(
        id: String,
    ) = Unit

    override suspend fun interruptPendingGenerations() = Unit

    override suspend fun updateGeneratedReport(
        report: UltrasoundExaminationReport,
    ) {
        beforeGeneratedUpdate(
            report,
        )
        val previous =
            checkNotNull(
                stored[report.id],
            )
        if (previous.actualModelReport.generation.id == report.actualModelReport.generation.id)
            setReport(
                previous.copy(
                    actualModelReport =
                        report.actualModelReport,
                ),
            )
    }

    override suspend fun updateReport(
        report: UltrasoundExaminationReport,
    ) {
        check(
            stored.containsKey(
                report.id,
            ),
        )
        setReport(
            report,
        )
    }

    override suspend fun clearAll() = stored.clear()

    override suspend fun prepareGeneration(
        request: UltrasoundReportGenerationRequest,
        photoOptions: ScanPhotoEncodingOptions,
    ): String =
        Json.encodeToString(
            request,
        )

    override suspend fun startGeneration(
        data: String,
    ): UltrasoundReportGenerationResponse {
        val request =
            Json.decodeFromString<
                UltrasoundReportGenerationRequest
            >(
                data,
            )
        startCalls++
        return response(
                request.requestId,
                if (isCompletedImmediately) UltrasoundReportGenerationServerStatus.completed
                else
                    UltrasoundReportGenerationServerStatus
                        .generating,
                1,
            )
            .also { snapshot = it }
    }

    override suspend fun generation(
        id: String,
    ): UltrasoundReportGenerationResponse =
        snapshot?.takeIf { it.generationId == id }
            ?: throw DHttpError(
                404,
                DHttpErrorResponse(
                    "notFound",
                    "",
                ),
            )

    override suspend fun generationEvents(
        id: String,
    ): Flow<DServerEvent> =
        makeEvents?.invoke(
            id,
        )
            ?: flow {
                emit(
                    DServerEvent(
                        "0",
                        "snapshot",
                        Json.encodeToString(
                            response(
                                id,
                                UltrasoundReportGenerationServerStatus
                                    .generating,
                                0,
                            ),
                        ),
                    ),
                )
                emit(
                    DServerEvent(
                        "2",
                        "snapshot",
                        Json.encodeToString(
                            response(
                                id,
                                UltrasoundReportGenerationServerStatus
                                    .completed,
                                2,
                            ),
                        ),
                    ),
                )
            }

    override suspend fun cancelGeneration(
        id: String,
    ): UltrasoundReportGenerationResponse =
        response(
            id,
            UltrasoundReportGenerationServerStatus.cancelled,
            3,
        )

    override suspend fun getReports(
        limit: Int,
        offset: Int,
    ): List<UltrasoundExaminationReport> =
        stored.values
            .drop(
                offset,
            )
            .take(
                limit,
            )

    override suspend fun getReportsCount(): Int = stored.size

    override suspend fun setReport(
        report: UltrasoundExaminationReport,
    ) {
        writeCalls++
        if (isWriteFailure)
            throw IOException(
                "write failed",
            )
        stored[report.id] = report
    }

    override suspend fun clearAllReports() = stored.clear()

    override suspend fun parseAudio(
        audio: ByteArray,
        selectedNeuralModelId: String,
        examinationTypeId: String,
    ): UltrasoundAudioParseResponse =
        UltrasoundAudioParseResponse(
            "",
            DNeuralUltrasoundVoiceFormParseResponseDTO(
                emptyList(),
            ),
        )

    override suspend fun parseTranscript(
        selectedNeuralModelId: String,
        examinationTypeId: String,
        transcript: String,
    ): DNeuralUltrasoundVoiceFormParseResponseDTO =
        DNeuralUltrasoundVoiceFormParseResponseDTO(
            emptyList(),
        )

    private fun response(
        id: String,
        status: UltrasoundReportGenerationServerStatus,
        sequence: Int,
    ): UltrasoundReportGenerationResponse =
        UltrasoundReportGenerationResponse(
            "model",
            id,
            status,
            sequence,
            UltrasoundReportPreviewResponse(
                "partial",
                null,
                null,
                null,
            ),
            if (status == UltrasoundReportGenerationServerStatus.completed)
                UltrasoundExaminationModelReport(
                    date = "2026-11-16T00:00:00Z",
                    modelId = "model",
                    description = "final",
                    conclusion = "conclusion",
                )
            else null,
        )
}
