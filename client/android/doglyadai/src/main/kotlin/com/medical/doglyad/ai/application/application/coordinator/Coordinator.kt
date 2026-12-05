package com.medical.doglyad.ai.application.coordinator

import com.medical.doglyad.ai.application.router.*
import com.medical.doglyad.ai.core.DependencyContainer
import com.medical.doglyad.ai.domain.*
import io.ivangalkindeveloper.router.*
import java.time.Instant
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive

class Coordinator
constructor(
    container: DependencyContainer,
    private val router: DRouter,
    private val getSubscriptionStatus:
        () -> SubscriptionStatus?,
    private val onSubscriptionStatusUpdated:
        (SubscriptionStatus?) -> Unit,
) {
    private val subscriptionBackendRepository = container.subscriptionBackendRepository
    private val applicationConfig = container.applicationConfig

    fun screen(
        screen: ScreenType,
        arguments: RouteArgumentsProtocol? = null,
    ) {
        if (
            applicationConfig.subscriptionMode.isFullAccess &&
                screen in
                    setOf(
                        ScreenType.subscriptionPaywall,
                        ScreenType.subscriptionManage,
                        ScreenType.subscriptionRecovery,
                    )
        )
            return
        router.push(
            RouteScreen(
                screen,
                arguments,
            ),
        )
    }

    fun sheet(
        sheet: SheetType,
        arguments: RouteArgumentsProtocol? = null,
    ) {
        router.push(
            RouteSheet(
                sheet,
                arguments,
            ),
        )
    }

    fun root(
        screen: ScreenType,
        arguments: RouteArgumentsProtocol? = null,
    ) {
        router.root(
            RouteScreen(
                screen,
                arguments,
            ),
        )
    }

    fun pop() {
        router.pop()
    }

    fun popRoot() {
        router.popRoot()
    }

    fun dismissSheet() {
        router.dismissSheet()
    }

    suspend fun navigateAfterOnBoarding() {
        if (applicationConfig.subscriptionMode.isFullAccess) {
            root(
                ScreenType.scan,
            )
            return
        }
        val status = refreshSubscriptionStatus()
        currentCoroutineContext().ensureActive()
        root(
            if (status != null) ScreenType.scan
            else ScreenType.subscriptionPaywall,
        )
    }

    fun resetToOnBoarding() {
        popRoot()
        root(
            ScreenType.onBoarding,
        )
    }

    suspend fun prepareReportGeneration(): NavigationResolution {
        if (applicationConfig.subscriptionMode.isFullAccess) return NavigationResolution.proceed
        val status = refreshSubscriptionStatus()
        currentCoroutineContext().ensureActive()
        if (status == null) {
            screen(
                ScreenType.subscriptionPaywall,
            )
            return NavigationResolution.routed
        }
        if (status.availableCountPerDay <= 0) {
            sheet(
                SheetType.requestLimitExceeded,
            )
            return NavigationResolution.routed
        }
        return NavigationResolution.proceed
    }

    fun run(
        feature: SubscriptionPaidFeature,
        isSheetDismissedOnSubscriptionPaywall: Boolean =
            false,
        onAvailable: () -> Unit,
    ) {
        when (
            applicationConfig.subscriptionMode.availability(
                feature,
                getSubscriptionStatus(),
            )
        ) {
            SubscriptionFeatureAvailability.available -> onAvailable()
            SubscriptionFeatureAvailability.offered ->
                showSubscriptionPaywall(
                    isSheetDismissedOnSubscriptionPaywall,
                )
            SubscriptionFeatureAvailability.unavailable -> Unit
        }
    }

    fun showSubscriptionPaywall(
        isSheetDismissalRequired: Boolean = false,
    ) {
        if (isSheetDismissalRequired) dismissSheet()
        screen(
            ScreenType.subscriptionPaywall,
        )
    }

    fun dismissSubscriptionPaywall() {
        if (router.state.value.screenEntries.isEmpty())
            root(
                ScreenType.scan,
            )
        else pop()
    }

    suspend fun refreshSubscriptionStatus(): SubscriptionStatus? {
        if (applicationConfig.subscriptionMode.isFullAccess) return null
        val status =
            subscriptionBackendRepository.fetchStatus(
                applicationConfig.entitlements,
            )
        currentCoroutineContext().ensureActive()
        onSubscriptionStatusUpdated(
            status,
        )
        return status
    }

    suspend fun selectNeuralModel(
        model: UltrasoundExaminationNeuralModel,
        onSelected:
            suspend (
                UltrasoundExaminationNeuralModel
            ) -> Unit,
    ) {
        when (model.accessibility) {
            UltrasoundExaminationNeuralModelAccessibility.available -> Unit
            UltrasoundExaminationNeuralModelAccessibility.comingSoon,
            UltrasoundExaminationNeuralModelAccessibility.unavailable -> return
        }
        when (model.entitlement) {
            SubscriptionType.base -> {
                onSelected(
                    model,
                )
                currentCoroutineContext().ensureActive()
                dismissSheet()
            }
            SubscriptionType.pro ->
                when (applicationConfig.subscriptionMode.tier ?: getSubscriptionStatus()?.type) {
                    SubscriptionType.pro -> {
                        onSelected(
                            model,
                        )
                        currentCoroutineContext().ensureActive()
                        dismissSheet()
                    }
                    SubscriptionType.base,
                    null ->
                        showSubscriptionPaywall(
                            isSheetDismissalRequired = true,
                        )
                }
        }
    }

    companion object {
        fun initialRoute(
            context: InitialNavigationContext,
        ): RouteScreen<ScreenType> =
            RouteScreen(
                when {
                    !context.isOnBoardingCompleted ||
                        context.selectedUltrasoundExaminationTypeId == null -> ScreenType.onBoarding
                    context.acceptedLegalDocumentDate !=
                        Instant.parse(
                            context.applicationConfig.legal
                                .legalDate,
                        ) -> ScreenType.legalUpdate
                    !context.applicationConfig.subscriptionMode.isFullAccess &&
                        context.conclusionsCount == 0 &&
                        context.subscriptionStatus == null -> ScreenType.subscriptionPaywall
                    else -> ScreenType.scan
                },
            )
    }
}
