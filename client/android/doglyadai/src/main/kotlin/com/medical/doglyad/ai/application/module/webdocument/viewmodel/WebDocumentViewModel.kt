package com.medical.doglyad.ai.module.webdocument

import com.medical.doglyad.ai.application.analytics.*
import com.medical.doglyad.ai.application.l10n.L10NKey
import com.medical.doglyad.ai.application.router.DRouter
import com.medical.doglyad.ai.application.viewmodel.DModuleViewModel
import com.medical.doglyad.ai.core.DependencyContainer
import com.medical.doglyad.ai.domain.*
import com.medical.doglyad.ai.ui.DMessager
import com.medical.doglyad.ai.utility.extension.showUnknownError
import java.util.Locale

class WebDocumentViewModel
constructor(
    private val messager: DMessager,
    container: DependencyContainer,
    router: DRouter,
    getSubscriptionStatus: () -> SubscriptionStatus?,
    observeSubscriptionStatus:
        () -> kotlinx.coroutines.flow.Flow<
                SubscriptionStatus?
            >,
    onSubscriptionStatusUpdated:
        (SubscriptionStatus?) -> Unit,
    getSettingsAI: () -> SettingsAI,
    onRefreshSubscriptionStatus: suspend () -> Unit,
    private val arguments: WebDocumentArguments,
) :
    DModuleViewModel<WebDocumentStateInterface>(
        WebDocumentLoadingState(),
        container = container,
        router = router,
        getSubscriptionStatus = getSubscriptionStatus,
        observeSubscriptionStatus =
            observeSubscriptionStatus,
        getSettingsAI = getSettingsAI,
        onRefreshSubscriptionStatus =
            onRefreshSubscriptionStatus,
        onSubscriptionStatusUpdated =
            onSubscriptionStatusUpdated,
        analyticsDestination =
            AnalyticsRouteDestination.BottomSheet(
                AnalyticsBottomSheet.webDocument,
            ),
        analyticsParameters =
            AnalyticsParameters.document(
                arguments.url,
            ),
    ) {
    val url = arguments.url
    val title = arguments.title

    val documentStateIdentifier: String
        get() =
            when (state.value) {
                is WebDocumentSuccessState -> "webDocument.loaded"
                is WebDocumentErrorState -> "webDocument.failed"
                is WebDocumentLoadingState -> "webDocument.loading"
            }

    fun onTapBack() = coordinator.dismissSheet()

    fun onTapRetry() {
        when (state.value) {
            is WebDocumentErrorState ->
                emit(
                    WebDocumentLoadingState(),
                )
            is WebDocumentLoadingState,
            is WebDocumentSuccessState -> Unit
        }
    }

    fun onDocumentLoaded(
        sourceState: WebDocumentStateInterface,
    ) {
        if (state.value !== sourceState || isPreviewSnapshot) return
        emit(
            WebDocumentSuccessState(),
        )
    }

    fun onDocumentFailed(
        error: Throwable,
        sourceState: WebDocumentStateInterface,
    ) {
        if (state.value !== sourceState || isPreviewSnapshot) return
        emit(
            WebDocumentErrorState(
                error,
            ),
        )
        messager.showUnknownError(
            l10n,
        )
    }

    companion object {
        fun insetString(
            value: Float,
        ): String =
            String.format(
                Locale.ROOT,
                "%.2f",
                value.coerceAtLeast(
                    0f,
                ),
            )
    }
}
