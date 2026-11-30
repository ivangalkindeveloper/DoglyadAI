package com.medical.doglyad.ai.tests

import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.test.platform.app.InstrumentationRegistry
import com.medical.doglyad.ai.domain.*
import com.medical.doglyad.ai.module.photoview.*
import com.medical.doglyad.ai.ui.DThemeWrapperModifier
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.*
import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test

class PhotoViewInstrumentedTest constructor() {
    @get:Rule val compose = createComposeRule()

    @Test
    fun nativeGalleryRendersTheSelectedPhotoZoomsAndDisplaysItsRemainingNeighbor() {
        val fixture =
            AndroidTestModuleFactory(
                InstrumentationRegistry.getInstrumentation()
                    .context,
            )
        val bitmap =
            android.graphics.Bitmap.createBitmap(
                16,
                24,
                android.graphics.Bitmap.Config.ARGB_8888,
            )
        bitmap.eraseColor(
            android.graphics.Color.BLUE,
        )
        val bytes =
            java.io
                .ByteArrayOutputStream()
                .apply {
                    bitmap.compress(
                        android.graphics.Bitmap.CompressFormat
                            .PNG,
                        100,
                        this,
                    )
                }
                .toByteArray()
        bitmap.recycle()
        val image =
            android.util.Base64.encodeToString(
                bytes,
                android.util.Base64.NO_WRAP,
            )
        val source =
            MutableStateFlow(
                listOf(
                    UltrasoundExaminationScanPhoto(
                        "a",
                        image,
                    ),
                    UltrasoundExaminationScanPhoto(
                        "b",
                        image,
                    ),
                ),
            )
        val model =
            PhotoViewViewModel(
                arguments =
                    PhotoViewArguments(
                        getPhotos = { source.value },
                        observePhotoChanges = {
                            source.map { it to emptyList() }
                        },
                        initialPhotoID = "b",
                        onDelete = { photo ->
                            source.value = source.value.filter { it.id != photo.id }
                        },
                    ),
                container = fixture.container,
                router = fixture.router,
                messager = fixture.messager,
                getSettingsAI = fixture.getSettingsAI,
                getSubscriptionStatus =
                    fixture.getSubscriptionStatus,
                observeSubscriptionStatus =
                    fixture.observeSubscriptionStatus,
                onSubscriptionStatusUpdated =
                    fixture.onSubscriptionStatusUpdated,
                onRefreshSubscriptionStatus =
                    fixture.onRefreshSubscriptionStatus,
            )
        compose.setContent {
            DThemeWrapperModifier {
                PhotoViewScreenView(
                    model,
                )
            }
        }
        compose.runOnIdle { model.onAppear() }
        compose
            .onNodeWithTag(
                "photoView.image.b.offset.0.0.scale.100",
            )
            .assertIsDisplayed()
            .performTouchInput {
                doubleClick(
                    center,
                )
            }
        compose
            .onNode(
                SemanticsMatcher(
                    "Selected photo at 250 percent",
                ) { node ->
                    val tag =
                        if (
                            node.config.contains(
                                SemanticsProperties.TestTag,
                            )
                        )
                            node.config[SemanticsProperties.TestTag]
                        else ""
                    tag.startsWith(
                        "photoView.image.b.",
                    ) &&
                        tag.endsWith(
                            ".scale.250",
                        )
                },
            )
            .assertIsDisplayed()
        compose
            .onNodeWithTag(
                "photoView.delete",
            )
            .performClick()
        compose.waitUntil(
            5000,
        ) {
            model.state.value.selectedPhotoID == "a"
        }
        compose
            .onNodeWithTag(
                "photoView.image.a.offset.0.0.scale.100",
            )
            .assertIsDisplayed()
        compose.runOnIdle { model.onDisappear() }
    }

    @Test
    fun selectedPhotoSurvivesLiveChangesAndDeletionUsesTheNearestRemainingPosition() {
        val fixture =
            AndroidTestModuleFactory(
                InstrumentationRegistry.getInstrumentation()
                    .context,
            )
        val source =
            MutableStateFlow(
                listOf(
                    UltrasoundExaminationScanPhoto(
                        "a",
                        "a",
                    ),
                    UltrasoundExaminationScanPhoto(
                        "b",
                        "b",
                    ),
                    UltrasoundExaminationScanPhoto(
                        "c",
                        "c",
                    ),
                ),
            )
        val model =
            PhotoViewViewModel(
                arguments =
                    PhotoViewArguments(
                        getPhotos = { source.value },
                        observePhotoChanges = {
                            source.map { it to emptyList() }
                        },
                        initialPhotoID = "b",
                        onDelete = { photo ->
                            source.value = source.value.filter { it.id != photo.id }
                        },
                    ),
                container = fixture.container,
                router = fixture.router,
                messager = fixture.messager,
                getSettingsAI = fixture.getSettingsAI,
                getSubscriptionStatus =
                    fixture.getSubscriptionStatus,
                observeSubscriptionStatus =
                    fixture.observeSubscriptionStatus,
                onSubscriptionStatusUpdated =
                    fixture.onSubscriptionStatusUpdated,
                onRefreshSubscriptionStatus =
                    fixture.onRefreshSubscriptionStatus,
            )
        compose.setContent {}
        compose.runOnIdle {
            model.onAppear()
            assertEquals(
                "b",
                model.state.value.selectedPhotoID,
            )
            assertEquals(
                2,
                model.state.value.currentPage,
            )
            model.onTapDelete()
        }
        compose.waitUntil(
            5000,
        ) {
            model.state.value.photos.size == 2
        }
        compose.runOnIdle {
            assertEquals(
                "c",
                model.state.value.selectedPhotoID,
            )
            model.onTapDelete()
            assertEquals(
                "a",
                model.state.value.selectedPhotoID,
            )
            model.onTapDelete()
            assertTrue(
                model.state.value.photos.isEmpty(),
            )
            model.onDisappear()
        }
    }

