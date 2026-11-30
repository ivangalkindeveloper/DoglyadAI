package com.medical.doglyad.ai.module.subscriptionpaywall

import androidx.compose.foundation.layout.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.graphics.Color
import com.medical.doglyad.ai.application.l10n.*
import com.medical.doglyad.ai.domain.*
import com.medical.doglyad.ai.ui.*

@Composable
fun SubscriptionPaywallPlanCardView(
    state: SubscriptionPaywallContentState,
    plan: SubscriptionPlan,
) {
    val theme = DTheme.current
    val viewModel = LocalSubscriptionPaywallViewModel.current
    val isSelected = state.selectedPlanID == plan.id
    DTextButton(
        action = {
            viewModel.onTapPlan(
                plan,
            )
        },
        content = {
            Box {
                DCardBackground(
                    theme.size.s64,
                    color = theme.color.grayscaleBackground,
                    borderColor =
                        if (isSelected) theme.color.primaryDefault
                        else Color.Transparent,
                    lineWidth = theme.size.s1,
                    modifier = Modifier.matchParentSize(),
                )
                Row(
                    Modifier.padding(
                        theme.size.s8,
                    ),
                    horizontalArrangement =
                        Arrangement.spacedBy(
                            theme.size.s8,
                        ),
                    verticalAlignment =
                        Alignment.CenterVertically,
                ) {
                    DCheck(
                        isSelected,
                    )
                    Column(
                        Modifier.weight(
                            1f,
                        ),
                        verticalArrangement =
                            Arrangement.spacedBy(
                                theme.size.s2,
                            ),
                    ) {
                        DText(
                            plan.title,
                            font = theme.typography.linkSmall,
                        )
                        Row(
                            horizontalArrangement =
                                Arrangement.spacedBy(
                                    theme.size.s4,
                                ),
                        ) {
                            plan.oldPrice?.let { oldPrice ->
                                DText(
                                    oldPrice,
                                    font =
                                        theme.typography
                                            .textXSmall,
                                    color =
                                        theme.color
                                            .grayscaleLabel,
                                    modifier =
                                        Modifier.alignByBaseline()
                                            .dDiagonalStrikethrough(
                                                theme.color
                                                    .dangerDefault,
                                            ),
                                )
                            }
                            DText(
                                plan.price,
                                font =
                                    theme.typography
                                        .textXSmall,
                                color =
                                    theme.color
                                        .grayscaleLabel,
                                modifier =
                                    Modifier
                                        .alignByBaseline(),
                            )
                        }
                    }
                }
            }
        },
        isDisabled = viewModel.isProcessing,
        accessibilityIdentifier = "paywall.plan.${plan.id}",
        isSelected = isSelected,
    )
}
