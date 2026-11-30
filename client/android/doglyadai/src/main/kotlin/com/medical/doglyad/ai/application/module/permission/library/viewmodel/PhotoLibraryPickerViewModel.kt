package com.medical.doglyad.ai.module.photolibrarypicker

import android.graphics.Bitmap
import com.medical.doglyad.ai.application.analytics.*
import com.medical.doglyad.ai.application.l10n.L10NKey
import com.medical.doglyad.ai.application.router.DRouter
import com.medical.doglyad.ai.application.viewmodel.DModuleViewModel
import com.medical.doglyad.ai.core.DependencyContainer
import com.medical.doglyad.ai.domain.*
import com.medical.doglyad.ai.ui.DMessager
import com.medical.doglyad.ai.utility.extension.showUnknownError

class PhotoLibraryPickerViewModel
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
    private val arguments: PhotoLibraryPickerArguments,
) :
    DModuleViewModel<PhotoLibraryPickerStateInterface>(
        PhotoLibraryPickerDefaultState(),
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
                AnalyticsBottomSheet.photoLibraryPicker,
            ),
        analyticsParameters =
            AnalyticsParameters(
                mapOf(
                    AnalyticsParameter.selectionLimit to
                        AnalyticsValue.Int(
                            arguments.selectionLimit,
                        ),
                ),
            ),
    ) {
    val selectionLimit = arguments.selectionLimit

    fun onComplete(
        images: List<Bitmap>,
        isSomeImagesUnavailable: Boolean,
    ) {
        if (isSomeImagesUnavailable) {
            messager.showUnknownError(
                l10n,
            )
        }
        if (images.isEmpty())
            analytics.buttonTapped(
                AnalyticsButton.photoLibraryCancel,
            )
        else
            analytics.buttonTapped(
                AnalyticsButton.photoLibraryComplete,
                AnalyticsParameters(
                    mapOf(
                        AnalyticsParameter.itemCount to
                            AnalyticsValue.Int(
                                images.size,
                            ),
                    ),
                ),
            )
        coordinator.dismissSheet()
        arguments.onComplete(
            images,
        )
    }
}
