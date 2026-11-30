package com.medical.doglyad.ai.tests

import com.medical.doglyad.ai.application.controller.ReportGenerationController
import com.medical.doglyad.ai.domain.*
import java.io.IOException
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.test.*
import kotlinx.serialization.json.Json
import org.junit.Assert.*
import org.junit.Test

@OptIn(
    ExperimentalCoroutinesApi::class,
)
class ReportGenerationControllerTest constructor() {
    private val json = Json { ignoreUnknownKeys = true }
    private val request =
        UltrasoundExaminationRequest(
            SettingsAI(
                TranscriberType.tOne,
                TranscriptParserType.server,
                "model",
                false,
            ),
            UltrasoundExaminationData(
                "type",
                emptyList(),
                "1",
                "Patient",
                PatientGender.male,
                "1990-01-01T00:00:00Z",
                null,
                null,
                null,
                "Clinical text",
                true,
                true,
            ),
            null,
            true,
            false,
            false,
        )

    @Test
    fun failedInitialPersistenceNeverStartsInference() = runTest {
        val repository = FakeReportRepository().apply { isWriteFailure = true }
        val controller =
            ReportGenerationController(
                repository,
                json,
                backgroundScope,
                ScanPhotoEncodingOptions(
                    128.0,
                    0.5,
                ),
            ) {}
        try {
            controller.start(
                request,
            )
            fail()
        } catch (
        _: IOException,
        ) {}
        runCurrent()
        assertEquals(
            0,
            repository.startCalls,
        )
        assertTrue(
            repository.stored.isEmpty(),
        )
    }

    @Test
    fun persistedRequestIdentityMatchesTheStartedJob() = runTest {
        val repository = FakeReportRepository()
        val controller =
            ReportGenerationController(
                repository,
                json,
                backgroundScope,
                ScanPhotoEncodingOptions(
                    128.0,
                    0.5,
                ),
            ) {}
        val initial =
            controller.start(
                request,
            )
        assertEquals(
            1,
            repository.stored.size,
        )
        val wire =
            json.decodeFromString<
                UltrasoundReportGenerationRequest
            >(
                checkNotNull(
                    initial.actualModelReport.generation
                        .requestData,
                ),
            )
        assertEquals(
            initial.actualModelReport.generation.id,
            wire.requestId,
        )
        runCurrent()
        assertEquals(
            1,
            repository.startCalls,
        )
        assertEquals(
            UltrasoundReportGenerationStatus.completed,
            repository.stored
                .getValue(
                    initial.id,
                )
                .actualModelReport
                .generation
                .status,
        )
    }

    @Test
    fun olderEventsCannotReplaceNewerResult() = runTest {
        val repository = FakeReportRepository().apply { isCompletedImmediately = false }
        val controller =
            ReportGenerationController(
                repository,
                json,
                backgroundScope,
                ScanPhotoEncodingOptions(
                    128.0,
                    0.5,
                ),
            ) {}
        val initial =
            controller.start(
                request,
            )
        runCurrent()
        val report =
            controller.current(
                initial,
            )
        assertEquals(
            2,
            report.actualModelReport.generation.sequence,
        )
        assertEquals(
            "final",
            report.actualModelReport.description,
        )
    }

    @Test
    fun regenerationRetainsExaminationAndEarlierResponse() = runTest {
        val repository = FakeReportRepository()
        val controller =
            ReportGenerationController(
                repository,
                json,
                backgroundScope,
                ScanPhotoEncodingOptions(
                    128.0,
                    0.5,
                ),
            ) {}
        val initial =
            controller.start(
                request,
            )
        runCurrent()
        val completed =
            controller.current(
                initial,
            )
        val repeated =
            controller.start(
                request,
                completed,
            )
        assertEquals(
            completed.id,
            repeated.id,
        )
        assertEquals(
            completed.examinationData,
            repeated.examinationData,
        )
        assertEquals(
            completed.actualModelReport,
            repeated.previousModelReports.single(),
        )
        assertNotEquals(
            completed.actualModelReport.generation.id,
            repeated.actualModelReport.generation.id,
        )
    }

