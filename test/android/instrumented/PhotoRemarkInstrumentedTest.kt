package com.medical.doglyad.ai.tests

import androidx.compose.runtime.*
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.test.platform.app.InstrumentationRegistry
import com.medical.doglyad.ai.module.photoremark.*
import com.medical.doglyad.ai.module.photoview.*
import com.medical.doglyad.ai.ui.DThemeWrapperModifier
import com.medical.doglyad.ai.utility.mock.ModulePreviewFactory
import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test

class PhotoRemarkInstrumentedTest constructor() {
    @get:Rule val compose = createComposeRule()

    @Test
    fun markerOpensItsSharedTitleAndMarkdownAndBackDismissesTheRemark() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val factory =
            ModulePreviewFactory(
                context,
            )
        val point =
            PhotoViewPreviewFactory.remarks(
                    factory.photos,
                )
                .first()
                .points
                .first()
        val photo =
            PhotoViewViewModel(
                arguments =
                    PhotoViewArguments(
                        getPhotos = { factory.photos },
                        getPhotoRemarks = {
                            PhotoViewPreviewFactory.remarks(
                                factory.photos,
                            )
                        },
                        initialPhotoID =
                            factory.photos.first().id,
                    ),
                container = factory.container,
                router = factory.router,
                messager = factory.messager,
                getSettingsAI = factory.getSettingsAI,
                getSubscriptionStatus =
                    factory.getSubscriptionStatus,
                observeSubscriptionStatus =
                    factory.observeSubscriptionStatus,
                onSubscriptionStatusUpdated =
                    factory.onSubscriptionStatusUpdated,
                onRefreshSubscriptionStatus =
                    factory.onRefreshSubscriptionStatus,
            )
        compose.setContent {
            val routes by factory.router.state.collectAsState()
            DThemeWrapperModifier {
                PhotoViewScreenView(
                    photo,
                )
                (routes.sheetEntry?.route?.arguments as? PhotoRemarkArguments)?.let { arguments ->
                    val model =
                        remember(
                            arguments,
                        ) {
                            PhotoRemarkViewModel(
                                arguments = arguments,
                                container =
                                    factory.container,
                                router = factory.router,
                                getSettingsAI =
                                    factory.getSettingsAI,
                                getSubscriptionStatus =
                                    factory
                                        .getSubscriptionStatus,
                                observeSubscriptionStatus =
                                    factory
                                        .observeSubscriptionStatus,
                                onSubscriptionStatusUpdated =
                                    factory
                                        .onSubscriptionStatusUpdated,
                                onRefreshSubscriptionStatus =
                                    factory
                                        .onRefreshSubscriptionStatus,
                            )
                        }
                    PhotoRemarkBottomSheetView(
                        model,
                    )
                }
            }
        }
        val toggle =
            compose.onNodeWithTag(
                "photoView.remarksVisible",
            )
        toggle.assertIsOn().performTouchInput {
            click(
                center,
            )
        }
        compose.waitUntil(
            5000,
        ) {
            !photo.state.value.isRemarksVisible
        }
        toggle.assertIsOff()
        compose
            .onNodeWithTag(
                "photoView.remark.${point.id}",
            )
            .assertDoesNotExist()
        toggle.performTouchInput {
            click(
                center,
            )
        }
        compose.waitUntil(
            5000,
        ) {
            photo.state.value.isRemarksVisible
        }
        toggle.assertIsOn()
        compose
            .onNodeWithTag(
                "photoView.remark.${point.id}",
            )
            .performClick()
        compose.runOnIdle {
            val arguments = factory.router.sheet!!.arguments as PhotoRemarkArguments
            assertEquals(
                point.title,
                arguments.title,
            )
            assertEquals(
                point.description,
                arguments.description,
            )
        }
        compose
            .onNode(
                hasText(
                    point.title,
                ) and
                    hasAnyAncestor(
                        hasTestTag(
                            "photoRemark.sheet",
                        ),
                    ),
            )
            .assertIsDisplayed()
        compose
            .onNodeWithText(
                point.description,
            )
            .assertIsDisplayed()
        compose
            .onNodeWithTag(
                "photoRemark.back",
            )
            .assertIsEnabled()
            .performClick()
        compose.runOnIdle {
            assertNull(
                factory.router.sheet,
            )
        }
    }
}
