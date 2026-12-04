package com.medical.doglyad.ai.tests

import com.medical.doglyad.ai.database.*
import java.io.IOException
import kotlinx.coroutines.test.runTest
import org.junit.Assert.*
import org.junit.Test

class DatabaseParityTest constructor() {
    @Test
    fun preferenceWritesDoNotReplaceOtherSettingsAndDefaultsMatchIOS() = runTest {
        val db = MemoryDatabase()
        assertTrue(
            db.getIsPhotoRemarks(),
        )
        assertTrue(
            db.getIsDescriptionRemarks(),
        )
        assertTrue(
            db.getIsRemarksVisible(),
        )
        assertTrue(
            db.getIsNeedPatientConsent(),
        )
        assertTrue(
            db.getIsRecommendationsIncluded(),
        )
        assertFalse(
            db.getOnBoardingCompleted(),
        )
        assertNull(
            db.getUserEmail(),
        )
        db.setUserEmail(
            "fixture@example.invalid",
        )
        db.setIsPhotoRemarks(
            false,
        )
        db.setIsRemarksVisible(
            false,
        )
        assertEquals(
            "fixture@example.invalid",
            db.getUserEmail(),
        )
        assertFalse(
            db.getIsPhotoRemarks(),
        )
        assertFalse(
            db.getIsRemarksVisible(),
        )
        db.setUserEmail(
            null,
        )
        assertNull(
            db.getUserEmail(),
        )
        assertFalse(
            db.getIsRemarksVisible(),
        )
    }

    @Test
    fun failedLegalAcceptanceLeavesBothPreviousDates() = runTest {
        val db = MemoryDatabase()
        db.setAcceptedLegal(
            "old-revision",
            "old-acceptance",
        )
        db.storage.beforeCommit = {
            throw IOException(
                "synthetic write failure",
            )
        }
        try {
            db.setAcceptedLegal(
                "new-revision",
                "new-acceptance",
            )
            fail(
                "must propagate failure",
            )
        } catch (
        _: IOException,
        ) {}
        assertEquals(
            "old-revision",
            db.getAcceptedLegalDocumentDate(),
        )
        assertEquals(
            "old-acceptance",
            db.getLegalAcceptedAt(),
        )
    }

    @Test
    fun malformedPreferenceIsAnErrorRatherThanTheDefault() = runTest {
        val db = MemoryDatabase()
        db.values["isRemarksVisible"] = "corrupt"
        try {
            db.getIsRemarksVisible()
            fail(
                "must propagate decoding error",
            )
        } catch (
        _: IllegalArgumentException,
        ) {}
    }

    @Test
    fun formAndPhotoWritesPreserveEachOthersLatestValues() = runTest {
        val db = MemoryDatabase()
        val form =
            draft(
                "first",
            )
        val first =
            UltrasoundExaminationDraftPhotoDB(
                "first",
                0,
                "image",
                "thumb",
            )
        val second =
            first.copy(
                id = "second",
                position = 1,
            )
        db.examinationDraft.upsertDraftForm(
            db.examinationDraft.generation,
            form,
        )
        db.examinationDraft.replaceDraftPhotos(
            db.examinationDraft.generation,
            listOf(
                first,
            ),
            form,
        )
        db.examinationDraft.upsertDraftForm(
            db.examinationDraft.generation,
            form.copy(
                patientName = "latest",
            ),
        )
        db.examinationDraft.replaceDraftPhotos(
            db.examinationDraft.generation,
            listOf(
                second,
                first,
            ),
            form,
        )
        val stored =
            db.examinationDraft.fetchDraft {
                checkNotNull(
                    it,
                )
            }
        assertEquals(
            "latest",
            stored.patientName,
        )
        assertEquals(
            listOf(
                second,
                first,
            ),
            stored.photos,
        )
    }