    @Test
    fun retryOfCompletedJobDoesNotInvokeInferenceAgain() = runTest {
        val repository = FakeReportRepository()
        val controller =
            ReportGenerationController(
                repository,
                json,
                backgroundScope,
                ScanPhotoEncodingOptions(
                    128.0,
                    0.5,
                ),
            ) {}
        val initial =
            controller.start(
                request,
            )
        runCurrent()
        controller.retry(
            controller.current(
                initial,
            ),
        )
        assertEquals(
            1,
            repository.startCalls,
        )
    }

    @Test
    fun failedSaveRetriesOnlyPersistenceAndPublishesCompletionBeforeTheDiskRecovers() = runTest {
        val repository = FakeReportRepository()
        var isSaveFailing = true
        repository.beforeGeneratedUpdate = {
            if (isSaveFailing)
                throw IOException(
                    "unavailable disk",
                )
        }
        val failures = mutableListOf<Throwable>()
        val controller =
            ReportGenerationController(
                repository,
                json,
                backgroundScope,
                ScanPhotoEncodingOptions(
                    128.0,
                    0.5,
                ),
                failures::add,
            )
        val changes = mutableListOf<UltrasoundExaminationReport>()
        val observation =
            controller.observe(
                changes::add,
            )
        var terminals = 0
        backgroundScope.launch(
            start = CoroutineStart.UNDISPATCHED,
        ) {
            controller.terminalEvents.collect { terminals++ }
        }
        val initial =
            controller.start(
                request,
            )
        runCurrent()
        assertEquals(
            1,
            repository.startCalls,
        )
        assertEquals(
            UltrasoundReportGenerationStatus.completed,
            controller
                .current(
                    initial,
                )
                .actualModelReport
                .generation
                .status,
        )
        assertEquals(
            UltrasoundReportGenerationStatus.generating,
            repository.stored
                .getValue(
                    initial.id,
                )
                .actualModelReport
                .generation
                .status,
        )
        assertEquals(
            1,
            failures.size,
        )
        assertEquals(
            1,
            terminals,
        )
        isSaveFailing = false
        advanceTimeBy(
            2000,
        )
        runCurrent()
        assertEquals(
            UltrasoundReportGenerationStatus.completed,
            repository.stored
                .getValue(
                    initial.id,
                )
                .actualModelReport
                .generation
                .status,
        )
        assertEquals(
            1,
            repository.startCalls,
        )
        assertEquals(
            1,
            terminals,
        )
        assertEquals(
            initial.actualModelReport.generation.requestData,
            controller
                .current(
                    initial,
                )
                .actualModelReport
                .generation
                .requestData,
        )
        assertEquals(
            2,
            changes.size,
        )
        observation.close()
    }

    @Test
    fun quickForegroundReturnWaitsForStreamCleanupThenResumesTheSameGeneration() = runTest {
        val repository = FakeReportRepository().apply { isCompletedImmediately = false }
        val cleanup = CompletableDeferred<Unit>()
        var streams = 0
        repository.makeEvents = {
            flow {
                streams++
                try {
                    awaitCancellation()
                } finally {
                    withContext(
                        NonCancellable,
                    ) {
                        cleanup.await()
                    }
                }
            }
        }
        val controller =
            ReportGenerationController(
                repository,
                json,
                backgroundScope,
                ScanPhotoEncodingOptions(
                    128.0,
                    0.5,
                ),
            ) {}
        val initial =
            controller.start(
                request,
            )
        runCurrent()
        assertEquals(
            1,
            streams,
        )
        controller.setInBackground(
            true,
        )
        controller.setInBackground(
            false,
        )
        runCurrent()
        assertEquals(
            1,
            streams,
        )
        assertEquals(
            UltrasoundReportGenerationStatus.generating,
            controller
                .current(
                    initial,
                )
                .actualModelReport
                .generation
                .status,
        )
        cleanup.complete(
            Unit,
        )
        runCurrent()
        assertEquals(
            2,
            streams,
        )
        assertEquals(
            1,
            repository.startCalls,
        )
        assertEquals(
            initial.actualModelReport.generation.id,
            controller
                .current(
                    initial,
                )
                .actualModelReport
                .generation
                .id,
        )
        controller.stopAll()
    }

