package com.medical.doglyad.ai.module.permission

import com.medical.doglyad.ai.application.analytics.AnalyticsRouteDestination
import com.medical.doglyad.ai.application.l10n.L10NKey
import com.medical.doglyad.ai.application.router.DRouter
import com.medical.doglyad.ai.application.viewmodel.DModuleViewModel
import com.medical.doglyad.ai.core.DependencyContainer
import com.medical.doglyad.ai.domain.*

class PermissionViewModel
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
    arguments: PermissionArguments,
    private val openSettings: () -> Unit,
) :
    DModuleViewModel<PermissionStateInterface>(
        PermissionDefaultState(),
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
                arguments.kind.analyticsDestination,
            ),
    ) {
    private val kind = arguments.kind

    val title: String
        get() =
            l10n[
                when (kind) {
                    PermissionArguments.Kind.camera -> L10NKey.permissionCameraTitle
                    PermissionArguments.Kind.photoLibrary -> L10NKey.permissionPhotoLibraryTitle
                    PermissionArguments.Kind.speech -> L10NKey.permissionSpeechTitle
                }]

    val description: String
        get() =
            l10n[
                when (kind) {
                    PermissionArguments.Kind.camera -> L10NKey.permissionCameraDescription
                    PermissionArguments.Kind.photoLibrary ->
                        L10NKey.permissionPhotoLibraryDescription
                    PermissionArguments.Kind.speech -> L10NKey.permissionSpeechDescription
                }]

    fun onTapBack() = coordinator.dismissSheet()

    fun onTapOpenSettings() = openSettings()
}
