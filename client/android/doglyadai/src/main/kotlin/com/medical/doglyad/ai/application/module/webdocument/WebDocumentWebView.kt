package com.medical.doglyad.ai.module.webdocument

import android.annotation.SuppressLint
import android.content.Context
import android.net.Uri
import android.view.MotionEvent
import android.view.View
import android.webkit.*
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.viewinterop.AndroidView
import com.medical.doglyad.ai.ui.*

@SuppressLint(
    "SetJavaScriptEnabled",
)
@Composable
fun WebDocumentBottomSheetWebView(
    url: String,
    topInset: Float,
    bottomInset: Float,
    onLoaded: () -> Unit,
    onFailed: (Throwable) -> Unit,
    stateIdentifier: String = "webDocument.loading",
    html: String? = null,
    language: String = "en",
) {
    val theme = DTheme.current
    val isScrollEnd = LocalDPreviewScrollEnd.current
    val coordinator = remember {
        WebDocumentCoordinator(
            topInset,
            bottomInset,
            onLoaded,
            onFailed,
            isScrollEnd,
        )
    }
    val loaded by coordinator.isLoaded
    Box(
        Modifier.fillMaxSize()
            .testTag(
                if (loaded) stateIdentifier
                else "webDocument.contentLoading",
            ),
    ) {
        AndroidView(
            factory = { context ->
                WebDocumentWebView(
                        context,
                    )
                    .apply {
                        setBackgroundColor(
                            theme.color.grayscaleBackgroundWeak
                                .toArgb(),
                        )
                        settings.javaScriptEnabled = true
                        settings.allowFileAccess = false
                        settings.allowContentAccess = false
                        settings.cacheMode = WebSettings.LOAD_NO_CACHE
                        settings.mixedContentMode = WebSettings.MIXED_CONTENT_NEVER_ALLOW
                        coordinator.attach(
                            this,
                        )
                        val documentUrl =
                            Uri.parse(
                                    url,
                                )
                                .buildUpon()
                                .clearQuery()
                                .appendQueryParameter(
                                    "lang",
                                    language,
                                )
                                .appendQueryParameter(
                                    "topInset",
                                    WebDocumentViewModel
                                        .insetString(
                                            topInset,
                                        ),
                                )
                                .appendQueryParameter(
                                    "bottomInset",
                                    WebDocumentViewModel
                                        .insetString(
                                            bottomInset,
                                        ),
                                )
                                .build()
                                .toString()
                        if (html != null && com.medical.doglyad.ai.BuildConfig.DEBUG)
                            loadDataWithBaseURL(
                                documentUrl,
                                html,
                                "text/html",
                                "UTF-8",
                                null,
                            )
                        else
                            loadUrl(
                                documentUrl,
                            )
                    }
            },
            update = { view ->
                view.alpha = if (loaded && stateIdentifier == "webDocument.loaded") 1f else 0f
                coordinator.update(
                    topInset,
                    bottomInset,
                    onLoaded,
                    onFailed,
                    isScrollEnd,
                )
                coordinator.applyInsets(
                    view,
                )
            },
            modifier = Modifier.fillMaxSize(),
            onRelease = coordinator::release,
        )
    }
}

private class WebDocumentWebView
constructor(
    context: Context,
) :
    WebView(
        context,
    ) {
    private var lastTouchY = 0f

    override fun dispatchTouchEvent(
        event: MotionEvent,
    ): Boolean {
        when (event.actionMasked) {
            MotionEvent.ACTION_DOWN -> {
                lastTouchY = event.y
                parent?.requestDisallowInterceptTouchEvent(
                    canScrollVertically(
                        -1,
                    ) ||
                        canScrollVertically(
                            1,
                        ),
                )
            }
            MotionEvent.ACTION_MOVE -> {
                val delta = lastTouchY - event.y
                if (delta != 0f) {
                    parent
                        ?.requestDisallowInterceptTouchEvent(
                            canScrollVertically(
                                if (delta > 0f) 1 else -1,
                            ),
                        )
                    lastTouchY = event.y
                }
            }
            MotionEvent.ACTION_UP,
            MotionEvent.ACTION_CANCEL ->
                parent?.requestDisallowInterceptTouchEvent(
                    false,
                )
        }
        return super.dispatchTouchEvent(
            event,
        )
    }
}
