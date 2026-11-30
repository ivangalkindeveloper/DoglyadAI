package com.medical.doglyad.ai.ui

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.*
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.*

@OptIn(
    ExperimentalMaterial3Api::class,
)
@Composable
fun DBottomSheet(
    type: DBottomSheetType = DBottomSheetType.default,
    title: String,
    isCloseButtonVisible: Boolean = true,
    fraction: Double = .3,
    onDismiss: () -> Unit,
    content: @Composable (Dp, Dp) -> Unit,
    bottom: (@Composable () -> Unit)? = null,
    accessibilityElement: DAccessibilityChildBehavior? =
        null,
    accessibilityIdentifier: String? = null,
) {
    val theme = DTheme.current
    val messager = LocalDMessager.current
    val density = LocalDensity.current
    var toolbarHeight by remember {
        mutableStateOf(
            0.dp,
        )
    }
    var bottomHeight by remember {
        mutableStateOf(
            0.dp,
        )
    }
    val isDismissible by
        rememberUpdatedState(
            isCloseButtonVisible,
        )
    val sheetState =
        rememberModalBottomSheetState(
            skipPartiallyExpanded = true,
            confirmValueChange = {
                it != SheetValue.Hidden || isDismissible
            },
        )
    val shape =
        DRoundedCorner(
            theme.size.adaptiveCornerRadius,
            DRoundedCorner.Corner.entries.toSet(),
        )
    CompositionLocalProvider(
        LocalDMaterialContainerColor provides
            if (type == DBottomSheetType.blur)
                Color(
                    0xFF363638,
                )
            else theme.color.grayscaleBackgroundWeak,
    ) {
        ModalBottomSheet(
            onDismissRequest = {
                if (isCloseButtonVisible) onDismiss()
            },
            modifier =
                Modifier.statusBarsPadding()
                    .padding(
                        theme.size.s8,
                    ),
            sheetState = sheetState,
            dragHandle = null,
            scrimColor =
                Color.Black.copy(
                    alpha = .2f,
                ),
            shape = shape,
            containerColor =
                if (type == DBottomSheetType.blur) Color.Transparent
                else theme.color.grayscaleBackgroundWeak,
            contentWindowInsets = {
                WindowInsets(
                    0,
                )
            },
            properties =
                ModalBottomSheetProperties(
                    shouldDismissOnBackPress =
                        isCloseButtonVisible,
                    isAppearanceLightStatusBars =
                        type != DBottomSheetType.blur,
                    isAppearanceLightNavigationBars =
                        type != DBottomSheetType.blur,
                ),
        ) {
            if (messager != null)
                DMessageView(
                    messager,
                )
            val materialModifier =
                if (type == DBottomSheetType.blur)
                    Modifier.dMaterial(
                        DMaterial.ultraThinMaterial,
                        shape,
                    )
                else Modifier
            DMaterialScope {
                Box(
                    Modifier.fillMaxWidth()
                        .height(
                            theme.size.screenHeight *
                                fraction
                                    .coerceIn(
                                        0.0,
                                        1.0,
                                    )
                                    .toFloat(),
                        )
                        .semantics { testTagsAsResourceId = true }
                        .dAccessibility(
                            accessibilityElement,
                            accessibilityIdentifier,
                        ),
                ) {
                    DMaterialSource(
                        Modifier.fillMaxSize(),
                    ) {
                        Box(
                            Modifier.fillMaxSize()
                                .then(
                                    materialModifier,
                                ),
                        ) {
                            content(
                                toolbarHeight,
                                if (bottom != null) bottomHeight
                                else 0.dp,
                            )
                        }
                    }
                    if (bottom != null)
                        Box(
                            Modifier.align(
                                    Alignment.BottomCenter,
                                )
                                .fillMaxWidth()
                                .dMaterial(
                                    DMaterial
                                        .ultraThinMaterial,
                                    DRoundedCorner(
                                        theme.size
                                            .adaptiveCornerRadius,
                                        setOf(
                                            DRoundedCorner.Corner
                                                .topLeft,
                                            DRoundedCorner.Corner
                                                .topRight,
                                        ),
                                    ),
                                    isLayered =
                                        type ==
                                            DBottomSheetType
                                                .blur,
                                )
                                .onSizeChanged {
                                    bottomHeight =
                                        with(
                                            density,
                                        ) {
                                            it.height.toDp()
                                        }
                                }
                                .navigationBarsPadding()
                                .padding(
                                    vertical =
                                        theme.size.adaptiveCornerRadius /
                                            6,
                                ),
                        ) {
                            bottom()
                        }
                    Row(
                        Modifier.align(
                                Alignment.TopCenter,
                            )
                            .fillMaxWidth()
                            .dMaterial(
                                DMaterial.ultraThinMaterial,
                                DRoundedCorner(
                                    theme.size
                                        .adaptiveCornerRadius,
                                    setOf(
                                        DRoundedCorner.Corner
                                            .bottomLeft,
                                        DRoundedCorner.Corner
                                            .bottomRight,
                                    ),
                                ),
                                isLayered =
                                    type ==
                                        DBottomSheetType.blur,
                            )
                            .onSizeChanged {
                                toolbarHeight =
                                    with(
                                        density,
                                    ) {
                                        it.height.toDp()
                                    }
                            }
                            .padding(
                                top =
                                    theme.size.adaptiveCornerRadius /
                                        4,
                                start =
                                    theme.size.adaptiveCornerRadius /
                                        2,
                                end =
                                    theme.size.adaptiveCornerRadius /
                                        2,
                            ),
                        verticalAlignment =
                            Alignment.CenterVertically,
                    ) {
                        Spacer(
                            Modifier.width(
                                22.dp,
                            ),
                        )
                        DText(
                            title,
                            font =
                                theme.typography.linkSmall,
                            color =
                                if (type == DBottomSheetType.blur)
                                    theme.color.grayscaleBackgroundWeak
                                else null,
                            alignment = TextAlign.Center,
                            modifier =
                                Modifier.weight(
                                        1f,
                                    )
                                    .padding(
                                        theme.size.s16,
                                    ),
                        )
                        if (isCloseButtonVisible)
                            DCloseButton(
                                action = onDismiss,
                                accessibilityIdentifier =
                                    "bottomSheet.close",
                            )
                        else
                            Spacer(
                                Modifier.width(
                                    22.dp,
                                ),
                            )
                    }
                }
            }
        }
    }
}