    @Test
    fun globalClearRejectsOldFormPhotosAndClear() = runTest {
        val db = MemoryDatabase()
        val store = db.examinationDraft
        val old = store.generation
        val form =
            draft(
                "previous",
            )
        val photo =
            UltrasoundExaminationDraftPhotoDB(
                "first",
                0,
                "image",
                null,
            )
        store.replaceDraftPhotos(
            old,
            listOf(
                photo,
            ),
            form,
        )
        db.clearAll()
        assertTrue(
            runCatching {
                    store.upsertDraftForm(
                        old,
                        form,
                    )
                }
                .exceptionOrNull()
                is kotlinx.coroutines.CancellationException,
        )
        assertTrue(
            runCatching {
                    store.replaceDraftPhotos(
                        old,
                        listOf(
                            photo,
                        ),
                        form,
                    )
                }
                .exceptionOrNull()
                is kotlinx.coroutines.CancellationException,
        )
        assertNull(
            store.fetchDraft { it },
        )
        store.upsertDraftForm(
            store.generation,
            draft(
                "new",
            ),
        )
        assertTrue(
            runCatching {
                    store.clearDraft(
                        old,
                    )
                }
                .exceptionOrNull()
                is kotlinx.coroutines.CancellationException,
        )
        assertEquals(
            "new",
            store.fetchDraft { it?.patientName },
        )
    }

    @Test
    fun failedPhotoReplacementPreservesOriginalFormAndPhotos() = runTest {
        val db = MemoryDatabase()
        val photo =
            UltrasoundExaminationDraftPhotoDB(
                "first",
                0,
                "image",
                null,
            )
        val original =
            draft(
                    "patient",
                )
                .copy(
                    photos =
                        listOf(
                            photo,
                        ),
                )
        db.examinationDraft.upsertDraftForm(
            db.examinationDraft.generation,
            original,
        )
        db.storage.beforeCommit = {
            throw IOException(
                "synthetic write failure",
            )
        }
        try {
            db.examinationDraft.replaceDraftPhotos(
                db.examinationDraft.generation,
                emptyList(),
                draft(
                    "other",
                ),
            )
            fail(
                "must propagate failure",
            )
        } catch (
        _: IOException,
        ) {}
        assertEquals(
            original,
            db.examinationDraft.fetchDraft { it },
        )
    }

    @Test
    fun lateGenerationCannotReplaceNewAttemptOrRecreateDeletedReport() = runTest {
        val db = MemoryDatabase()
        val original =
            report(
                "old",
            )
        db.examinationReports.setExaminationReport(
            original,
        )
        val next =
            original.copy(
                actualModelReport =
                    original.actualModelReport.copy(
                        generation =
                            UltrasoundReportGenerationDB(
                                "generating",
                                "new",
                                "request",
                                0,
                            ),
                    ),
            )
        db.examinationReports.updateExaminationReport(
            next,
        )
        db.examinationReports.updateGeneratedReport(
            original.id,
            "old",
            original.actualModelReport.copy(
                conclusion = "late",
            ),
        )
        assertEquals(
            next,
            db.examinationReports.fetchExaminationReports(
                10,
                0,
            ) {
                it.single()
            },
        )
        db.examinationReports.clearAllExaminationReports()
        try {
            db.examinationReports.updateGeneratedReport(
                original.id,
                "new",
                next.actualModelReport,
            )
            fail(
                "cannot recreate removed report",
            )
        } catch (
        _: DDatabaseError.ExaminationReportNotFound,
        ) {}
        assertEquals(
            0,
            db.examinationReports
                .fetchExaminationReportsCount(),
        )
    }

    @Test
    fun matchingGenerationUpdatesOnlyCurrentResponse() = runTest {
        val db = MemoryDatabase()
        val original =
            report(
                "current",
            )
        db.examinationReports.setExaminationReport(
            original,
        )
        val generated =
            original.actualModelReport.copy(
                conclusion = "complete",
            )
        db.examinationReports.updateGeneratedReport(
            original.id,
            "current",
            generated,
        )
        val saved =
            db.examinationReports.fetchExaminationReports(
                10,
                0,
            ) {
                it.single()
            }
        assertEquals(
            original.copy(
                actualModelReport = generated,
            ),
            saved,
        )
    }

    @Test
    fun interruptionUpdatesCurrentAndPreviousResponsesWithoutChangingOtherStatuses() = runTest {
        val db = MemoryDatabase()
        val original =
            report(
                "current",
            )
        val previous =
            original.actualModelReport.copy(
                id = "previous",
                generation =
                    UltrasoundReportGenerationDB(
                        "completed",
                        "previous",
                        null,
                        1,
                    ),
            )
        db.examinationReports.setExaminationReport(
            original.copy(
                previousModelReports =
                    listOf(
                        original.actualModelReport,
                        previous,
                    ),
            ),
        )
        db.examinationReports.updateGenerations(
            "generating",
            "interrupted",
        )
        val result =
            db.examinationReports.fetchExaminationReports(
                10,
                0,
            ) {
                it.single()
            }
        assertEquals(
            "interrupted",
            result.actualModelReport.generation?.status,
        )
        assertEquals(
            "interrupted",
            result.previousModelReports
                .first()
                .generation
                ?.status,
        )
        assertEquals(
            "completed",
            result.previousModelReports
                .last()
                .generation
                ?.status,
        )
    }

