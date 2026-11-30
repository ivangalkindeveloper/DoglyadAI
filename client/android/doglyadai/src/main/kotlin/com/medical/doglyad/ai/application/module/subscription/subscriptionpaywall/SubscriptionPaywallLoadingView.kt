package com.medical.doglyad.ai.module.subscriptionpaywall

import androidx.compose.foundation.layout.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import com.medical.doglyad.ai.application.l10n.*
import com.medical.doglyad.ai.domain.*
import com.medical.doglyad.ai.ui.*

@Composable
fun SubscriptionPaywallLoadingView() {
    val theme = DTheme.current
    Box {
        DCardBackground(
            theme.size.s64,
            color = theme.color.grayscaleInput,
            modifier = Modifier.matchParentSize(),
        )
        Row(
            Modifier.padding(
                theme.size.s12,
            ),
            horizontalArrangement =
                Arrangement.spacedBy(
                    theme.size.s8,
                ),
        ) {
            Box(
                Modifier.weight(
                    1f,
                ),
            ) {
                DShimmerTextLines(
                    lineHeight = theme.size.s20,
                    lineWidths =
                        listOf(
                            .65f,
                        ),
                )
            }
            Box(
                Modifier.weight(
                    1f,
                ),
            ) {
                DShimmerTextLines(
                    lineHeight = theme.size.s20,
                    lineWidths =
                        listOf(
                            .78f,
                        ),
                )
            }
        }
    }
    Column(
        Modifier.fillMaxWidth(),
        verticalArrangement =
            Arrangement.spacedBy(
                theme.size.s10,
            ),
    ) {
        repeat(
            4,
        ) { index ->
            Row(
                horizontalArrangement =
                    Arrangement.spacedBy(
                        theme.size.s8,
                    ),
                verticalAlignment = Alignment.Top,
            ) {
                DShimmerPlaceholder(
                    cornerRadius = theme.size.s64,
                    modifier =
                        Modifier.size(
                            theme.size.s20,
                        ),
                )
                Box(
                    Modifier.weight(
                        1f,
                    ),
                ) {
                    DShimmerTextLines(
                        lineHeight = theme.size.s18,
                        lineWidths =
                            listOf(
                                if (index % 2 == 0) .88f
                                else .66f,
                            ),
                    )
                }
            }
        }
    }
    Column(
        Modifier.padding(
            bottom = theme.size.s8,
        ),
        verticalArrangement =
            Arrangement.spacedBy(
                theme.size.s8,
            ),
    ) {
        repeat(
            4,
        ) { index ->
            Box {
                DCardBackground(
                    theme.size.s64,
                    color = theme.color.grayscaleBackground,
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
                    DShimmerPlaceholder(
                        cornerRadius = theme.size.s64,
                        modifier =
                            Modifier.size(
                                theme.size.s32,
                            ),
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
                        DShimmerTextLines(
                            lineHeight = theme.size.s18,
                            lineWidths =
                                listOf(
                                    if (index % 2 == 0) .45f
                                    else .62f,
                                ),
                        )
                        DShimmerTextLines(
                            lineHeight = theme.size.s16,
                            lineWidths =
                                listOf(
                                    .3f,
                                ),
                        )
                    }
                }
            }
        }
    }
    SubscriptionPaywallFooterLoadingView()
}
