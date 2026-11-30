package com.medical.doglyad.ai.module.photoview

import android.graphics.BitmapFactory
import android.util.Base64
import androidx.compose.animation.core.*
import androidx.compose.animation.core.animateOffsetAsState
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.*
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.*
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.input.pointer.*
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.*
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.medical.doglyad.ai.application.l10n.*
import com.medical.doglyad.ai.ui.*

@Composable
fun PhotoViewZoomableImage(
    photoId: String,
    image: String,
    isSelected: Boolean,
    contentInsets: PaddingValues,
) {
    val viewModel = LocalPhotoViewViewModel.current
    val state by viewModel.state.collectAsStateWithLifecycle()
    val bitmap =
        remember(
            image,
        ) {
            val bytes =
                Base64.decode(
                    image,
                    Base64.DEFAULT,
                )
            requireNotNull(
                    BitmapFactory.decodeByteArray(
                        bytes,
                        0,
                        bytes.size,
                    ),
                )
                .asImageBitmap()
        }
    val density = LocalDensity.current
    val direction = androidx.compose.ui.platform.LocalLayoutDirection.current
    BoxWithConstraints(
        Modifier.fillMaxSize().clipToBounds(),
    ) {
        val viewport =
            with(
                density,
            ) {
                Size(
                    maxWidth.toPx(),
                    maxHeight.toPx(),
                )
            }
        val insets =
            with(
                density,
            ) {
                Rect(
                    contentInsets
                        .calculateLeftPadding(
                            direction,
                        )
                        .toPx(),
                    contentInsets
                        .calculateTopPadding()
                        .toPx(),
                    contentInsets
                        .calculateRightPadding(
                            direction,
                        )
                        .toPx(),
                    contentInsets
                        .calculateBottomPadding()
                        .toPx(),
                )
            }
        val imageSize =
            viewModel.fittedImageSize(
                Size(
                    bitmap.width.toFloat(),
                    bitmap.height.toFloat(),
                ),
                insets,
                viewport,
            )
        val center =
            Offset(
                (viewport.width + insets.left - insets.right) /
                    2,
                (viewport.height + insets.top - insets.bottom) /
                    2,
            )
        var transform by
            remember(
                photoId,
                viewport,
                isSelected,
            ) {
                mutableStateOf(
                    PhotoViewImageTransform(),
                )
            }
        var isDoubleTapAnimated by
            remember(
                photoId,
                viewport,
                isSelected,
            ) {
                mutableStateOf(
                    false,
                )
            }
        val scale by
            animateFloatAsState(
                transform.scale,
                tween(
                    if (isDoubleTapAnimated) 250 else 0,
                    easing =
                        CubicBezierEasing(
                            0.42f,
                            0f,
                            0.58f,
                            1f,
                        ),
                ),
                label = "photoScale",
            )
        val offset by
            animateOffsetAsState(
                transform.offset,
                tween(
                    if (isDoubleTapAnimated) 250 else 0,
                    easing =
                        CubicBezierEasing(
                            0.42f,
                            0f,
                            0.58f,
                            1f,
                        ),
                ),
                label = "photoOffset",
            )
        val renderedTransform by
            rememberUpdatedState(
                PhotoViewImageTransform(
                    scale,
                    offset,
                ),
            )
        Box(
            Modifier.fillMaxSize()
                .pointerInput(
                    photoId,
                    viewport,
                    isSelected,
                    imageSize,
                    center,
                ) {
                    detectTapGestures(
                        onDoubleTap = { location ->
                            isDoubleTapAnimated = true
                            transform =
                                viewModel.onDoubleTapPhoto(
                                    renderedTransform,
                                    location,
                                    imageSize,
                                    viewport,
                                    center,
                                )
                        },
                    )
                }
                .pointerInput(
                    photoId,
                    viewport,
                    isSelected,
                    imageSize,
                    center,
                ) {
                    awaitEachGesture {
                        awaitFirstDown(
                            requireUnconsumed = false,
                        )
                        var isTransforming = false
                        do {
                            val event = awaitPointerEvent()
                            if (
                                !isTransforming &&
                                    (event.changes.count { it.pressed } > 1 || transform.scale > 1f)
                            ) {
                                isTransforming = true
                                isDoubleTapAnimated = false
                                transform = renderedTransform
                            }
                            if (isTransforming) {
                                transform =
                                    viewModel.transformed(
                                        transform,
                                        event
                                            .calculateZoom(),
                                        event.calculatePan(),
                                        event
                                            .calculateCentroid(
                                                useCurrent =
                                                    false,
                                            ),
                                        imageSize,
                                        viewport,
                                        center,
                                    )
                                event.changes
                                    .filter { it.positionChanged() }
                                    .forEach { it.consume() }
                            }
                        } while (event.changes.any { it.pressed })
                    }
                },
        ) {
            val displayedSize =
                Size(
                    imageSize.width *
                        renderedTransform.scale,
                    imageSize.height *
                        renderedTransform.scale,
                )
            val displayedCenter = center + renderedTransform.offset
            val cornerRadius = DTheme.current.size.cardCornerRadius
            Canvas(
                Modifier.fillMaxSize()
                    .testTag(
                        "photoView.image.$photoId.offset.${renderedTransform.offset.x.toInt()}.${renderedTransform.offset.y.toInt()}.scale.${(renderedTransform.scale * 100).toInt()}",
                    ),
            ) {
                val left = displayedCenter.x - displayedSize.width / 2
                val top = displayedCenter.y - displayedSize.height / 2
                val path =
                    Path().apply {
                        addRoundRect(
                            RoundRect(
                                Rect(
                                    left,
                                    top,
                                    left +
                                        displayedSize.width,
                                    top +
                                        displayedSize.height,
                                ),
                                CornerRadius(
                                    cornerRadius.toPx(),
                                ),
                            ),
                        )
                    }
                clipPath(
                    path,
                ) {
                    drawImage(
                        bitmap,
                        dstOffset =
                            IntOffset(
                                left.toInt(),
                                top.toInt(),
                            ),
                        dstSize =
                            IntSize(
                                displayedSize.width
                                    .toInt()
                                    .coerceAtLeast(
                                        1,
                                    ),
                                displayedSize.height
                                    .toInt()
                                    .coerceAtLeast(
                                        1,
                                    ),
                            ),
                        filterQuality = FilterQuality.Medium,
                    )
                }
            }
            if (state.isRemarksVisible)
                viewModel
                    .remarkPoints(
                        photoId,
                    )
                    .forEach { point ->
                        val position =
                            renderedTransform.position(
                                Offset(
                                    point.x.toFloat(),
                                    point.y.toFloat(),
                                ),
                                imageSize,
                                center,
                            )
                        val markerSize =
                            with(
                                density,
                            ) {
                                DTheme.current.size.s48.toPx()
                            }
                        Box(
                            Modifier.absoluteOffset {
                                IntOffset(
                                    (position.x - markerSize / 2)
                                        .toInt(),
                                    (position.y - markerSize / 2)
                                        .toInt(),
                                )
                            },
                        ) {
                            DImageAnnotationMarker(
                                title = point.title,
                                onTap = {
                                    viewModel.onTapRemark(
                                        point,
                                    )
                                },
                                accessibilityIdentifier =
                                    "photoView.remark.${point.id}",
                            )
                        }
                    }
        }
    }
}
