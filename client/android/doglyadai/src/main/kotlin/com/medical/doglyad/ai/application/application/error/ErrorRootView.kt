package com.medical.doglyad.ai.application.error

import androidx.compose.foundation.layout.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.medical.doglyad.ai.R
import com.medical.doglyad.ai.application.analytics.AnalyticsManager
import com.medical.doglyad.ai.module.newversion.NewVersionView
import com.medical.doglyad.ai.ui.*
import com.medical.doglyad.ai.utility.ClientPlatformActions

@Composable
fun ErrorRootView(
    error: Throwable,
    analytics: AnalyticsManager?,
    isInitializing: Boolean,
    onRetryInitialization: () -> Unit,
) {
    val context = LocalContext.current
    val viewModel =
        remember(
            error,
            analytics,
            context,
        ) {
            ErrorRootViewModel(
                error,
                analytics,
                ClientPlatformActions(
                    context,
                )::open,
                com.medical.doglyad.ai.utility.store
                    .StoreFactory(
                        context,
                    ),
            )
        }
    val state by viewModel.state.collectAsStateWithLifecycle()
    LaunchedEffect(
        viewModel,
    ) {
        viewModel.onAppear()
    }
    val theme = DTheme.current
    when (val current = state) {
        is ErrorRootNewVersionState ->
            NewVersionView(
                viewModel::onTapNewVersionUpdate,
                current.store,
            )
        is ErrorRootOfflineErrorState ->
            ErrorView(
                title =
                    stringResource(
                        R.string
                            .error_no_internet_connection_title,
                    ),
                buttonTitle =
                    stringResource(
                        R.string.button_update,
                    ),
                action = {
                    viewModel.onTapRetry(
                        onRetryInitialization,
                    )
                },
                isInitializing = isInitializing,
            ) {
                DText(
                    stringResource(
                        R.string
                            .error_no_internet_connection_description,
                    ),
                    theme.typography.textSmall,
                    color = theme.color.grayscalePlacehold,
                    alignment = TextAlign.Center,
                )
            }
        is ErrorRootServiceUnavailableErrorState ->
            ErrorView(
                title =
                    stringResource(
                        R.string.service_unavailable_title,
                    ),
            ) {
                Column(
                    verticalArrangement =
                        Arrangement.spacedBy(
                            theme.size.s8,
                        ),
                ) {
                    DText(
                        stringResource(
                            R.string
                                .service_unavailable_description,
                        ),
                        theme.typography.textSmall,
                        color =
                            theme.color.grayscalePlacehold,
                        alignment = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth(),
                    )
                    DTextButton(
                        action =
                            viewModel::
                                onTapServiceUnavailableEmail,
                        accessibilityIdentifier =
                            "initialization.email",
                        content = {
                            DText(
                                current.email,
                                theme.typography.linkSmall,
                                color =
                                    theme.color
                                        .primaryDefault,
                                alignment = TextAlign.Center,
                                modifier =
                                    Modifier.fillMaxWidth()
                                        .padding(
                                            vertical =
                                                theme.size.s4,
                                        ),
                            )
                        },
                    )
                }
            }
        is ErrorRootUnknownErrorState ->
            ErrorView(
                title =
                    stringResource(
                        R.string.error_unknown_title,
                    ),
                buttonTitle =
                    stringResource(
                        R.string.button_update,
                    ),
                action = {
                    viewModel.onTapRetry(
                        onRetryInitialization,
                    )
                },
                isInitializing = isInitializing,
            ) {
                DText(
                    stringResource(
                        R.string.error_unknown_description,
                    ),
                    theme.typography.textSmall,
                    color = theme.color.grayscalePlacehold,
                    alignment = TextAlign.Center,
                )
            }
    }
}
