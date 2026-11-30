package com.medical.doglyad.ai.ui

import androidx.annotation.DrawableRes
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.interaction.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.draw.*
import androidx.compose.ui.graphics.*
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.*
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.*
import androidx.compose.ui.text.style.*
import androidx.compose.ui.unit.*

@Composable
fun DListButtonCard(
    @DrawableRes image: Int? = null,
    title: String,
    description: String? = null,
    action: () -> Unit,
    isSelected: Boolean = false,
    isDisabled: Boolean = false,
    accessibilityElement: DAccessibilityChildBehavior? =
        null,
    accessibilityIdentifier: String? = null,
) {
    val theme = DTheme.current
    DCard(
        action,
        content = {
            Row(
                verticalAlignment = Alignment.Top,
            ) {
                if (image != null) {
                    Image(
                        painterResource(
                            image,
                        ),
                        null,
                        Modifier.size(
                            theme.size.s48,
                        ),
                        contentScale = ContentScale.Fit,
                    )
                    Spacer(
                        Modifier.width(
                            theme.size.s8,
                        ),
                    )
                }
                Column(
                    Modifier.weight(
                        1f,
                    ),
                ) {
                    Row(
                        verticalAlignment = Alignment.Top,
                    ) {
                        DText(
                            title,
                            font =
                                theme.typography.linkSmall,
                            modifier =
                                Modifier.weight(
                                    1f,
                                ),
                        )
                        if (isSelected) {
                            Spacer(
                                Modifier.width(
                                    theme.size.s16,
                                ),
                            )
                            DIcon(
                                R.drawable.check,
                                theme.color.successDefault,
                            )
                        }
                    }
                    if (description != null) {
                        Spacer(
                            Modifier.height(
                                theme.size.s4,
                            ),
                        )
                        DText(
                            description,
                            font =
                                theme.typography.textXSmall,
                            color =
                                theme.color
                                    .grayscalePlacehold,
                        )
                    }
                }
            }
        },
        isDisabled,
        accessibilityElement,
        accessibilityIdentifier,
        isSelected,
    )
}
