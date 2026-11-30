package com.medical.doglyad.ai.tests

import androidx.compose.ui.test.junit4.createComposeRule
import androidx.test.platform.app.InstrumentationRegistry
import com.medical.doglyad.ai.domain.*
import java.io.IOException
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.*
import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test

class UltrasoundRootInstrumentedTest constructor() {
    @get:Rule val compose = createComposeRule()
    private val context
        get() = InstrumentationRegistry.getInstrumentation().context

    @Test
    fun failedSettingsAndModelWritesDoNotPublishSharedStateAndNullNumbersRetainPriorValues() {
        val fixture =
            AndroidTestModuleFactory(
                context,
            )
        val root = fixture.ultrasound
        compose.setContent {}
        val initial = root.storedSettingsAI
        fixture.database.storage.beforeCommit = {
            throw IOException(
                "disk full",
            )
        }
        assertThrows(
            IOException::class.java,
        ) {
            runBlocking(
                Dispatchers.Main,
            ) {
                root.saveSettingsAI(
                    TranscriberType.speechRecognizer,
                    TranscriptParserType.geminiNano,
                    true,
                    .9,
                    1024,
                )
            }
        }
        assertEquals(
            initial,
            root.storedSettingsAI,
        )
        val model = fixture.container.ultrasoundExaminationNeuralModels.last()
        assertThrows(
            IOException::class.java,
        ) {
            runBlocking(
                Dispatchers.Main,
            ) {
                root.saveNeuralModel(
                    model,
                )
            }
        }
        assertEquals(
            initial.selectedNeuralModelId,
            root.neuralModel.id,
        )
        fixture.database.storage.beforeCommit = {}
        runBlocking(
            Dispatchers.Main,
        ) {
            root.saveNeuralModel(
                model,
            )
            root.saveSettingsAI(
                TranscriberType.speechRecognizer,
                TranscriptParserType.server,
                true,
                .9,
                1024,
            )
            root.saveSettingsAI(
                TranscriberType.tOne,
                TranscriptParserType.geminiNano,
                false,
                null,
                null,
            )
        }
        assertEquals(
            .9,
            root.temperature,
            0.0,
        )
        assertEquals(
            1024,
            root.maxTokens,
        )
        assertEquals(
            model.id,
            root.storedSettingsAI.selectedNeuralModelId,
        )
        assertEquals(
            TranscriptParserType.geminiNano,
            root.transcriptParserType,
        )
        assertEquals(
            root.storedSettingsAI,
            runBlocking {
                fixture.container.settingsAIRepository.getSettings()
            },
        )
    }

    @Test
    fun observersReadNewValuesOnlyAfterRequiredUserPreferenceWritesSucceed() {
        val fixture =
            AndroidTestModuleFactory(
                context,
            )
        val root = fixture.ultrasound
        val snapshots = mutableListOf<UserSettings>()
        val scope =
            CoroutineScope(
                SupervisorJob() + Dispatchers.Main.immediate,
            )
        compose.setContent {}
        runBlocking(
            Dispatchers.Main,
        ) {
            root
                .observeChanges()
                .onEach { snapshots += root.storedUserSettings }
                .launchIn(
                    scope,
                )
        }
        compose.waitUntil(
            5000,
        ) {
            snapshots.isNotEmpty()
        }
        fixture.database.storage.beforeCommit = {
            throw IOException(
                "locked",
            )
        }
        assertThrows(
            IOException::class.java,
        ) {
            runBlocking(
                Dispatchers.Main,
            ) {
                root.saveUserSettings(
                    "doctor@example.test",
                    false,
                    false,
                    false,
                    false,
                )
            }
        }
        compose.runOnIdle {
            assertEquals(
                1,
                snapshots.size,
            )
            assertEquals(
                fixture.container.initialUserSettings,
                root.storedUserSettings,
            )
        }
        fixture.database.storage.beforeCommit = {}
        runBlocking(
            Dispatchers.Main,
        ) {
            root.saveUserSettings(
                "doctor@example.test",
                false,
                false,
                false,
                false,
            )
        }
        compose.waitUntil(
            5000,
        ) {
            snapshots.size == 2
        }
        assertEquals(
            "doctor@example.test",
            snapshots.last().email,
        )
        assertFalse(
            snapshots.last().isNeedPatientConsent,
        )
        assertFalse(
            snapshots.last().isRecommendationsIncluded,
        )
        assertFalse(
            snapshots.last().isPhotoRemarks,
        )
        assertFalse(
            snapshots.last().isDescriptionRemarks,
        )
        runBlocking(
            Dispatchers.Main,
        ) {
            scope.cancel()
        }
    }

