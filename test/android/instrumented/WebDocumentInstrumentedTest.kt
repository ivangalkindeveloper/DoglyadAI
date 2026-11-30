package com.medical.doglyad.ai.tests

import android.view.View
import android.webkit.WebView
import androidx.compose.runtime.*
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.test.platform.app.InstrumentationRegistry
import com.medical.doglyad.ai.module.webdocument.*
import com.medical.doglyad.ai.ui.DThemeWrapperModifier
import java.io.IOException
import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test

class WebDocumentInstrumentedTest constructor() {
    @get:Rule val compose = createComposeRule()
    private val context
        get() = InstrumentationRegistry.getInstrumentation().context

    @Test
    fun failedAttemptCannotCompleteOrFailANewerRetry() {
        val fixture =
            AndroidTestModuleFactory(
                context,
            )
        val model =
            WebDocumentViewModel(
                arguments =
                    WebDocumentArguments(
                        "https://fixture.invalid",
                        "Document",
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
        val first = model.state.value
        model.onTapRetry()
        assertSame(
            first,
            model.state.value,
        )
        model.onDocumentFailed(
            IOException(),
            first,
        )
        assertTrue(
            model.state.value is WebDocumentErrorState,
        )
        model.onTapRetry()
        val retry = model.state.value
        assertNotSame(
            first,
            retry,
        )
        model.onDocumentLoaded(
            first,
        )
        model.onDocumentFailed(
            IOException(),
            first,
        )
        assertSame(
            retry,
            model.state.value,
        )
        model.onDocumentLoaded(
            retry,
        )
        val success = model.state.value
        assertTrue(
            success is WebDocumentSuccessState,
        )
        model.onTapRetry()
        assertSame(
            success,
            model.state.value,
        )
    }

    @Test
    fun realWebViewLoadsSharedLegalHTMLAndAppliesLanguageAndInsets() {
        val fixture =
            AndroidTestModuleFactory(
                context,
            )
        val model =
            WebDocumentViewModel(
                arguments =
                    WebDocumentPreviewDocument.privacyPolicy
                        .arguments(
                            fixture.container,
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
        val html =
            WebDocumentPreviewDocument.privacyPolicy.html(
                InstrumentationRegistry.getInstrumentation()
                    .targetContext,
            )
        compose.setContent {
            DThemeWrapperModifier {
                WebDocumentBottomSheetView(
                    model,
                    html,
                )
            }
        }
        compose.waitUntil(
            15000,
        ) {
            model.state.value is WebDocumentSuccessState
        }
        compose
            .onNodeWithTag(
                "webDocument.loaded",
            )
            .assertExists()
        compose
            .onNodeWithTag(
                "webDocument.retry",
            )
            .assertDoesNotExist()
        var result: String? = null
        androidx.test.espresso.Espresso.onView(
                androidx.test.espresso.matcher.ViewMatchers
                    .isAssignableFrom(
                        WebView::class.java,
                    ),
            )
            .perform(
                object : androidx.test.espresso.ViewAction {
                    override fun getConstraints(): org.hamcrest.Matcher<View> =
                        androidx.test.espresso.matcher.ViewMatchers
                            .isAssignableFrom(
                                WebView::class.java,
                            )

                    override fun getDescription(): String = "Read native document layout"

                    override fun perform(
                        controller:
                            androidx.test.espresso.UiController,
                        view: View,
                    ) {
                        (view as WebView).evaluateJavascript(
                            "JSON.stringify({language:document.documentElement.lang,top:getComputedStyle(document.documentElement).getPropertyValue('--inset-top'),hidden:document.getElementById('content-en').classList.contains('hidden')})",
                        ) {
                            result = it
                        }
                    }
                },
            )
        compose.waitUntil(
            5000,
        ) {
            result != null
        }
        val decoded =
            org.json.JSONObject(
                org.json
                    .JSONTokener(
                        result,
                    )
                    .nextValue() as String,
            )
        assertEquals(
            "ru",
            decoded.getString(
                "language",
            ),
        )
        assertTrue(
            decoded.getBoolean(
                "hidden",
            ),
        )
        assertTrue(
            decoded
                .getString(
                    "top",
                )
                .removeSuffix(
                    "px",
                )
                .toFloat() > 0,
        )
    }

    @Test
    fun nativeRequestFailureShowsErrorAndRetryKeepsTheSheetUsable() {
        val fixture =
            AndroidTestModuleFactory(
                context,
            )
        val model =
            WebDocumentViewModel(
                arguments =
                    WebDocumentArguments(
                        "http://127.0.0.1:1/unavailable-document",
                        "Document",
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
                WebDocumentBottomSheetView(
                    model,
                )
            }
        }
        compose.waitUntil(
            10000,
        ) {
            model.state.value is WebDocumentErrorState
        }
        compose
            .onNodeWithTag(
                "webDocument.failed",
            )
            .assertExists()
        val failed = model.state.value
        compose
            .onNodeWithTag(
                "webDocument.retry",
            )
            .assertIsEnabled()
            .performClick()
        compose.waitUntil(
            10000,
        ) {
            model.state.value is WebDocumentErrorState && model.state.value !== failed
        }
        compose
            .onNodeWithTag(
                "bottomSheet.close",
            )
            .assertIsEnabled()
        assertNotNull(
            fixture.messager.message.value,
        )
    }

    @Test
    fun releasedNativeViewCannotSendACompletionToTheOwner() {
        var completions = 0
        compose.runOnIdle {
            val view =
                WebView(
                    InstrumentationRegistry.getInstrumentation()
                        .targetContext,
                )
            val coordinator =
                WebDocumentCoordinator(
                    0f,
                    0f,
                    { completions++ },
                    { fail() },
                    false,
                )
            coordinator.attach(
                view,
            )
            coordinator.release(
                view,
            )
            coordinator.onPageFinished(
                view,
                "https://fixture.invalid",
            )
            assertEquals(
                0,
                completions,
            )
        }
    }
}
