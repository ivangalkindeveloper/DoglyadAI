package com.medical.doglyad.ai.module.scancamera

import android.graphics.BitmapFactory
import android.util.Base64
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextAlign
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.medical.doglyad.ai.application.l10n.L10NKey
import com.medical.doglyad.ai.application.l10n.L10NParameter
import com.medical.doglyad.ai.ui.*

@Composable
fun ScanCameraPhotoListView() {
    val viewModel = LocalScanCameraViewModel.current
    val state by viewModel.state.collectAsStateWithLifecycle()
    val theme = DTheme.current
    val isLoading =
        when (state) {
            is ScanCameraPreparationLoadingState,
            is ScanCameraCaptureLoadingState -> true
            else -> false
        }
    if (viewModel.photos.isNotEmpty())
        Column(
            Modifier.testTag(
                "scanCamera.photoCount.${viewModel.photos.size}",
            ),
        ) {
            Row(
                Modifier.horizontalScroll(
                        rememberScrollState(),
                    )
                    .padding(
                        horizontal = theme.size.s16,
                    )
                    .padding(
                        bottom = theme.size.s8,
                    ),
            ) {
                viewModel.photos.forEach { photo ->
                    key(
                        photo.id,
                    ) {
                        val image =
                            remember(
                                photo.id,
                                photo.thumbnailData,
                            ) {
                                val bytes =
                                    Base64.decode(
                                        photo.thumbnailData
                                            ?: photo.data,
                                        Base64.DEFAULT,
                                    )
                                requireNotNull(
                                        BitmapFactory
                                            .decodeByteArray(
                                                bytes,
                                                0,
                                                bytes.size,
                                            ),
                                    )
                                    .asImageBitmap()
                            }
                        DPhotoCard(
                            image,
                            DPhotoCardConfiguration(
                                DPhotoCardConfiguration.Badge.Delete {
                                    viewModel
                                        .onTapDeletePhoto(
                                            photo,
                                        )
                                },
                            ),
                            onTap = {
                                viewModel.onTapPhoto(
                                    photo,
                                )
                            },
                            isDisabled = isLoading,
                            accessibilityIdentifier =
                                "scanCamera.photo.${photo.id}",
                        )
                    }
                }
            }
            DText(
                viewModel.l10n.text(
                    L10NKey.scanMaxPhotoDescription,
                    mapOf(
                        L10NParameter.count to
                            viewModel.photoMaxCount
                                .toString(),
                    ),
                ),
                font = theme.typography.textSmall,
                color = theme.color.grayscaleLine,
                alignment = TextAlign.Center,
                modifier =
                    Modifier.fillMaxWidth()
                        .padding(
                            horizontal = theme.size.s16,
                        ),
            )
        }
}
