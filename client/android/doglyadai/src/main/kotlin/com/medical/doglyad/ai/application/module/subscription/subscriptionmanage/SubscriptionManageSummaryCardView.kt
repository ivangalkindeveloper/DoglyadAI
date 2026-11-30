package com.medical.doglyad.ai.module.subscriptionmanage

import androidx.compose.foundation.layout.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import com.medical.doglyad.ai.application.l10n.*
import com.medical.doglyad.ai.domain.*
import com.medical.doglyad.ai.ui.*

@Composable
fun SubscriptionManageSummaryCardView(
    state: SubscriptionManageActiveState,
) {
    val theme = DTheme.current
    val viewModel = LocalSubscriptionManageViewModel.current
    val l10n = LocalL10N.current
    Box {
        DCardBackground(
            theme.size.s24,
            theme.color.grayscaleBackground,
            viewModel.summaryBackgroundGradient(
                state.tier.id,
                theme,
            ),
            modifier = Modifier.matchParentSize(),
        )
        Column(
            Modifier.fillMaxWidth()
                .padding(
                    theme.size.s20,
                ),
            verticalArrangement =
                Arrangement.spacedBy(
                    theme.size.s8,
                ),
        ) {
            Row(
                verticalAlignment =
                    Alignment.CenterVertically,
            ) {
                DText(
                    state.tier.title,
                    font =
                        theme.typography.displayMediumBold,
                    color =
                        viewModel.summaryTextColor(
                            state.tier.id,
                            theme,
                        ),
                    modifier =
                        Modifier.dShimmer(
                            isShimmering =
                                viewModel
                                    .summaryTitleShimmering(
                                        state.tier.id,
                                    ),
                            isContentMasked = true,
                        ),
                )
                Spacer(
                    Modifier.weight(
                            1f,
                        )
                        .widthIn(
                            min = theme.size.s8,
                        ),
                )
                Box {
                    DCardBackground(
                        theme.size.s24,
                        theme.color.successBackgroundStrong,
                        modifier = Modifier.matchParentSize(),
                    )
                    DText(
                        l10n[
                            L10NKey
                                .subscriptionManageActiveLabel],
                        font = theme.typography.linkXSmall,
                        color =
                            theme.color.successDefaultStrong,
                        modifier =
                            Modifier.padding(
                                horizontal = theme.size.s12,
                                vertical = theme.size.s4,
                            ),
                    )
                }
            }
            Column(
                verticalArrangement =
                    Arrangement.spacedBy(
                        theme.size.s4,
                    ),
            ) {
                state.planTitle?.let {
                    DText(
                        it,
                        font = theme.typography.textSmall,
                        color =
                            viewModel
                                .summarySecondaryTextColor(
                                    state.tier.id,
                                    theme,
                                ),
                    )
                }
                viewModel
                    .expirationDescription(
                        state.status,
                    )
                    ?.let {
                        DText(
                            it,
                            font =
                                theme.typography.textSmall,
                            color =
                                viewModel.summaryTextColor(
                                    state.tier.id,
                                    theme,
                                ),
                        )
                    }
            }
            Column(
                verticalArrangement =
                    Arrangement.spacedBy(
                        theme.size.s8,
                    ),
            ) {
                state.tier.features.forEach { feature ->
                    Row(
                        horizontalArrangement =
                            Arrangement.spacedBy(
                                theme.size.s8,
                            ),
                        verticalAlignment = Alignment.Top,
                    ) {
                        DIcon(
                            com.medical.doglyad.ai.ui.R.drawable
                                .check,
                            color =
                                viewModel
                                    .summaryFeatureIconColor(
                                        state.tier.id,
                                        theme,
                                    ),
                        )
                        DText(
                            feature,
                            font =
                                theme.typography.textSmall,
                            color =
                                viewModel.summaryTextColor(
                                    state.tier.id,
                                    theme,
                                ),
                            modifier =
                                Modifier.weight(
                                    1f,
                                ),
                        )
                    }
                }
            }
            Row(
                horizontalArrangement =
                    Arrangement.spacedBy(
                        theme.size.s8,
                    ),
                verticalAlignment = Alignment.Top,
            ) {
                DIcon(
                    com.medical.doglyad.ai.ui.R.drawable
                        .refresh,
                    color =
                        viewModel.summarySecondaryTextColor(
                            state.tier.id,
                            theme,
                        ),
                )
                DText(
                    l10n[
                        if (state.status.isAutoRenewing)
                            L10NKey.subscriptionManageAutoRenewOnDescription
                        else
                            L10NKey
                                .subscriptionManageAutoRenewOffDescription],
                    font = theme.typography.textXSmall,
                    color =
                        viewModel.summarySecondaryTextColor(
                            state.tier.id,
                            theme,
                        ),
                    modifier =
                        Modifier.weight(
                            1f,
                        ),
                )
            }
        }
    }
}
