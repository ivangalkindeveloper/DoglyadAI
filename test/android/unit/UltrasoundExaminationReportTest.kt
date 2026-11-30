package com.medical.doglyad.ai.tests

import com.medical.doglyad.ai.application.l10n.*
import com.medical.doglyad.ai.domain.*
import kotlinx.serialization.json.*
import org.junit.Assert.*
import org.junit.Test

class UltrasoundExaminationReportTest constructor() {
    private val json = Json
    private val strings: Map<String, String> =
        json.decodeFromString(
            checkNotNull(
                    javaClass.getResource(
                        "/strings-ru.json",
                    ),
                )
                .readText(),
        )
    private val l10n =
        L10N(
            Localization(
                "ru",
                strings,
                json.decodeFromString<VoiceLocalization>(
                    checkNotNull(
                            javaClass.getResource(
                                "/voice-ru.json",
                            ),
                        )
                        .readText(),
                ),
            ),
        )
    private val actual =
        UltrasoundExaminationModelReport(
            date = "2026-11-16T00:00:00Z",
            modelId = "model",
            description = "Actual description",
            conclusion = "Actual conclusion",
        )
    private val previous =
        actual.copy(
            id = "previous",
            description = "Previous description",
        )
    private val report =
        UltrasoundExaminationReport(
            date = "2026-11-16T00:00:00Z",
            settingsAI =
                SettingsAI(
                    TranscriberType.tOne,
                    TranscriptParserType.server,
                    "model",
                    false,
                ),
            examinationData =
                UltrasoundExaminationData(
                    "type",
                    listOf(
                        UltrasoundExaminationScanPhoto(
                            "photo",
                            "YWJj",
                        ),
                    ),
                    "EX-1",
                    "Test Patient",
                    PatientGender.female,
                    "1990-01-01T00:00:00Z",
                    null,
                    null,
                    "Complaints",
                    "Clinical findings",
                    true,
                    true,
                ),
            actualModelReport = actual,
            previousModelReports =
                listOf(
                    previous,
                ),
        )

    @Test
    fun selectedResponseCopyContainsOnlySelectedResponse() {
        val text =
            previous.plainText(
                l10n,
            )
        assertTrue(
            text.contains(
                "Previous description",
            ),
        )
        assertFalse(
            text.contains(
                "Actual description",
            ),
        )
        assertFalse(
            text.contains(
                "Test Patient",
            ),
        )
    }

    @Test
    fun examinationExportIncludesPatientAndCompletedResponseHistory() {
        val text =
            report.shareMessage(
                l10n,
            )
        assertTrue(
            text.contains(
                "Test Patient",
            ),
        )
        assertTrue(
            text.contains(
                "EX-1",
            ),
        )
        assertTrue(
            text.contains(
                "Clinical findings",
            ),
        )
        assertTrue(
            text.contains(
                "Actual description",
            ),
        )
        assertTrue(
            text.contains(
                "Previous description",
            ),
        )
    }

    @Test
    fun unfinishedPreviousResponseIsExcludedFromExport() {
        val failed =
            previous.copy(
                generation =
                    UltrasoundReportGeneration(
                        status =
                            UltrasoundReportGenerationStatus
                                .failed,
                    ),
            )
        assertFalse(
            report
                .copy(
                    previousModelReports =
                        listOf(
                            failed,
                        ),
                )
                .shareMessage(
                    l10n,
                )
                .contains(
                    "Previous description",
                ),
        )
    }

    @Test
    fun emailSubjectUsesTheServerTypeTitle() {
        val subject =
            report.shareSubject(
                mapOf(
                    "type" to
                        UltrasoundExaminationType(
                            "type",
                            "Server title",
                            emptyList(),
                        ),
                ),
                l10n,
            )
        assertTrue(
            subject.contains(
                "Server title",
            ),
        )
        assertTrue(
            subject.contains(
                "Test Patient",
            ),
        )
    }
}