    @Test
    fun reportOrderUsesTimeAndPaginationClampsNegativeOffsets() = runTest {
        val db = MemoryDatabase()
        db.examinationReports.setExaminationReport(
            report(
                    "a",
                )
                .copy(
                    id = "earlier",
                    date = "2026-11-16T10:00:00+03:00",
                ),
        )
        db.examinationReports.setExaminationReport(
            report(
                    "b",
                )
                .copy(
                    id = "later",
                    date = "2026-11-16T08:00:00Z",
                ),
        )
        assertEquals(
            listOf(
                "later",
            ),
            db.examinationReports.fetchExaminationReports(
                1,
                -2,
            ) {
                it.map { report -> report.id }
            },
        )
        assertEquals(
            emptyList<String>(),
            db.examinationReports.fetchExaminationReports(
                0,
                0,
            ) {
                it.map { report -> report.id }
            },
        )
    }

    @Test
    fun recoveryKeyCannotBeWrittenAfterTheOwnerChanges() = runTest {
        val storage = MemoryKeyValueStore()
        val security =
            DSecurityDatabase(
                storage,
            )
        security.setBillingIdentity(
            BillingIdentityDB(
                "first",
                "first-token",
            ),
        )
        security.setBillingIdentity(
            BillingIdentityDB(
                "second",
                "second-token",
                "second-key",
            ),
        )
        try {
            security.setBillingRecoveryKey(
                "first",
                "late-key",
            )
            fail(
                "old owner cannot mutate current identity",
            )
        } catch (
        _: kotlinx.coroutines.CancellationException,
        ) {}
        assertEquals(
            BillingIdentityDB(
                "second",
                "second-token",
                "second-key",
            ),
            security.fetchBillingIdentity(),
        )
    }

    @Test
    fun failedClinicalClearKeepsAllRecordsAndCanRetry() = runTest {
        val db = MemoryDatabase()
        val generation = db.examinationDraft.generation
        val form =
            draft(
                "Fixture",
            )
        val photo =
            UltrasoundExaminationDraftPhotoDB(
                "first",
                0,
                "data",
                null,
            )
        db.examinationReports.setExaminationReport(
            report(
                "test",
            ),
        )
        db.examinationTemplates.upsertExaminationTemplate(
            UltrasoundExaminationTemplateDB(
                "template",
                "test",
                "Template",
                "Body",
            ),
        )
        db.examinationDraft.replaceDraftPhotos(
            generation,
            listOf(
                photo,
            ),
            form,
        )
        db.setUserEmail(
            "fixture@example.invalid",
        )
        val before = db.values.toMap()
        db.storage.beforeCommit = {
            throw IOException(
                "synthetic write failure",
            )
        }
        try {
            db.clearAll()
            fail(
                "Clear must propagate the error",
            )
        } catch (
        _: IOException,
        ) {}
        assertEquals(
            before,
            db.values.toMap(),
        )
        assertEquals(
            generation,
            db.examinationDraft.generation,
        )
        db.storage.beforeCommit = {}
        db.clearAll()
        assertTrue(
            db.values.isEmpty(),
        )
        assertNotEquals(
            generation,
            db.examinationDraft.generation,
        )
    }

    @Test
    fun clinicalClearPreservesBillingIdentityAndPendingCheckout() = runTest {
        val clinical = MemoryDatabase()
        val security =
            DSecurityDatabase(
                MemoryKeyValueStore(),
            )
        security.setBillingIdentity(
            BillingIdentityDB(
                "owner",
                "token",
            ),
        )
        security.setPendingPaymentData(
            "owner",
            "synthetic-checkout-identity",
        )
        clinical.setUserEmail(
            "fixture@example.invalid",
        )
        clinical.examinationDraft.upsertDraftForm(
            clinical.examinationDraft.generation,
            draft(
                "patient",
            ),
        )
        clinical.clearAll()
        assertNull(
            clinical.getUserEmail(),
        )
        assertNull(
            clinical.examinationDraft.fetchDraft { it },
        )
        assertEquals(
            "owner",
            security.fetchBillingIdentity()?.ownerId,
        )
        assertEquals(
            "synthetic-checkout-identity",
            security.getPendingPaymentData(),
        )
    }