    @Test
    fun visibilityEditCancelsLateStorageReadAndPersistsBeforeUpdatingState() {
        lateinit var repository: PhotoUserSettingsRepositoryDouble
        val fixture =
            AndroidTestModuleFactory(
                InstrumentationRegistry.getInstrumentation()
                    .context,
                makeUserSettingsRepository = {
                    PhotoUserSettingsRepositoryDouble(
                            it,
                        )
                        .also { repository = it }
                },
            )
        val read = CompletableDeferred<Boolean>()
        val started = CompletableDeferred<Unit>()
        val finished = CompletableDeferred<Unit>()
        repository.read = {
            started.complete(
                Unit,
            )
            val result =
                withContext(
                    NonCancellable,
                ) {
                    read.await()
                }
            finished.complete(
                Unit,
            )
            result
        }
        val model =
            PhotoViewViewModel(
                arguments =
                    PhotoViewArguments(
                        getPhotos = {
                            listOf(
                                UltrasoundExaminationScanPhoto(
                                    "a",
                                    "a",
                                ),
                            )
                        },
                        initialPhotoID = "a",
                    ),
                container = fixture.container,
                router = fixture.router,
                messager = fixture.messager,
                getSettingsAI = fixture.getSettingsAI,
                getSubscriptionStatus =
                    fixture.getSubscriptionStatus,
                observeSubscriptionStatus =
                    fixture.observeSubscriptionStatus,
                onSubscriptionStatusUpdated =
                    fixture.onSubscriptionStatusUpdated,
                onRefreshSubscriptionStatus =
                    fixture.onRefreshSubscriptionStatus,
            )
        compose.setContent {}
        compose.runOnIdle { model.onAppear() }
        compose.waitUntil(
            5000,
        ) {
            started.isCompleted
        }
        compose.runOnIdle {
            model.setRemarksVisibility(
                false,
            )
        }
        compose.waitUntil(
            5000,
        ) {
            !model.state.value.isRemarksVisible
        }
        compose.runOnIdle {
            assertEquals(
                false,
                fixture.savedUserSettings()?.isRemarksVisible,
            )
            read.complete(
                true,
            )
        }
        compose.waitUntil(
            5000,
        ) {
            finished.isCompleted
        }
        compose.runOnIdle {
            assertFalse(
                model.state.value.isRemarksVisible,
            )
            model.onDisappear()
        }
    }

    @Test
    fun failedVisibilityWriteKeepsThePreviousPreference() {
        lateinit var repository: PhotoUserSettingsRepositoryDouble
        val fixture =
            AndroidTestModuleFactory(
                InstrumentationRegistry.getInstrumentation()
                    .context,
                makeUserSettingsRepository = {
                    PhotoUserSettingsRepositoryDouble(
                            it,
                        )
                        .also { repository = it }
                },
            )
        repository.save = {
            throw java.io.IOException(
                "Synthetic storage failure",
            )
        }
        val model =
            PhotoViewViewModel(
                arguments =
                    PhotoViewArguments(
                        getPhotos = {
                            listOf(
                                UltrasoundExaminationScanPhoto(
                                    "a",
                                    "a",
                                ),
                            )
                        },
                        initialPhotoID = "a",
                    ),
                container = fixture.container,
                router = fixture.router,
                messager = fixture.messager,
                getSettingsAI = fixture.getSettingsAI,
                getSubscriptionStatus =
                    fixture.getSubscriptionStatus,
                observeSubscriptionStatus =
                    fixture.observeSubscriptionStatus,
                onSubscriptionStatusUpdated =
                    fixture.onSubscriptionStatusUpdated,
                onRefreshSubscriptionStatus =
                    fixture.onRefreshSubscriptionStatus,
            )
        compose.setContent {}
        compose.runOnIdle {
            model.onAppear()
            model.setRemarksVisibility(
                false,
            )
        }
        compose.runOnIdle {
            assertTrue(
                model.state.value.isRemarksVisible,
            )
            assertNull(
                fixture.savedUserSettings(),
            )
            model.onDisappear()
        }
    }
}
