package com.medical.doglyad.ai.module.subscriptionmanage

import androidx.compose.foundation.layout.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.*
import com.medical.doglyad.ai.application.l10n.*
import com.medical.doglyad.ai.application.view.ErrorBodyView
import com.medical.doglyad.ai.domain.*
import com.medical.doglyad.ai.ui.*

internal val LocalSubscriptionManageViewModel =
    staticCompositionLocalOf<SubscriptionManageViewModel> {
        error(
            "SubscriptionManage provides its model",
        )
    }

@Composable
fun SubscriptionManageScreenView(
    viewModel: SubscriptionManageViewModel,
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val theme = DTheme.current
    val lifecycle = LocalLifecycleOwner.current.lifecycle
    DisposableEffect(
        viewModel,
        lifecycle,
    ) {
        var isBackgrounded = false
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_PAUSE) isBackgrounded = true
            if (event == Lifecycle.Event.ON_RESUME && isBackgrounded) {
                isBackgrounded = false
                if (!viewModel.isFixedPreview) viewModel.onRefresh()
            }
        }
        lifecycle.addObserver(
            observer,
        )
        onDispose {
            lifecycle.removeObserver(
                observer,
            )
        }
    }
    CompositionLocalProvider(
        LocalSubscriptionManageViewModel provides viewModel,
        LocalL10N provides viewModel.l10n,
    ) {
        DScreen(
            title =
                viewModel.l10n[
                        L10NKey.subscriptionManageTitle],
            onTapBack = viewModel::onTapBack,
            content = { toolbarInset, bottomInset ->
                when (val current = state) {
                    is SubscriptionManageErrorState ->
                        Box(
                            Modifier.fillMaxSize()
                                .padding(
                                    horizontal =
                                        theme.size.s16,
                                )
                                .padding(
                                    top = toolbarInset,
                                    bottom = bottomInset,
                                ),
                            contentAlignment =
                                Alignment.Center,
                        ) {
                            ErrorBodyView(
                                current.errorDescription,
                            )
                        }
                    else ->
                        DScrollVStack(
                            spacing = theme.size.s8,
                            padding =
                                PaddingValues(
                                    start = theme.size.s16,
                                    top =
                                        toolbarInset +
                                            theme.size.s16,
                                    end = theme.size.s16,
                                    bottom =
                                        bottomInset +
                                            theme.size.s32,
                                ),
                            content = {
                                SubscriptionManageStateView(
                                    state,
                                )
                            },
                            accessibilityIdentifier =
                                "subscriptionManage.scroll",
                        )
                }
            },
            bottom = { SubscriptionManageBottomView() },
            accessibilityIdentifier =
                "subscriptionManage.screen",
        )
    }
}
