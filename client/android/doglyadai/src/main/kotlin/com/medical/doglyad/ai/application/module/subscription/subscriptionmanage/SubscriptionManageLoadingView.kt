package com.medical.doglyad.ai.module.subscriptionmanage

import androidx.compose.foundation.layout.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import com.medical.doglyad.ai.application.l10n.*
import com.medical.doglyad.ai.domain.*
import com.medical.doglyad.ai.ui.*

@Composable
fun SubscriptionManageLoadingView() {
    val theme = DTheme.current
    Box {
        DCardBackground(
            theme.size.s24,
            theme.color.grayscaleBackground,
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
            Row {
                Box(
                    Modifier.weight(
                        1f,
                    ),
                ) {
                    DShimmerTextLines(
                        theme.size.s32,
                        listOf(
                            .5f,
                        ),
                    )
                }
                DShimmerPlaceholder(
                    theme.size.s24,
                    modifier =
                        Modifier.width(
                                theme.size.s64 +
                                    theme.size.s16,
                            )
                            .height(
                                theme.size.s24,
                            ),
                )
            }
            Column(
                verticalArrangement =
                    Arrangement.spacedBy(
                        theme.size.s4,
                    ),
            ) {
                DShimmerTextLines(
                    theme.size.s18,
                    listOf(
                        .6f,
                        .8f,
                    ),
                )
            }
            Column(
                verticalArrangement =
                    Arrangement.spacedBy(
                        theme.size.s8,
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
                            theme.size.s64,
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
                                theme.size.s18,
                                listOf(
                                    if (index % 2 == 0) .9f
                                    else .68f,
                                ),
                            )
                        }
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
                DShimmerPlaceholder(
                    theme.size.s64,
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
                        theme.size.s16,
                        listOf(
                            .76f,
                        ),
                    )
                }
            }
        }
    }
    Column(
        verticalArrangement =
            Arrangement.spacedBy(
                theme.size.s8,
            ),
    ) {
        repeat(
            5,
        ) { index ->
            Box {
                DCardBackground(
                    theme.size.cardCornerRadius,
                    theme.color.grayscaleBackground,
                    modifier = Modifier.matchParentSize(),
                )
                Column(
                    Modifier.fillMaxWidth()
                        .heightIn(
                            min = theme.size.s48,
                        )
                        .padding(
                            theme.size.s14,
                        ),
                    verticalArrangement =
                        Arrangement.spacedBy(
                            theme.size.s4,
                        ),
                ) {
                    DShimmerTextLines(
                        theme.size.s18,
                        listOf(
                            if (index % 2 == 0) .65f else .8f,
                        ),
                    )
                    DShimmerTextLines(
                        theme.size.s16,
                        listOf(
                            .9f,
                            .55f,
                        ),
                    )
                }
            }
        }
    }
}
