package com.medical.doglyad.ai.module.scan

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.*
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.medical.doglyad.ai.application.l10n.*
import com.medical.doglyad.ai.domain.*
import com.medical.doglyad.ai.ui.*

@Composable
fun ScanPhotoListView(
    isDisabled: Boolean = false,
) {
    val viewModel = LocalScanViewModel.current
    val state by viewModel.state.collectAsStateWithLifecycle()
    val theme = DTheme.current
    val isMediaSelectionDisabled =
        when (state) {
            is ScanGenerationLoadingState -> true
            else -> viewModel.isPhotoLimitReached
        }
    if (viewModel.photos.isNotEmpty()) {
        Column(
            Modifier.padding(
                bottom = theme.size.s8,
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
                if (!viewModel.isPhotoLimitReached) {
                    ScanMediaButtonView(
                        true,
                        viewModel::onTapImport,
                        isMediaSelectionDisabled ||
                            isDisabled,
                    )
                    Spacer(
                        Modifier.width(
                            theme.size.s8,
                        ),
                    )
                }
                viewModel.photos.forEachIndexed { index, photo ->
                    key(
                        photo.id,
                    ) {
                        val image =
                            remember(
                                photo.id,
                                photo.thumbnailData,
                            ) {
                                val bytes =
                                    android.util.Base64
                                        .decode(
                                            photo.thumbnailData
                                                ?: photo
                                                    .data,
                                            android.util.Base64
                                                .DEFAULT,
                                        )
                                requireNotNull(
                                        android.graphics.BitmapFactory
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
                            isDisabled = isDisabled,
                            accessibilityIdentifier =
                                "scan.photo.${index + 1}.${photo.id}",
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
                theme.typography.textSmall,
                theme.color.grayscalePlacehold,
                alignment = TextAlign.Center,
                modifier =
                    Modifier.padding(
                        horizontal = theme.size.s16,
                    ),
            )
        }
    }
}
