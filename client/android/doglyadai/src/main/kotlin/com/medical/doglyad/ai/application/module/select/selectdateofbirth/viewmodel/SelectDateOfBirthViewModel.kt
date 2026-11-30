package com.medical.doglyad.ai.module.selectdateofbirth

import com.medical.doglyad.ai.application.analytics.*
import com.medical.doglyad.ai.application.router.DRouter
import com.medical.doglyad.ai.application.viewmodel.DModuleViewModel
import com.medical.doglyad.ai.core.DependencyContainer
import com.medical.doglyad.ai.domain.*
import java.time.LocalDate

class SelectDateOfBirthViewModel
constructor(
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
    private val arguments: SelectDateOfBirthArguments,
    today: LocalDate = LocalDate.now(),
) :
    DModuleViewModel<SelectDateOfBirthDefaultState>(
        SelectDateOfBirthDefaultState(
            arguments.currentValue ?: today,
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
                AnalyticsBottomSheet.selectDateOfBirth,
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
    val fromDate =
        today.minusYears(
            100,
        )
    val toDate = today

    fun onTapBack() = coordinator.dismissSheet()

    fun onDateChanged(
        newDate: LocalDate,
    ) =
        emit(
            state.value.copy(
                date = newDate,
            ),
        )

    fun onTapSelect() {
        analytics.buttonTapped(
            AnalyticsButton.selectDateOfBirth,
        )
        coordinator.dismissSheet()
        arguments.onSelected(
            state.value.date,
        )
    }
}
