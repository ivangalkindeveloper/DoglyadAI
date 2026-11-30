package com.medical.doglyad.ai.tests

import android.graphics.Rect
import android.view.View
import android.webkit.WebView
import androidx.compose.ui.test.junit4.ComposeContentTestRule
import androidx.test.espresso.Espresso.onView
import androidx.test.espresso.UiController
import androidx.test.espresso.ViewAction
import androidx.test.espresso.matcher.ViewMatchers.isAssignableFrom
import org.hamcrest.Matcher
import org.junit.Assert.*

object WebDocumentCaptureAssertions {
    fun assertReady(
        compose: ComposeContentTestRule,
        isScrollEnd: Boolean,
    ) {
        var webView: WebView? = null
        onView(
                isAssignableFrom(
                    WebView::class.java,
                ),
            )
            .perform(
                object : ViewAction {
                    override fun getConstraints(): Matcher<View> =
                        isAssignableFrom(
                            WebView::class.java,
                        )

                    override fun getDescription(): String = "Read visible native legal document"

                    override fun perform(
                        controller: UiController,
                        view: View,
                    ) {
                        webView = view as WebView
                    }
                },
            )
        val view =
            requireNotNull(
                webView,
            )
        var isReady = false
        compose.waitUntil(
            15000,
        ) {
            view.post {
                view.evaluateJavascript(
                    "document.readyState === 'complete' && document.fonts.status === 'loaded' && document.body.innerText.trim().length > 2000",
                ) {
                    isReady = it == "true"
                }
            }
            isReady
        }
        var isFrameReady = false
        val bounds = Rect()
        compose.runOnUiThread {
            assertTrue(
                view.isShown,
            )
            assertEquals(
                1f,
                view.alpha,
            )
            view.postVisualStateCallback(
                1,
                object : WebView.VisualStateCallback() {
                    override fun onComplete(
                        requestId: Long,
                    ) {
                        view.postOnAnimation {
                            view.getGlobalVisibleRect(
                                bounds,
                            )
                            isFrameReady = true
                        }
                    }
                },
            )
        }
        compose.waitUntil(
            15000,
        ) {
            isFrameReady
        }
        if (isScrollEnd) {
            var isAtEnd = false
            compose.runOnUiThread {
                view.evaluateJavascript(
                    "Math.abs(window.scrollY + window.innerHeight - document.documentElement.scrollHeight) < 3",
                ) {
                    isAtEnd = it == "true"
                }
            }
            compose.waitUntil(
                5000,
            ) {
                isAtEnd
            }
        }
        compose.waitForIdle()
        val image = RegressionCapture.screenshot()
        try {
            val inset = (view.resources.displayMetrics.density * 100).toInt()
            var darkPixels = 0
            for (y in
                (bounds.top + inset).coerceAtLeast(
                    0,
                ) until
                    (bounds.bottom - inset).coerceAtMost(
                        image.height,
                    ) step
                    3) {
                for (x in
                    (bounds.left + inset / 3).coerceAtLeast(
                        0,
                    ) until
                        (bounds.right - inset / 3)
                            .coerceAtMost(
                                image.width,
                            ) step
                        3) {
                    val color =
                        image.getPixel(
                            x,
                            y,
                        )
                    if (
                        android.graphics.Color.red(
                            color,
                        ) < 150 &&
                            android.graphics.Color.green(
                                color,
                            ) < 150 &&
                            android.graphics.Color.blue(
                                color,
                            ) < 150
                    )
                        darkPixels++
                }
            }
            assertTrue(
                "Legal document must contain rendered text, found $darkPixels dark samples",
                darkPixels > 100,
            )
        } finally {
            image.recycle()
        }
    }
}
