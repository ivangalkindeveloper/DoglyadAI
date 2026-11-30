package com.medical.doglyad.ai.application.analytics

import android.os.Bundle
import com.google.firebase.FirebaseApp
import com.google.firebase.analytics.FirebaseAnalytics
import com.medical.doglyad.ai.core.environment.EnvironmentType
import java.util.concurrent.atomic.AtomicBoolean

class AnalyticsManager
constructor(
    private val isEnabled: Boolean = true,
    private val logEvent: (String, Map<String, Any>) -> Unit = { event, parameters ->
        val bundle = Bundle()
        parameters.forEach { (key, value) ->
            when (value) {
                is String ->
                    bundle.putString(
                        key,
                        value,
                    )
                is Long ->
                    bundle.putLong(
                        key,
                        value,
                    )
                is Double ->
                    bundle.putDouble(
                        key,
                        value,
                    )
            }
        }
        val app =
            try {
                FirebaseApp.getInstance()
            } catch (
            _: IllegalStateException,
            ) {
                null
            }
        if (app != null) {
            FirebaseAnalytics.getInstance(
                    app.applicationContext,
                )
                .logEvent(
                    event,
                    bundle,
                )
        }
    },
) {
    fun applicationOpened(
        environment: EnvironmentType,
        appVersion: String,
    ) {
        if (
            !isEnabled ||
                !isApplicationOpenedLogged.compareAndSet(
                    false,
                    true,
                )
        )
            return
        log(
            AnalyticsEvent.applicationOpened,
            AnalyticsParameters(
                mapOf(
                    AnalyticsParameter.appVersion to
                        AnalyticsValue.String(
                            appVersion,
                        ),
                    AnalyticsParameter.environment to
                        AnalyticsValue.String(
                            environment.name,
                        ),
                ),
            ),
        )
    }

    fun screenViewed(
        screen: AnalyticsScreen,
        parameters: AnalyticsParameters =
            AnalyticsParameters.empty,
    ) {
        log(
            AnalyticsEvent.screenViewed,
            AnalyticsParameters(
                    mapOf(
                        AnalyticsParameter.screen to
                            AnalyticsValue.String(
                                screen.rawValue,
                            ),
                        AnalyticsParameter.screenClass to
                            AnalyticsValue.String(
                                screen.rawValue,
                            ),
                    ),
                )
                .merging(
                    parameters,
                ),
        )
    }

    fun bottomSheetViewed(
        bottomSheet: AnalyticsBottomSheet,
        parameters: AnalyticsParameters =
            AnalyticsParameters.empty,
    ) {
        log(
            AnalyticsEvent.bottomSheetViewed,
            AnalyticsParameters(
                    mapOf(
                        AnalyticsParameter.bottomSheet to
                            AnalyticsValue.String(
                                bottomSheet.rawValue,
                            ),
                    ),
                )
                .merging(
                    parameters,
                ),
        )
    }

    fun buttonTapped(
        button: AnalyticsButton,
        parameters: AnalyticsParameters =
            AnalyticsParameters.empty,
    ) {
        log(
            AnalyticsEvent.buttonTapped,
            AnalyticsParameters(
                    mapOf(
                        AnalyticsParameter.button to
                            AnalyticsValue.String(
                                button.rawValue,
                            ),
                    ),
                )
                .merging(
                    parameters,
                ),
        )
    }

    fun actionCompleted(
        action: AnalyticsAction,
        parameters: AnalyticsParameters =
            AnalyticsParameters.empty,
    ) {
        log(
            AnalyticsEvent.actionCompleted,
            AnalyticsParameters(
                    mapOf(
                        AnalyticsParameter.action to
                            AnalyticsValue.String(
                                action.rawValue,
                            ),
                    ),
                )
                .merging(
                    parameters,
                ),
        )
    }

    private fun log(
        event: AnalyticsEvent,
        parameters: AnalyticsParameters,
    ) {
        if (isEnabled)
            logEvent(
                event.rawValue,
                parameters.firebaseParameters,
            )
    }

    companion object {
        private val isApplicationOpenedLogged =
            AtomicBoolean(
                false,
            )
    }
}
