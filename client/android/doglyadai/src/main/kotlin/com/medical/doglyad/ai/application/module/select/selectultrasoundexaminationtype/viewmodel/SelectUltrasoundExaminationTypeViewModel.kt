package com.medical.doglyad.ai.module.selectultrasoundexaminationtype

import androidx.lifecycle.viewModelScope
import com.medical.doglyad.ai.application.analytics.*
import com.medical.doglyad.ai.application.l10n.L10NKey
import com.medical.doglyad.ai.application.router.DRouter
import com.medical.doglyad.ai.application.viewmodel.DModuleViewModel
import com.medical.doglyad.ai.core.DependencyContainer
import com.medical.doglyad.ai.domain.*
import com.medical.doglyad.ai.domain.UltrasoundExaminationType
import com.medical.doglyad.ai.ui.DMessager
import com.medical.doglyad.ai.utility.extension.showUnknownError
import kotlinx.coroutines.*

class SelectUltrasoundExaminationTypeViewModel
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
    private val arguments:
        SelectUltrasoundExaminationTypeArguments,
) :
    DModuleViewModel<
        SelectUltrasoundExaminationTypeStateInterface
    >(
        SelectUltrasoundExaminationTypeContentState(
            currentValue = arguments.currentValue,
        ),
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
                AnalyticsBottomSheet
                    .selectUltrasoundExaminationType,
            ),
        analyticsParameters =
            AnalyticsParameters(
                mapOf(
                    AnalyticsParameter.hasCurrentValue to
                        AnalyticsValue.Bool(
                            arguments.currentValue != null,
                        ),
                ),
            ),
    ) {
    private val typesById = container.ultrasoundExaminationTypesById
    private val groups = container.ultrasoundExaminationTypeGroups
    private var recentTypesReadTask: Job? = null
        private set

    private var recentTypeRecordTask: Job? = null
        private set

    val sections: List<SelectUltrasoundExaminationTypeSection>
        get() {
            val recentTypes = state.value.recentTypeIds.mapNotNull { typesById[it] }
            val recentSections =
                if (recentTypes.isEmpty()) emptyList()
                else
                    listOf(
                        SelectUltrasoundExaminationTypeSection(
                            "recent",
                            l10n[
                                L10NKey
                                    .ultrasoundExaminationTypeRecentGroupTitle],
                            recentTypes,
                        ),
                    )
            return recentSections +
                groups.map {
                    SelectUltrasoundExaminationTypeSection(
                        it.id,
                        it.title,
                        it.examinationTypes,
                    )
                }
        }

    fun isSelected(
        type: UltrasoundExaminationType,
    ): Boolean = state.value.currentValue == type

    override fun onInit() {
        recentTypesReadTask =
            viewModelScope.launch {
                try {
                    val ids = container.ultrasoundReportRepository.getRecentExaminationTypeIds()
                    if (isActive)
                        emit(
                            state.value.copy(
                                recentTypeIds = ids,
                            ),
                        )
                } catch (
                error: CancellationException,
                ) {
                    throw error
                } catch (
                error: Exception,
                ) {}
            }
    }

    override fun onDisappear() {
        super.onDisappear()
        recentTypesReadTask?.cancel()
        recentTypesReadTask = null
    }

    fun onTapBack() {
        cancelOperationTask()
        recentTypesReadTask?.cancel()
        coordinator.dismissSheet()
    }

    fun onTypeTap(
        type: UltrasoundExaminationType,
    ) {
        analytics.buttonTapped(
            AnalyticsButton.selectUltrasoundExaminationType,
        )
        performLocalOperation(
            execute = {
                arguments.onSelected(
                    type,
                )
            },
            onSuccess = {
                recentTypesReadTask?.cancel()

                recentTypeRecordTask =
                    CoroutineScope(
                            Dispatchers.Main.immediate,
                        )
                        .launch {
                            try {
                                ensureActive()
                                container.ultrasoundReportRepository
                                    .recordRecentExaminationTypeId(
                                        type.id,
                                    )
                            } catch (
                            error: CancellationException,
                            ) {
                                throw error
                            } catch (
                            error: Exception,
                            ) {}
                        }
                emit(
                    state.value.copy(
                        currentValue = type,
                    ),
                )
                coordinator.dismissSheet()
            },
            onFailure = {
                messager.showUnknownError(
                    l10n,
                )
            },
        )
    }
}