    @Test
    fun delayedTemplateRestorationDoesNotOverwriteANewerSelection() {
        lateinit var repository: TemplateRepositoryDouble
        val fixture =
            AndroidTestModuleFactory(
                context,
                makeTemplateRepository = {
                    TemplateRepositoryDouble(
                            it,
                        )
                        .also { repository = it }
                },
            )
        val type =
            fixture.container.ultrasoundExaminationTypeGroups.first().examinationTypes.first()
        val old =
            UltrasoundExaminationTemplate(
                ultrasoundExaminationType = type,
                name = "Old",
                content = "First",
            )
        val next =
            old.copy(
                id = "next",
                name = "New",
            )
        val started = CompletableDeferred<Unit>()
        val gate = CompletableDeferred<Unit>()
        val finished = CompletableDeferred<Unit>()
        runBlocking {
            fixture.container.templateRepository
                .saveTemplate(
                    old,
                )
            fixture.container.templateRepository
                .saveTemplate(
                    next,
                )
            fixture.container.templateRepository
                .setSelectedTemplateId(
                    old.id,
                )
        }
        repository.read = { _, _ ->
            started.complete(
                Unit,
            )
            gate.await()
            finished.complete(
                Unit,
            )
            old
        }
        compose.setContent {}
        compose.runOnIdle { fixture.ultrasound.onAppear() }
        compose.waitUntil(
            5000,
        ) {
            started.isCompleted
        }
        runBlocking(
            Dispatchers.Main,
        ) {
            fixture.ultrasound.selectTemplate(
                next,
            )
        }
        gate.complete(
            Unit,
        )
        compose.waitUntil(
            5000,
        ) {
            finished.isCompleted
        }
        compose.runOnIdle {
            assertEquals(
                next,
                fixture.ultrasound.template,
            )
        }
    }

    @Test
    fun savingAndDeletingSelectedTemplatesNotifiesOnlyAfterTheCompletePersistenceOperation() {
        val fixture =
            AndroidTestModuleFactory(
                context,
            )
        val root = fixture.ultrasound
        val type =
            fixture.container.ultrasoundExaminationTypeGroups.first().examinationTypes.first()
        val template =
            UltrasoundExaminationTemplate(
                ultrasoundExaminationType = type,
                name = "Name",
                content = "Content",
            )
        val edited =
            template.copy(
                content = "Updated content",
            )
        var callbacks = 0
        compose.setContent {}
        runBlocking(
            Dispatchers.Main,
        ) {
            root.saveTemplate(
                template,
            )
            root.selectTemplate(
                template,
            )
        }
        fixture.database.storage.beforeCommit = {
            throw IOException(
                "locked",
            )
        }
        assertThrows(
            IOException::class.java,
        ) {
            runBlocking(
                Dispatchers.Main,
            ) {
                root.saveTemplate(
                    edited,
                ) {
                    callbacks++
                }
            }
        }
        assertEquals(
            template,
            root.template,
        )
        assertEquals(
            0,
            callbacks,
        )
        assertThrows(
            IOException::class.java,
        ) {
            runBlocking(
                Dispatchers.Main,
            ) {
                root.deleteTemplate(
                    template.id,
                ) {
                    callbacks++
                }
            }
        }
        assertEquals(
            template,
            root.template,
        )
        assertEquals(
            0,
            callbacks,
        )
        fixture.database.storage.beforeCommit = {}
        runBlocking(
            Dispatchers.Main,
        ) {
            root.saveTemplate(
                edited,
            ) {
                assertEquals(
                    edited,
                    root.template,
                )
                callbacks++
            }
            root.deleteTemplate(
                template.id,
            ) {
                assertNull(
                    root.template,
                )
                callbacks++
            }
        }
        assertEquals(
            2,
            callbacks,
        )
        assertNull(
            runBlocking {
                fixture.container.templateRepository.getSelectedTemplateId()
            },
        )
        assertTrue(
            fixture.savedTemplates().isEmpty(),
        )
    }

    @Test
    fun missingSelectedTemplateClearsItsPersistedIdentifierOnAppearance() {
        val fixture =
            AndroidTestModuleFactory(
                context,
            )
        runBlocking {
            fixture.container.templateRepository
                .setSelectedTemplateId(
                    "missing",
                )
        }
        compose.setContent {}
        compose.runOnIdle { fixture.ultrasound.onAppear() }
        compose.waitUntil(
            5000,
        ) {
            runBlocking { fixture.container.templateRepository.getSelectedTemplateId() == null }
        }
        assertNull(
            fixture.ultrasound.template,
        )
    }
}
