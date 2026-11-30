package com.medical.doglyad.ai.module.subscriptionpaywall

import androidx.compose.foundation.layout.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.medical.doglyad.ai.application.l10n.*
import com.medical.doglyad.ai.domain.*
import com.medical.doglyad.ai.ui.*

internal val LocalSubscriptionPaywallViewModel =
    staticCompositionLocalOf<SubscriptionPaywallViewModel> {
        error(
            "Paywall provides its model",
        )
    }

@Composable
fun SubscriptionPaywallScreenView(
    viewModel: SubscriptionPaywallViewModel,
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val theme = DTheme.current
    CompositionLocalProvider(
        LocalSubscriptionPaywallViewModel provides viewModel,
        LocalL10N provides viewModel.l10n,
    ) {
        DScreen(
            content = { _, bottomInset ->
                Box(
                    Modifier.fillMaxSize(),
                ) {
                    when (val current = state) {
                        is SubscriptionPaywallCatalogErrorState ->
                            Box(
                                Modifier.fillMaxSize()
                                    .padding(
                                        horizontal =
                                            theme.size.s16,
                                    )
                                    .padding(
                                        bottom = bottomInset,
                                    ),
                                contentAlignment =
                                    Alignment.Center,
                            ) {
                                SubscriptionPaywallLoadingErrorView(
                                    current,
                                )
                            }
                        else ->
                            DScrollVStack(
                                alignment =
                                    Alignment
                                        .CenterHorizontally,
                                spacing = 0.dp,
                                content = {
                                    DStretchyHeader(
                                        height = 240.dp,
                                        content = {
                                            DAssetImage(
                                                com.medical.doglyad.ai.R.drawable
                                                    .paywall_header,
                                                contentMode =
                                                    ContentScale
                                                        .Crop,
                                                modifier =
                                                    Modifier
                                                        .fillMaxSize(),
                                            )
                                        },
                                    )
                                    Column(
                                        Modifier.padding(
                                                horizontal =
                                                    theme.size
                                                        .s16,
                                            )
                                            .padding(
                                                bottom =
                                                    bottomInset +
                                                        theme.size
                                                            .s32,
                                            ),
                                    ) {
                                        SubscriptionPaywallContentView()
                                    }
                                },
                                accessibilityIdentifier =
                                    "paywall.scroll",
                            )
                    }
                    if (viewModel.isDismissible)
                        Box(
                            Modifier.align(
                                    Alignment.TopStart,
                                )
                                .statusBarsPadding()
                                .padding(
                                    theme.size.s8,
                                ),
                        ) {
                            DButton(
                                action =
                                    viewModel::onTapClose,
                                image =
                                    com.medical.doglyad.ai.ui.R.drawable
                                        .back,
                                style =
                                    DButtonStyleType.circle,
                            )
                        }
                }
            },
            bottom = {
                SubscriptionPaywallContinueView(
                    state,
                )
            },
            accessibilityIdentifier = "paywall.screen",
        )
    }
}
