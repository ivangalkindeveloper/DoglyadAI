package com.medical.doglyad.ai.application.error

import android.net.Uri
import com.medical.doglyad.ai.R
import com.medical.doglyad.ai.application.analytics.*
import com.medical.doglyad.ai.application.viewmodel.DStateViewModel
import com.medical.doglyad.ai.core.initialization.InitializationError
import com.medical.doglyad.ai.utility.store.StoreFactory
import com.medical.doglyad.ai.utility.store.StoreType

class ErrorRootViewModel
constructor(
    error: Throwable,
    private val analytics: AnalyticsManager?,
    private val openURL: (String) -> Unit,
    private val storeFactory: StoreFactory,
) :
    DStateViewModel<ErrorRootStateInterface>(
        when (error) {
            is InitializationError.newVersion ->
                ErrorRootNewVersionState(
                    error,
                    storeFactory.make(),
                )
            InitializationError.noInternetConnection ->
                ErrorRootOfflineErrorState(
                    error,
                )
            is InitializationError.serviceUnavailable ->
                ErrorRootServiceUnavailableErrorState(
                    error,
                    error.email,
                    R.string.service_unavailable_description,
                )
            is InitializationError.serviceUnavailableFromCountry ->
                ErrorRootServiceUnavailableErrorState(
                    error,
                    error.email,
                    R.string
                        .service_country_unavailable_description,
                )
            is InitializationError.serviceUnavailableFromUnknownCountry ->
                ErrorRootServiceUnavailableErrorState(
                    error,
                    error.email,
                    R.string
                        .service_country_unknown_description,
                )
            else ->
                ErrorRootUnknownErrorState(
                    error,
                )
        },
    ) {
    fun onAppear() {
        when (val current = state.value) {
            is ErrorRootNewVersionState ->
                analytics?.screenViewed(
                    AnalyticsScreen.newVersion,
                )
            is ErrorRootOfflineErrorState,
            is ErrorRootServiceUnavailableErrorState,
            is ErrorRootUnknownErrorState ->
                analytics?.screenViewed(
                    AnalyticsScreen.initializationError,
                    AnalyticsParameters.initializationError(
                        current.error,
                    ),
                )
        }
    }

    fun onTapRetry(
        onRetryInitialization: () -> Unit = {},
    ) {
        analytics?.buttonTapped(
            AnalyticsButton.initializationRetry,
        )
        onRetryInitialization()
    }

    fun onTapServiceUnavailableEmail() {
        analytics?.buttonTapped(
            AnalyticsButton.serviceUnavailableEmail,
        )
        val current = state.value as? ErrorRootServiceUnavailableErrorState ?: return
        openURL(
            "mailto:${Uri.encode(current.email, "@")}",
        )
    }

    fun onTapNewVersionUpdate(
        store: StoreType? = null,
    ) {
        val current = state.value as? ErrorRootNewVersionState ?: return
        val destination = store ?: storeFactory.make()
        if (destination == null) {
            emit(
                current.copy(
                    store = null,
                ),
            )
            return
        }
        analytics?.buttonTapped(
            AnalyticsButton.newVersionUpdate,
        )
        openURL(
            destination.updateUrl(
                current.update,
            ),
        )
    }
}
