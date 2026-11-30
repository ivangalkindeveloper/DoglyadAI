package com.medical.doglyad.ai.module.menu

import androidx.compose.runtime.*
import androidx.lifecycle.viewModelScope
import com.medical.doglyad.ai.application.analytics.*
import com.medical.doglyad.ai.application.l10n.*
import com.medical.doglyad.ai.application.router.*
import com.medical.doglyad.ai.application.router.DRouter
import com.medical.doglyad.ai.application.viewmodel.*
import com.medical.doglyad.ai.core.DependencyContainer
import com.medical.doglyad.ai.domain.*
import com.medical.doglyad.ai.ui.*
import io.ivangalkindeveloper.router.*
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.*

class MenuViewModel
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
) :
    DModuleViewModel<MenuStateInterface>(
        MenuContentState(),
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
                AnalyticsScreen.menu,
            ),
    ) {

    private var lastTask: Job? = null

    val historyDescription: String
        get() {
            val count =
                state.value.reportsCount ?: return l10n[L10NKey.menuHistoryPurposeDescription]
            return if (count == 0) l10n[L10NKey.menuHistoryEmptyDescription]
            else
                l10n.text(
                    L10NKey.menuHistoryDescription,
                    mapOf(
                        L10NParameter.count to
                            count.toString(),
                    ),
                )
        }

    override fun onInit() {
        loadHistoryCount()
    }

    override fun onReappear() {
        loadHistoryCount()
    }

    override fun onDisappear() {
        super.onDisappear()
        lastTask?.cancel()
    }

    fun onTapBack() {
        analytics.buttonTapped(
            AnalyticsButton.menuBack,
        )
        lastTask?.cancel()
        coordinator.pop()
    }

    fun onTapHistory() {
        analytics.buttonTapped(
            AnalyticsButton.menuHistory,
            AnalyticsParameters(
                mapOf(
                    AnalyticsParameter.itemCount to
                        AnalyticsValue.Int(
                            state.value.reportsCount ?: 0,
                        ),
                ),
            ),
        )
        coordinator.screen(
            ScreenType.history,
        )
    }

    fun onTapTemplates() {
        analytics.buttonTapped(
            AnalyticsButton.menuTemplates,
        )
        coordinator.screen(
            ScreenType.templateList,
        )
    }

    fun onTapWorkSettings() {
        analytics.buttonTapped(
            AnalyticsButton.menuWorkSettings,
        )
        coordinator.screen(
            ScreenType.workSettings,
        )
    }

    fun onTapSettingsAI() {
        analytics.buttonTapped(
            AnalyticsButton.menuSettingsAI,
        )
        coordinator.screen(
            ScreenType.settingsAI,
        )
    }

    fun onTapSubscription() {
        analytics.buttonTapped(
            AnalyticsButton.menuSubscription,
            AnalyticsParameters.subscription(
                subscriptionStatus?.type,
            ),
        )
        coordinator.screen(
            ScreenType.subscriptionManage,
        )
    }

    fun onTapStorage() {
        analytics.buttonTapped(
            AnalyticsButton.menuStorage,
        )
        coordinator.screen(
            ScreenType.storage,
        )
    }

    fun onTapPrivacyPolicy() {
        analytics.buttonTapped(
            AnalyticsButton.menuPrivacyPolicy,
        )
        coordinator.sheet(
            SheetType.webDocument,
            com.medical.doglyad.ai.module.webdocument
                .WebDocumentArguments(
                    container.applicationConfig.legal
                        .privacyPolicyUrl,
                    l10n[L10NKey.privacyPolicyTitle],
                ),
        )
    }

    fun onTapTermsAndConditions() {
        analytics.buttonTapped(
            AnalyticsButton.menuTermsAndConditions,
        )
        coordinator.sheet(
            SheetType.webDocument,
            com.medical.doglyad.ai.module.webdocument
                .WebDocumentArguments(
                    container.applicationConfig.legal
                        .termsAndConditionsUrl,
                    l10n[L10NKey.termsAndConditionsTitle],
                ),
        )
    }

    fun onTapAboutApp() {
        analytics.buttonTapped(
            AnalyticsButton.menuAbout,
        )
        coordinator.sheet(
            SheetType.about,
        )
    }

    private fun loadHistoryCount() {
        lastTask?.cancel()
        lastTask =
            viewModelScope.launch {
                try {
                    val count = container.ultrasoundReportRepository.getReportsCount()
                    if (isActive)
                        emit(
                            state.value.copy(
                                reportsCount = count,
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
}
