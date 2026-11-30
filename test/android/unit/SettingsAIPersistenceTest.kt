package com.medical.doglyad.ai.tests

import com.medical.doglyad.ai.database.SettingsAIDB
import com.medical.doglyad.ai.domain.*
import com.medical.doglyad.ai.repository.SettingsAIRepository
import kotlinx.coroutines.test.runTest
import kotlinx.serialization.SerializationException
import kotlinx.serialization.json.Json
import org.junit.Assert.*
import org.junit.Test

class SettingsAIPersistenceTest constructor() {
    @Test
    fun repositoryReadsUnknownAndAbsentChoicesWithoutLosingOtherSettings() = runTest {
        val database = MemoryDatabase()
        val repository =
            SettingsAIRepository(
                database,
                Json,
            )
        for (value in
            listOf<String?>(
                null,
                "",
                " ",
                "future",
            )) {
            database.values["settingsAI"] =
                Json.encodeToString(
                    SettingsAIDB(
                        value,
                        value,
                        "model",
                        true,
                        .5,
                        512,
                    ),
                )
            val settings =
                checkNotNull(
                    repository.getSettings(),
                )
            assertEquals(
                TranscriberType.speechRecognizer,
                settings.transcriberType,
            )
            assertEquals(
                TranscriptParserType.server,
                settings.transcriptParserType,
            )
            assertEquals(
                "model",
                settings.selectedNeuralModelId,
            )
            assertTrue(
                settings.isMarkdown,
            )
            assertEquals(
                .5,
                settings.temperature,
            )
            assertEquals(
                512,
                settings.maxTokens,
            )
        }
        database.values["settingsAI"] =
            Json.encodeToString(
                SettingsAIDB(
                    " tOne ",
                    " geminiNano ",
                ),
            )
        val settings =
            checkNotNull(
                repository.getSettings(),
            )
        assertEquals(
            TranscriberType.tOne,
            settings.transcriberType,
        )
        assertEquals(
            TranscriptParserType.geminiNano,
            settings.transcriptParserType,
        )
        assertFalse(
            settings.isMarkdown,
        )
    }

    @Test
    fun localSpeechAndGeminiNanoSurviveStorageRoundTrip() = runTest {
        val database = MemoryDatabase()
        val repository =
            SettingsAIRepository(
                database,
                Json,
            )
        val settings =
            SettingsAI(
                TranscriberType.speechRecognizer,
                TranscriptParserType.geminiNano,
                "model",
                true,
                .2,
                1024,
            )
        repository.saveSettings(
            settings,
        )
        assertEquals(
            settings,
            repository.getSettings(),
        )
        assertEquals(
            "geminiNano",
            Json.decodeFromString<SettingsAIDB>(
                    checkNotNull(
                        database.values["settingsAI"],
                    ),
                )
                .transcriptParserType,
        )
    }

    @Test
    fun preferencesAreTrimmedAndOnlyUnknownValuesUseExplicitDefaults() {
        val recognized =
            SettingsAI.fromDB(
                SettingsAIDB(
                    " tOne\n",
                    " geminiNano ",
                    "model",
                    true,
                    .5,
                    512,
                ),
            )
        assertEquals(
            TranscriberType.tOne,
            recognized.transcriberType,
        )
        assertEquals(
            TranscriptParserType.geminiNano,
            recognized.transcriptParserType,
        )
        for (value in
            listOf(
                null,
                "",
                " ",
                "unknown",
            )) {
            val fallback =
                SettingsAI.fromDB(
                    SettingsAIDB(
                        value,
                        value,
                        "model",
                        true,
                        .5,
                        512,
                    ),
                )
            assertEquals(
                TranscriberType.speechRecognizer,
                fallback.transcriberType,
            )
            assertEquals(
                TranscriptParserType.server,
                fallback.transcriptParserType,
            )
            assertEquals(
                "model",
                fallback.selectedNeuralModelId,
            )
            assertTrue(
                fallback.isMarkdown,
            )
            assertEquals(
                .5,
                fallback.temperature,
            )
        }
    }

    @Test
    fun corruptStoragePropagatesInsteadOfBecomingAbsentSettings() = runTest {
        val database = MemoryDatabase()
        database.values["settingsAI"] = "{broken"
        try {
            SettingsAIRepository(
                    database,
                    Json,
                )
                .getSettings()
            fail(
                "Corrupt settings cannot look absent",
            )
        } catch (
        _: SerializationException,
        ) {}
        assertEquals(
            "{broken",
            database.values["settingsAI"],
        )
    }
}
