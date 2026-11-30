package com.medical.doglyad.ai.module.share

import android.content.Context
import com.medical.doglyad.ai.application.analytics.*
import com.medical.doglyad.ai.application.l10n.*
import com.medical.doglyad.ai.application.router.DRouter
import com.medical.doglyad.ai.application.viewmodel.DModuleViewModel
import com.medical.doglyad.ai.core.DependencyContainer
import com.medical.doglyad.ai.domain.*
import com.medical.doglyad.ai.ui.*
import com.medical.doglyad.ai.ui.DMessager
import com.medical.doglyad.ai.utility.ClientPlatformActions
import com.medical.doglyad.ai.utility.extension.showUnknownError

class ShareViewModel
constructor(
    container: DependencyContainer,
    private val messager: DMessager,
    router: DRouter,
    arguments: ShareArguments,
    getSubscriptionStatus: () -> SubscriptionStatus?,
    observeSubscriptionStatus:
        () -> kotlinx.coroutines.flow.Flow<
                SubscriptionStatus?
            >,
    onSubscriptionStatusUpdated:
        (SubscriptionStatus?) -> Unit,
    getSettingsAI: () -> SettingsAI,
    onRefreshSubscriptionStatus: suspend () -> Unit,
    private val getUserEmail: () -> String?,
) :
    DModuleViewModel<ShareStateInterface>(
        ShareInitialState(),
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
                AnalyticsBottomSheet.share,
            ),
    ) {
    val report = arguments.report
    val userEmail = getUserEmail()
    private val examinationTypesById = container.ultrasoundExaminationTypesById

    val userEmailButtonTitle: String
        get() =
            l10n.text(
                L10NKey.shareWorkEmailButton,
                mapOf(
                    L10NParameter.prefix to
                        l10n[L10NKey.buttonSendToEmail],
                    L10NParameter.email to
                        userEmail.orEmpty(),
                ),
            )

    val subject: String
        get() =
            report.shareSubject(
                examinationTypesById,
                l10n,
            )

    val shareMessage: String
        get() =
            report.shareMessage(
                l10n,
            )

    override fun onReappear() {
        when (state.value) {
            is ShareLoadingState ->
                if (operationTask == null)
                    emit(
                        ShareInitialState(),
                    )
            else -> Unit
        }
    }

    fun onTapBack() {
        cancelOperationTask()
        coordinator.dismissSheet()
    }

    fun onTapUserEmail() {
        if (isPreviewSnapshot || operationTask != null) return
        when (state.value) {
            is ShareLoadingState -> return
            else -> Unit
        }
        analytics.buttonTapped(
            AnalyticsButton.shareUserEmail,
            AnalyticsParameters(
                mapOf(
                    AnalyticsParameter.hasCurrentValue to
                        AnalyticsValue.Bool(
                            userEmail != null,
                        ),
                ),
            ),
        )
        val email = userEmail ?: return
        coordinator.run(
            SubscriptionPaidFeature.sendingReportByEmail,
            isSheetDismissedOnSubscriptionPaywall = true,
        ) {
            sendReportEmail(
                email,
            )
        }
    }

    fun onTapEmail(
        context: Context,
    ) {
        if (isPreviewSnapshot) return
        when (state.value) {
            is ShareLoadingState -> return
            else -> Unit
        }
        analytics.buttonTapped(
            AnalyticsButton.shareCustomEmail,
        )
        coordinator.run(
            SubscriptionPaidFeature.sendingReportByEmail,
            isSheetDismissedOnSubscriptionPaywall = true,
        ) {
            coordinator.dismissSheet()
            ClientPlatformActions(
                    context,
                )
                .openMail(
                    subject,
                    shareMessage,
                )
        }
    }

    fun onTapCopy(
        context: Context,
    ) {
        if (isPreviewSnapshot) return
        when (state.value) {
            is ShareLoadingState -> return
            else -> Unit
        }
        analytics.buttonTapped(
            AnalyticsButton.shareCopy,
        )
        coordinator.dismissSheet()
        ClientPlatformActions(
                context,
            )
            .copy(
                shareMessage,
            )
        messager.show(
            DMessageType.success,
            l10n[L10NKey.shareExaminationCopyMessageTitle],
            l10n[
                L10NKey
                    .shareExaminationCopyMessageDescription],
        )
    }

    private fun sendReportEmail(
        userEmail: String,
    ) {
        if (operationTask != null) return
        when (state.value) {
            is ShareLoadingState -> return
            else -> Unit
        }
        emit(
            ShareLoadingState(),
        )
        val config = container.applicationConfig.ultrasound
        performLocalOperation(
            execute = {
                container.userSettingsRepository.sendEmail(
                    report.makeEmail(
                        userEmail,
                        examinationTypesById,
                        ScanPhotoEncodingOptions(
                            config
                                .scanPhotoResizeMaxDimension,
                            config
                                .scanPhotoCompressionQuality,
                        ),
                        l10n,
                    ),
                )
            },
            onSuccess = {
                emit(
                    ShareInitialState(),
                )
                coordinator.dismissSheet()
                messager.show(
                    DMessageType.success,
                    l10n[
                        L10NKey
                            .shareUserEmailSuccessMessageTitle],
                    l10n[
                        L10NKey
                            .shareUserEmailSuccessMessageDescription],
                )
            },
            onFailure = { error ->
                emit(
                    ShareErrorState(
                        error,
                    ),
                )
                messager.showUnknownError(
                    l10n,
                )
            },
        )
    }
}
