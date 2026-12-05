package com.medical.doglyad.ai.application.viewmodel

import androidx.compose.runtime.*
import androidx.lifecycle.viewModelScope
import com.medical.doglyad.ai.application.analytics.*
import com.medical.doglyad.ai.application.coordinator.Coordinator
import com.medical.doglyad.ai.domain.*
import com.medical.doglyad.ai.network.DHttpError
import io.ivangalkindeveloper.handler.Handler
import java.io.IOException
import java.util.UUID
import kotlinx.coroutines.*

open class DModuleViewModel<S>
constructor(
    state: S,
    val container:
        com.medical.doglyad.ai.core.DependencyContainer,
    val router:
        com.medical.doglyad.ai.application.router.DRouter,
    protected val getSubscriptionStatus:
        () -> SubscriptionStatus?,
    private val observeSubscriptionStatus:
        () -> kotlinx.coroutines.flow.Flow<
                SubscriptionStatus?
            >,
    protected val getSettingsAI: () -> SettingsAI,
    private val onRefreshSubscriptionStatus:
        suspend () -> Unit,
    protected val onSubscriptionStatusUpdated:
        (SubscriptionStatus?) -> Unit,
    private val analyticsDestination:
        AnalyticsRouteDestination,
    private val analyticsParameters: AnalyticsParameters =
        AnalyticsParameters.empty,
) :
    DStateViewModel<S>(
        state,
    ) {
    var subscriptionStatus by
        mutableStateOf(
            getSubscriptionStatus(),
        )
        private set

    private var subscriptionObservation: Job? = null
    val coordinator =
        Coordinator(
            container,
            router,
            getSubscriptionStatus,
            onSubscriptionStatusUpdated,
        )
    protected val handler =
        Handler(
            viewModelScope,
            DHttpError::class,
            IOException::class,
        )
    protected var operationTask: Job? = null
    protected var isPreviewSnapshot = false
        private set

    private var isInitialized = false
    private var localOperationID: UUID? = null

    val analytics: AnalyticsManager
        get() = container.analytics

    val l10n
        get() = container.l10n

    val isFullAccess: Boolean
        get() = container.applicationConfig.subscriptionMode.isFullAccess

    val availableRequestCount: Int?
        get() = if (isFullAccess) null else subscriptionStatus?.availableCountPerDay ?: 0

    open val settingsAI: SettingsAI
        get() = getSettingsAI()

    fun preparePreview(
        state: S,
    ) {
        check(
            com.medical.doglyad.ai.BuildConfig.DEBUG,
        )
        isPreviewSnapshot = true
        emit(
            state,
        )
    }

    open fun onAppear() {
        if (isPreviewSnapshot) return
        when (val destination = analyticsDestination) {
            is AnalyticsRouteDestination.Screen ->
                analytics.screenViewed(
                    destination.screen,
                    analyticsParameters,
                )
            is AnalyticsRouteDestination.BottomSheet ->
                analytics.bottomSheetViewed(
                    destination.bottomSheet,
                    analyticsParameters,
                )
        }
        if (subscriptionObservation == null) {
            subscriptionObservation =
                viewModelScope.launch(
                    start = CoroutineStart.UNDISPATCHED,
                ) {
                    observeSubscriptionStatus().collect { status ->
                        subscriptionStatus = status
                        onSubscriptionChanged(
                            status,
                        )
                    }
                }
        }
        if (!isInitialized) {
            isInitialized = true
            onInit()
        } else onReappear()
    }

    protected open fun onInit() {}

    protected open fun onReappear() {}

    open fun onDisappear() {
        cancelOperationTask()
        cancelSubscriptionObservation()
    }

    open fun onSubscriptionChanged(
        status: SubscriptionStatus?,
    ) {
        subscriptionStatus = status
    }

    fun subscriptionAvailability(
        feature: SubscriptionPaidFeature,
    ): SubscriptionFeatureAvailability =
        container.applicationConfig.subscriptionMode
            .availability(
                feature,
                subscriptionStatus,
            )

    suspend fun refreshStatus() {
        onRefreshSubscriptionStatus()
    }

    fun updateSubscriptionStatus(
        status: SubscriptionStatus?,
    ) {
        onSubscriptionStatusUpdated(
            status,
        )
    }

    protected fun cancelSubscriptionObservation() {
        subscriptionObservation?.cancel()
        subscriptionObservation = null
    }

    protected fun <Value> performLocalOperation(
        execute: suspend () -> Value,
        onSuccess: (Value) -> Unit,
        onFailure: (Throwable) -> Unit,
    ) {
        if (operationTask != null) return
        val id = UUID.randomUUID()
        localOperationID = id
        val task =
            viewModelScope.launch(
                start = CoroutineStart.LAZY,
            ) {
                try {
                    ensureActive()
                    val value = execute()
                    if (isActive && localOperationID == id) {
                        localOperationID = null
                        operationTask = null
                        onSuccess(
                            value,
                        )
                    }
                } catch (
                error: CancellationException,
                ) {
                    throw error
                } catch (
                error: Exception,
                ) {
                    if (isActive && localOperationID == id) {
                        localOperationID = null
                        operationTask = null
                        onFailure(
                            error,
                        )
                    }
                } finally {
                    if (localOperationID == id) {
                        localOperationID = null
                        operationTask = null
                    }
                }
            }
        operationTask = task
        task.start()
    }

    protected fun cancelOperationTask() {
        localOperationID = null
        operationTask?.cancel()
        operationTask = null
    }
}
