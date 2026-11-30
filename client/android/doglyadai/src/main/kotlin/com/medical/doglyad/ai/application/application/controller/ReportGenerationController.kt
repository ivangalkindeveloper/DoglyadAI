package com.medical.doglyad.ai.application.controller

import com.medical.doglyad.ai.domain.*
import com.medical.doglyad.ai.network.DHttpError
import com.medical.doglyad.ai.repository.UltrasoundReportRepositoryInterface
import java.time.Instant
import java.util.UUID
import kotlinx.coroutines.*
import kotlinx.coroutines.channels.BufferOverflow
import kotlinx.coroutines.flow.*
import kotlinx.serialization.json.Json

class ReportGenerationController
constructor(
    private val repository:
        UltrasoundReportRepositoryInterface,
    private val json: Json,
    private val scope: CoroutineScope,
    private val photoOptions: ScanPhotoEncodingOptions,
    private val logFailure: (Throwable) -> Unit = { error ->
        android.util.Log.e(
            "ReportGeneration",
            "Report history update failed; automatic retry pending. Error type: ${error.javaClass.name}",
        )
    },
) {
    private val mutableTerminalEvents =
        MutableSharedFlow<Unit>(
            extraBufferCapacity = 1,
            onBufferOverflow = BufferOverflow.DROP_OLDEST,
        )
    val terminalEvents: SharedFlow<Unit> = mutableTerminalEvents.asSharedFlow()
    private val changes = linkedSetOf<(UltrasoundExaminationReport) -> Unit>()
    private val savedModels = mutableMapOf<String, UltrasoundExaminationModelReport>()
    private val reports = mutableMapOf<String, UltrasoundExaminationReport>()
    private val tasks = mutableMapOf<String, Job>()
    private val savingTasks = mutableMapOf<String, Job>()
    private var isInBackground = false
    private val suspendedReportIDs = mutableSetOf<String>()
    private val replacingReportIDs = mutableSetOf<String>()

    fun observe(
        observer: (UltrasoundExaminationReport) -> Unit,
    ): AutoCloseable {
        changes.add(
            observer,
        )
        return AutoCloseable {
            changes.remove(
                observer,
            )
        }
    }

    fun current(
        report: UltrasoundExaminationReport,
    ): UltrasoundExaminationReport {
        reports[report.id]?.let {
            return it
        }
        val model = savedModels[report.id] ?: return report
        if (
            model.generation.id != report.actualModelReport.generation.id ||
                model.generation.sequence < report.actualModelReport.generation.sequence
        )
            return report
        return report.replacingModelReport(
            model.copy(
                generation =
                    model.generation.copy(
                        requestData =
                            report.actualModelReport.generation
                                .requestData,
                    ),
            ),
        )
    }

    suspend fun start(
        request: UltrasoundExaminationRequest,
        original: UltrasoundExaminationReport? = null,
    ): UltrasoundExaminationReport {
        currentCoroutineContext().ensureActive()
        val previous =
            original?.let(
                ::current,
            )
        val generationId = UUID.randomUUID().toString()
        val data =
            repository.prepareGeneration(
                UltrasoundReportGenerationRequest(
                    generationId,
                    request,
                    previous
                        ?.actualModelReport
                        ?.generation
                        ?.id,
                ),
                photoOptions,
            )
        val now = Instant.now().toString()
        val model =
            UltrasoundExaminationModelReport(
                date = now,
                modelId =
                    request.settingsAI.selectedNeuralModelId
                        .orEmpty(),
                description = "",
                conclusion = "",
                generation =
                    UltrasoundReportGeneration(
                        UltrasoundReportGenerationStatus
                            .generating,
                        generationId,
                        data,
                        -1,
                    ),
            )
        val report =
            previous?.replacingModelReport(
                model,
                isNewAttempt = true,
                settings = request.settingsAI,
            )
                ?: UltrasoundExaminationReport(
                    date = now,
                    settingsAI = request.settingsAI,
                    examinationData =
                        request.examinationData,
                    actualModelReport = model,
                    previousModelReports = emptyList(),
                )
        replacingReportIDs.add(
            report.id,
        )
        try {
            suspendedReportIDs.remove(
                report.id,
            )
            tasks[report.id]?.cancelAndJoin()
            tasks.remove(
                report.id,
            )
            savingTasks[report.id]?.cancelAndJoin()
            savingTasks.remove(
                report.id,
            )
            try {

                if (previous == null)
                    repository.setReport(
                        report,
                    )
                else
                    repository.updateReport(
                        report,
                    )
            } catch (
            error: Exception,
            ) {
                replacingReportIDs.remove(
                    report.id,
                )
                if (previous != null && previous.actualModelReport.generation.status.isRecoverable)
                    launch(
                        previous,
                    )
                throw error
            }
        } finally {
            replacingReportIDs.remove(
                report.id,
            )
        }
        publish(
            report,
        )
        launch(
            report,
        )
        return report
    }

    suspend fun retry(
        original: UltrasoundExaminationReport,
    ): UltrasoundExaminationReport {
        val report =
            current(
                original,
            )
        if (reports[report.id] == null)
            publish(
                report,
            )
        val id =
            checkNotNull(
                report.actualModelReport.generation.id,
            )
        val data =
            checkNotNull(
                report.actualModelReport.generation
                    .requestData,
            )
        try {
            val result =
                repository.generation(
                    id,
                )
            when (result.status) {
                UltrasoundReportGenerationServerStatus.completed -> {
                    apply(
                        result,
                        report.id,
                    )
                    return current(
                        report,
                    )
                }
                UltrasoundReportGenerationServerStatus.queued,
                UltrasoundReportGenerationServerStatus.generating -> {
                    launch(
                        report,
                    )
                    return current(
                        report,
                    )
                }
                UltrasoundReportGenerationServerStatus.failed,
                UltrasoundReportGenerationServerStatus.cancelled -> Unit
            }
        } catch (
        error: DHttpError,
        ) {
            if (error.status != 404) throw error
        }
        if (report.actualModelReport.generation.sequence < 0) {
            launch(
                report,
            )
            return current(
                report,
            )
        }
        val request =
            json.decodeFromString<
                UltrasoundReportGenerationRequest
            >(
                data,
            )
        return start(
            request.examination,
            report,
        )
    }

    fun setInBackground(
        isInBackground: Boolean,
    ) {
        this.isInBackground = isInBackground
        if (isInBackground) {
            suspendedReportIDs.addAll(
                tasks.keys,
            )
            tasks.values.forEach { it.cancel() }
        } else
            reports.values
                .toList()
                .filter {
                    it.actualModelReport.generation.status ==
                        UltrasoundReportGenerationStatus.generating
                }
                .forEach(
                    ::launch,
                )
    }

    suspend fun stopAll() {
        replacingReportIDs.addAll(
            tasks.keys,
        )
        try {
            val pendingTasks = tasks.values.toList() + savingTasks.values.toList()
            pendingTasks.forEach { it.cancel() }
            pendingTasks.forEach { it.join() }
            tasks.clear()
            savingTasks.clear()
            suspendedReportIDs.clear()
        } finally {
            replacingReportIDs.clear()
        }
    }

    fun clearMemory() {
        check(
            tasks.isEmpty() && savingTasks.isEmpty(),
        )
        savedModels.clear()
        reports.clear()
    }

    private fun launch(
        report: UltrasoundExaminationReport,
    ) {
        if (isInBackground || report.id in replacingReportIDs || tasks[report.id] != null) return
        suspendedReportIDs.remove(
            report.id,
        )
        reports[report.id] = report

        val job =
            scope.launch(
                start = CoroutineStart.LAZY,
            ) {
                try {
                    receive(
                        report.id,
                    )
                } finally {
                    tasks.remove(
                        report.id,
                    )
                    if (
                        !currentCoroutineContext().isActive &&
                            !isInBackground &&
                            report.id in suspendedReportIDs
                    ) {
                        reports[report.id]
                            ?.takeIf {
                                it.actualModelReport.generation.status ==
                                    UltrasoundReportGenerationStatus.generating
                            }
                            ?.let(
                                ::launch,
                            )
                    }
                }
            }
        tasks[report.id] = job
        job.start()
    }

    private suspend fun receive(
        reportId: String,
    ) {
        val initial = reports[reportId] ?: return
        val id = initial.actualModelReport.generation.id ?: return
        for (attempt in 0..4) {
            try {
                currentCoroutineContext().ensureActive()
                val snapshot =
                    try {
                        repository.generation(
                            id,
                        )
                    } catch (
                    error: DHttpError,
                    ) {
                        if (
                            error.status != 404 ||
                                initial.actualModelReport.generation.sequence >= 0
                        )
                            throw error
                        repository.startGeneration(
                            checkNotNull(
                                initial.actualModelReport.generation
                                    .requestData,
                            ),
                        )
                    }
                apply(
                    snapshot,
                    reportId,
                )
                if (
                    isTerminal(
                        snapshot.status,
                    )
                )
                    return
                var isComplete = false
                repository
                    .generationEvents(
                        id,
                    )
                    .takeWhile { event ->
                        currentCoroutineContext().ensureActive()
                        if (event.event == "heartbeat") true
                        else {
                            val update =
                                json.decodeFromString<
                                    UltrasoundReportGenerationResponse
                                >(
                                    event.data,
                                )
                            apply(
                                update,
                                reportId,
                            )
                            isComplete =
                                isTerminal(
                                    update.status,
                                )
                            !isComplete
                        }
                    }
                    .collect()
                if (isComplete) return
                throw java.io.IOException()
            } catch (
            cancelled: CancellationException,
            ) {
                throw cancelled
            } catch (
            error: Exception,
            ) {
                currentCoroutineContext().ensureActive()
                if (
                    error is DHttpError &&
                        error.status in 400..499 &&
                        error.status != 408 &&
                        error.status != 429
                )
                    break
                if (attempt < 4)
                    delay(
                        (1L shl attempt).coerceAtMost(
                            8,
                        ) * 1000,
                    )
            }
        }
        val report = reports[reportId] ?: return
        if (report.actualModelReport.generation.id != id) return
        val model = report.actualModelReport
        publish(
            report.replacingModelReport(
                model.copy(
                    generation =
                        model.generation.copy(
                            status =
                                UltrasoundReportGenerationStatus
                                    .interrupted,
                        ),
                ),
            ),
        )
        scheduleSave(
            reportId,
        )
    }

    private fun isTerminal(
        status: UltrasoundReportGenerationServerStatus,
    ): Boolean =
        when (status) {
            UltrasoundReportGenerationServerStatus.queued,
            UltrasoundReportGenerationServerStatus.generating -> false
            UltrasoundReportGenerationServerStatus.completed,
            UltrasoundReportGenerationServerStatus.failed,
            UltrasoundReportGenerationServerStatus.cancelled -> true
        }

    private suspend fun apply(
        result: UltrasoundReportGenerationResponse,
        reportId: String,
    ) {
        currentCoroutineContext().ensureActive()
        val report = reports[reportId] ?: return
        val previous = report.actualModelReport
        if (
            previous.generation.id != result.generationId ||
                result.sequence < previous.generation.sequence
        )
            return
        require(
            previous.modelId.isEmpty() ||
                previous.modelId == result.modelId,
        )
        val status =
            when (result.status) {
                UltrasoundReportGenerationServerStatus.queued,
                UltrasoundReportGenerationServerStatus.generating ->
                    UltrasoundReportGenerationStatus.generating
                UltrasoundReportGenerationServerStatus.completed ->
                    UltrasoundReportGenerationStatus.completed
                UltrasoundReportGenerationServerStatus.failed ->
                    UltrasoundReportGenerationStatus.failed
                UltrasoundReportGenerationServerStatus.cancelled ->
                    UltrasoundReportGenerationStatus.cancelled
            }
        val model =
            if (result.status == UltrasoundReportGenerationServerStatus.completed)
                checkNotNull(
                        result.report,
                    )
                    .also {
                        require(
                            it.modelId == result.modelId,
                        )
                    }
            else
                UltrasoundExaminationModelReport(
                    id = previous.id,
                    date = previous.date,
                    modelId = result.modelId,
                    description =
                        result.partialReport.description
                            .orEmpty(),
                    conclusion =
                        result.partialReport.conclusion
                            .orEmpty(),
                    recommendations =
                        result.partialReport.recommendations,
                    descriptionRemarks =
                        result.partialReport
                            .descriptionRemarks,
                )
        publish(
            report.replacingModelReport(
                model.copy(
                    id = previous.id,
                    generation =
                        previous.generation.copy(
                            id = result.generationId,
                            sequence = result.sequence,
                            status = status,
                        ),
                ),
            ),
        )
        scheduleSave(
            reportId,
        )
    }

    private fun publish(
        report: UltrasoundExaminationReport,
    ) {
        val previous = reports[report.id]?.actualModelReport
        reports[report.id] = report
        changes.toList().forEach {
            it(
                report,
            )
        }
        if (previous?.generation?.status != report.actualModelReport.generation.status)
            when (report.actualModelReport.generation.status) {
                UltrasoundReportGenerationStatus.completed,
                UltrasoundReportGenerationStatus.failed,
                UltrasoundReportGenerationStatus.cancelled ->
                    mutableTerminalEvents.tryEmit(
                        Unit,
                    )
                UltrasoundReportGenerationStatus.generating,
                UltrasoundReportGenerationStatus.interrupted -> Unit
            }
    }

    private fun releaseSavedReport(
        report: UltrasoundExaminationReport,
    ) {
        if (
            report.actualModelReport.generation.status ==
                UltrasoundReportGenerationStatus.generating
        )
            return
        val model = report.actualModelReport
        savedModels[report.id] =
            model.copy(
                generation =
                    model.generation.copy(
                        requestData = null,
                    ),
            )
        reports.remove(
            report.id,
        )
        if (savedModels.size > 32)
            savedModels
                .minByOrNull {
                    Instant.parse(
                        it.value.date,
                    )
                }
                ?.key
                ?.let(
                    savedModels::remove,
                )
    }

    private fun scheduleSave(
        reportId: String,
    ) {
        if (savingTasks[reportId] != null) return
        val job =
            scope.launch(
                start = CoroutineStart.LAZY,
            ) {
                try {
                    var failures = 0
                    while (isActive) {
                        val report = reports[reportId] ?: break
                        try {
                            repository.updateGeneratedReport(
                                report,
                            )
                            failures = 0
                            if (reports[reportId] == report) {
                                releaseSavedReport(
                                    report,
                                )
                                return@launch
                            }
                        } catch (
                        cancelled: CancellationException,
                        ) {
                            throw cancelled
                        } catch (
                        error: Exception,
                        ) {
                            currentCoroutineContext().ensureActive()
                            failures++
                            if (failures == 1 || failures == 5)
                                logFailure(
                                    error,
                                )
                            if (failures >= 5)
                                delay(
                                    15_000,
                                )
                            delay(
                                2_000,
                            )
                        }
                    }
                } finally {
                    savingTasks.remove(
                        reportId,
                    )
                }
            }
        savingTasks[reportId] = job
        job.start()
    }
}
