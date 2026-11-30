package com.medical.doglyad.ai.module.reportdetail

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.unit.dp
import com.medical.doglyad.ai.ui.*

@Composable
fun ReportDetailPhotosView(
    isDisabled: Boolean = false,
) {
    val viewModel = LocalReportDetailViewModel.current
    val theme = DTheme.current
    Row(
        Modifier.horizontalScroll(
                rememberScrollState(),
            )
            .padding(
                horizontal = theme.size.s16,
            )
            .padding(
                bottom =
                    if (viewModel.report.examinationData.photos.isEmpty()) 0.dp
                    else theme.size.s16,
            ),
        verticalAlignment = Alignment.Bottom,
    ) {
        viewModel.report.examinationData.photos.forEach { photo ->
            key(
                photo.id,
            ) {
                val image =
                    remember(
                        photo.id,
                        photo.thumbnailData,
                        photo.data,
                    ) {
                        val bytes =
                            android.util.Base64.decode(
                                photo.thumbnailData
                                    ?: photo.data,
                                android.util.Base64.DEFAULT,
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
                    viewModel.photoCardConfiguration(
                        photo.id,
                    ),
                    {
                        viewModel.onTapPhoto(
                            photo,
                        )
                    },
                    isDisabled,
                    accessibilityIdentifier =
                        "reportDetail.photo.${photo.id}",
                )
            }
        }
    }
}