    @Test
    fun backgroundStartPersistsItsRequestAndWaitsForForegroundBeforeAnyNetworkEffect() = runTest {
        val repository = FakeReportRepository()
        val controller =
            ReportGenerationController(
                repository,
                json,
                backgroundScope,
                ScanPhotoEncodingOptions(
                    128.0,
                    0.5,
                ),
            ) {}
        controller.setInBackground(
            true,
        )
        val initial =
            controller.start(
                request,
            )
        runCurrent()
        assertEquals(
            0,
            repository.startCalls,
        )
        assertTrue(
            repository.stored.containsKey(
                initial.id,
            ),
        )
        controller.setInBackground(
            false,
        )
        runCurrent()
        assertEquals(
            1,
            repository.startCalls,
        )
        assertTrue(
            controller
                .current(
                    initial,
                )
                .actualModelReport
                .generation
                .status
                .isCompleted,
        )
    }

    @Test
    fun replacingAnAttemptWaitsForItsOldNonCooperativeSave() = runTest {
        val repository = FakeReportRepository()
        val saveGate = CompletableDeferred<Unit>()
        var oldId: String? = null
        repository.beforeGeneratedUpdate = { report ->
            if (oldId == null) {
                oldId = report.actualModelReport.generation.id
                withContext(
                    NonCancellable,
                ) {
                    saveGate.await()
                }
            }
        }
        val controller =
            ReportGenerationController(
                repository,
                json,
                backgroundScope,
                ScanPhotoEncodingOptions(
                    128.0,
                    0.5,
                ),
            ) {}
        val initial =
            controller.start(
                request,
            )
        runCurrent()
        val replacement = async {
            controller.start(
                request,
                initial,
            )
        }
        runCurrent()
        assertFalse(
            replacement.isCompleted,
        )
        assertEquals(
            1,
            repository.startCalls,
        )
        saveGate.complete(
            Unit,
        )
        runCurrent()
        val repeated = replacement.await()
        assertEquals(
            2,
            repository.startCalls,
        )
        assertNotEquals(
            oldId,
            repeated.actualModelReport.generation.id,
        )
        assertEquals(
            repeated.actualModelReport.generation.id,
            repository.stored
                .getValue(
                    initial.id,
                )
                .actualModelReport
                .generation
                .id,
        )
        assertEquals(
            "final",
            repeated.previousModelReports
                .single()
                .description,
        )
    }

    @Test
    fun completedMemoryCacheIsBoundedAndObservationDisposalStopsCallbacks() = runTest {
        val repository = FakeReportRepository()
        val controller =
            ReportGenerationController(
                repository,
                json,
                backgroundScope,
                ScanPhotoEncodingOptions(
                    128.0,
                    0.5,
                ),
            ) {}
        var notifications = 0
        val observation = controller.observe { notifications++ }
        val first =
            controller.start(
                request,
            )
        runCurrent()
        observation.close()
        assertEquals(
            2,
            notifications,
        )
        var last = first
        repeat(
            33,
        ) {
            last =
                controller.start(
                    request,
                )
            runCurrent()
        }
        assertEquals(
            2,
            notifications,
        )
        assertEquals(
            first,
            controller.current(
                first,
            ),
        )
        assertTrue(
            controller
                .current(
                    last,
                )
                .actualModelReport
                .generation
                .status
                .isCompleted,
        )
        controller.stopAll()
        controller.clearMemory()
        assertEquals(
            last,
            controller.current(
                last,
            ),
        )
    }
}