    @Test
    fun fullResetClearsBothNamespacesIncludingPendingPaymentAndRestoresDefaults() = runTest {
        val clinical = MemoryDatabase()
        val storage = MemoryKeyValueStore()
        val security =
            DSecurityDatabase(
                storage,
            )
        clinical.setOnBoardingCompleted(
            true,
        )
        clinical.setUserEmail(
            "fixture@example.invalid",
        )
        clinical.setAcceptedLegal(
            "revision",
            "acceptance",
        )
        clinical.examinationDraft.upsertDraftForm(
            clinical.examinationDraft.generation,
            draft(
                "Fixture",
            ),
        )
        clinical.examinationReports.setExaminationReport(
            report(
                "fixture",
            ),
        )
        clinical.values["another_clinical_record"] = "fixture"
        security.setBillingIdentity(
            BillingIdentityDB(
                "owner",
                "token",
                "recovery",
            ),
        )
        security.setPendingPaymentData(
            "owner",
            "pending",
        )
        storage.values["another_secure_record"] = "fixture"
        repeat(
            2,
        ) {
            clinical.clearAll()
            security.clearAll()
        }
        assertTrue(
            clinical.values.isEmpty(),
        )
        assertTrue(
            storage.values.isEmpty(),
        )
        assertFalse(
            clinical.getOnBoardingCompleted(),
        )
        assertTrue(
            clinical.getIsNeedPatientConsent(),
        )
        assertNull(
            clinical.getAcceptedLegalDocumentDate(),
        )
        assertNull(
            clinical.examinationDraft.fetchDraft { it },
        )
        assertEquals(
            0,
            clinical.examinationReports
                .fetchExaminationReportsCount(),
        )
        assertNull(
            security.fetchBillingIdentity(),
        )
        assertNull(
            security.getPendingPaymentData(),
        )
    }

    @Test
    fun failedSecureClearPreservesIdentityAndPendingPaymentForRetry() = runTest {
        val storage = MemoryKeyValueStore()
        val security =
            DSecurityDatabase(
                storage,
            )
        val identity =
            BillingIdentityDB(
                "owner",
                "token",
                "recovery",
            )
        security.setBillingIdentity(
            identity,
        )
        security.setPendingPaymentData(
            "owner",
            "pending",
        )
        storage.beforeCommit = {
            throw IOException(
                "synthetic write failure",
            )
        }
        try {
            security.clearAll()
            fail(
                "Clear failure must propagate",
            )
        } catch (
        _: IOException,
        ) {}
        assertEquals(
            identity,
            security.fetchBillingIdentity(),
        )
        assertEquals(
            "pending",
            security.getPendingPaymentData(),
        )
        storage.beforeCommit = {}
        security.clearAll()
        assertTrue(
            storage.values.isEmpty(),
        )
    }

    private fun draft(
        name: String,
    ): UltrasoundExaminationDraftDB =
        UltrasoundExaminationDraftDB(
            "EX-1",
            name,
            "female",
            "1990-01-01",
            "170",
            "65",
            "",
            "findings",
            true,
            emptyList(),
        )

    private fun report(
        generationId: String,
    ): UltrasoundExaminationReportDB =
        UltrasoundExaminationReportDB(
            "report",
            "2026-11-16T00:00:00Z",
            SettingsAIDB(
                "speechRecognizer",
                "server",
                "model",
                false,
                null,
                null,
            ),
            UltrasoundExaminationDataDB(
                "type",
                emptyList(),
                "EX-1",
                "Patient",
                "female",
                "1990-01-01",
                null,
                null,
                null,
                "findings",
                true,
                true,
            ),
            UltrasoundExaminationModelReportDB(
                "model-report",
                "2026-11-16T00:00:00Z",
                "model",
                "description",
                "",
                null,
                generation =
                    UltrasoundReportGenerationDB(
                        "generating",
                        generationId,
                        "request",
                        0,
                    ),
            ),
            emptyList(),
        )
}
