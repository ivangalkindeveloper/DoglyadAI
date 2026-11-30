package com.medical.doglyad.ai.module.storage

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.viewModelScope
import com.medical.doglyad.ai.application.analytics.*
import com.medical.doglyad.ai.application.l10n.L10NKey
import com.medical.doglyad.ai.application.router.DRouter
import com.medical.doglyad.ai.application.router.SheetType
import com.medical.doglyad.ai.application.viewmodel.DModuleViewModel
import com.medical.doglyad.ai.core.DependencyContainer
import com.medical.doglyad.ai.domain.*
import com.medical.doglyad.ai.module.storageclearall.StorageClearAllArguments
import com.medical.doglyad.ai.module.storageclearprotocols.StorageClearProtocolsArguments
import com.medical.doglyad.ai.module.storageclearspeechmodel.StorageClearSpeechModelArguments
import com.medical.doglyad.ai.speech.DSpeechWhisperKitModel
import com.medical.doglyad.ai.ui.DMessageType
import com.medical.doglyad.ai.ui.DMessager
import com.medical.doglyad.ai.utility.extension.showUnknownError
import kotlinx.coroutines.*

class StorageViewModel
constructor(
    container: DependencyContainer,
    private val messager: DMessager,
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
    private val onClinicalDataCleared:
        suspend (Boolean) -> Unit,
    private val speechModel: DSpeechWhisperKitModel? = null,
) :
    DModuleViewModel<StorageStateInterface>(
        StorageInitialState(),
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
            AnalyticsRouteDestination.Screen(
                AnalyticsScreen.storage,
            ),
    ) {
    private val presentationPath = router.state.value.currentScreenEntry.key

    var isSpeechModelAvailable by
        mutableStateOf(
            false,
        )
        private set

    private var speechModelObservation: Job? = null

    override fun onInit() = observeSpeechModel()

    override fun onReappear() = observeSpeechModel()

    override fun onDisappear() {
        super.onDisappear()
        speechModelObservation?.cancel()
        speechModelObservation = null
    }

    fun configurePreviewSpeechModel(
        isAvailable: Boolean,
    ) {
        if (isPreviewSnapshot) isSpeechModelAvailable = isAvailable
    }

    fun onTapBack() {
        cancelOperationTask()
        analytics.buttonTapped(
            AnalyticsButton.storageBack,
        )
        coordinator.pop()
    }

    fun onTapClearProtocols() {
        analytics.buttonTapped(
            AnalyticsButton.storageClearProtocols,
        )
        coordinator.sheet(
            SheetType.storageClearProtocols,
            StorageClearProtocolsArguments() {
                if (router.state.value.currentScreenEntry.key != presentationPath)
                    return@StorageClearProtocolsArguments
                performLocalOperation(
                    execute = {
                        clearClinicalData(
                            false,
                        )
                    },
                    onSuccess = {
                        emit(
                            StorageInitialState(),
                        )
                        messager.show(
                            DMessageType.success,
                            l10n[
                                L10NKey
                                    .storageClearProtocolsSuccessMessageTitle],
                            l10n[
                                L10NKey
                                    .storageClearProtocolsSuccessMessageDescription],
                        )
                        coordinator.pop()
                    },
                    onFailure = { error ->
                        emit(
                            StorageErrorState(
                                error,
                            ),
                        )
                        messager.showUnknownError(
                            l10n,
                        )
                    },
                )
            },
        )
    }

    fun onTapDeleteSpeechModel() {
        if (
            !isSpeechModelAvailable || router.state.value.currentScreenEntry.key != presentationPath
        )
            return
        analytics.buttonTapped(
            AnalyticsButton.storageDeleteSpeechModel,
        )
        coordinator.sheet(
            SheetType.storageClearSpeechModel,
            StorageClearSpeechModelArguments {
                deleteSpeechModel()
            },
        )
    }

    fun onTapClearAll() {
        analytics.buttonTapped(
            AnalyticsButton.storageClearAll,
        )
        coordinator.sheet(
            SheetType.storageClearAll,
            StorageClearAllArguments() {
                if (router.state.value.currentScreenEntry.key != presentationPath)
                    return@StorageClearAllArguments
                performLocalOperation(
                    execute = {
                        clearClinicalData(
                            true,
                        )
                    },
                    onSuccess = {
                        emit(
                            StorageInitialState(),
                        )
                        messager.show(
                            DMessageType.success,
                            l10n[
                                L10NKey
                                    .storageClearAllSuccessMessageTitle],
                            l10n[
                                L10NKey
                                    .storageClearAllSuccessMessageDescription],
                        )
                        coordinator.resetToOnBoarding()
                    },
                    onFailure = { error ->
                        emit(
                            StorageErrorState(
                                error,
                            ),
                        )
                        messager.showUnknownError(
                            l10n,
                        )
                    },
                )
            },
        )
    }

    private fun observeSpeechModel() {
        speechModelObservation?.cancel()
        speechModelObservation =
            viewModelScope.launch {
                speechModel?.state?.collect { isSpeechModelAvailable = speechModel.isDownloaded }
            }
    }

    private fun deleteSpeechModel() {
        val model = speechModel ?: return
        if (
            !isSpeechModelAvailable || router.state.value.currentScreenEntry.key != presentationPath
        )
            return
        performLocalOperation(
            execute = { model.deleteDownloadedModel() },
            onSuccess = {
                emit(
                    StorageInitialState(),
                )
                messager.show(
                    DMessageType.success,
                    l10n[
                        L10NKey
                            .storageDeleteSpeechModelSuccessMessageTitle],
                    l10n[
                        L10NKey
                            .storageDeleteSpeechModelSuccessMessageDescription],
                )
                coordinator.pop()
            },
            onFailure = { error ->
                emit(
                    StorageErrorState(
                        error,
                    ),
                )
                messager.showUnknownError(
                    l10n,
                )
            },
        )
    }

    private suspend fun clearClinicalData(
        isAll: Boolean,
    ) {
        currentCoroutineContext().ensureActive()

        withContext(
            NonCancellable,
        ) {
            if (isAll) container.ultrasoundReportRepository.clearAll()
            else container.ultrasoundReportRepository.clearAllReports()
            onClinicalDataCleared(
                isAll,
            )
        }
    }
}
