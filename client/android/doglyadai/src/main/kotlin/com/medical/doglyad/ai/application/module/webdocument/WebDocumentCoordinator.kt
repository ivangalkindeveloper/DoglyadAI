package com.medical.doglyad.ai.module.webdocument

import android.content.ActivityNotFoundException
import android.content.Intent
import android.webkit.*
import androidx.compose.runtime.*
import java.io.IOException

class WebDocumentCoordinator
constructor(
    private var topInset: Float,
    private var bottomInset: Float,
    private var onLoaded: () -> Unit,
    private var onFailed: (Throwable) -> Unit,
    private var isScrollEnd: Boolean,
) : WebViewClient() {
    private var webView: WebView? = null
    private val mutableIsLoaded =
        mutableStateOf(
            false,
        )
    private var appliedTopInset: Float? = null
    private var appliedBottomInset: Float? = null

    val isLoaded: State<Boolean>
        get() = mutableIsLoaded

    fun attach(
        view: WebView,
    ) {
        webView = view
        view.webViewClient = this
    }

    fun update(
        topInset: Float,
        bottomInset: Float,
        onLoaded: () -> Unit,
        onFailed: (Throwable) -> Unit,
        isScrollEnd: Boolean,
    ) {
        this.topInset = topInset
        this.bottomInset = bottomInset
        this.onLoaded = onLoaded
        this.onFailed = onFailed
        this.isScrollEnd = isScrollEnd
    }

    fun applyInsets(
        view: WebView,
    ) {
        if (webView !== view || !isLoaded.value) return
        if (appliedTopInset == topInset && appliedBottomInset == bottomInset) return
        appliedTopInset = topInset
        appliedBottomInset = bottomInset
        view.evaluateJavascript(
            "window.doglyadSetInsets && window.doglyadSetInsets(${WebDocumentViewModel.insetString(topInset)},${WebDocumentViewModel.insetString(bottomInset)})",
        ) {
            if (webView === view && isScrollEnd)
                view.evaluateJavascript(
                    "window.scrollTo(0, document.documentElement.scrollHeight)",
                    null,
                )
        }
    }

    fun release(
        view: WebView,
    ) {
        if (webView !== view) return
        webView = null
        view.webViewClient = WebViewClient()
        view.stopLoading()
        view.destroy()
    }

    override fun shouldOverrideUrlLoading(
        view: WebView,
        request: WebResourceRequest,
    ): Boolean {
        if (webView !== view) return true
        if (request.url.scheme != "mailto") return false
        try {
            view.context.startActivity(
                Intent(
                    Intent.ACTION_SENDTO,
                    request.url,
                ),
            )
        } catch (
        _: ActivityNotFoundException,
        ) {}

        return true
    }

    override fun onPageFinished(
        view: WebView,
        url: String,
    ) {
        if (webView !== view) return
        view.postVisualStateCallback(
            0,
            object : WebView.VisualStateCallback() {
                override fun onComplete(
                    requestId: Long,
                ) {
                    if (webView !== view) return
                    mutableIsLoaded.value = true
                    applyInsets(
                        view,
                    )
                    onLoaded()
                }
            },
        )
    }

    override fun onReceivedError(
        view: WebView,
        request: WebResourceRequest,
        error: WebResourceError,
    ) {
        if (webView === view && request.isForMainFrame)
            onFailed(
                IOException(
                    "Web document error ${error.errorCode}",
                ),
            )
    }

    override fun onReceivedHttpError(
        view: WebView,
        request: WebResourceRequest,
        response: WebResourceResponse,
    ) {
        if (webView === view && request.isForMainFrame)
            onFailed(
                IOException(
                    "Web document HTTP ${response.statusCode}",
                ),
            )
    }
}
