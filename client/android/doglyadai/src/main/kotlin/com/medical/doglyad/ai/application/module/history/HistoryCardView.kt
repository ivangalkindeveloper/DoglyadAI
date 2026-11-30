package com.medical.doglyad.ai.module.history

import android.graphics.BitmapFactory
import android.util.Base64
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.medical.doglyad.ai.domain.UltrasoundExaminationReport
import com.medical.doglyad.ai.ui.*
import com.medical.doglyad.ai.utility.extension.localizedTime
import java.time.Instant
import kotlin.random.Random

@Composable
fun HistoryCardView(
    report: UltrasoundExaminationReport,
    onTap: () -> Unit,
) {
    val container = com.medical.doglyad.ai.core.LocalDependencyContainer.current
    val theme = DTheme.current
    val examinationData = report.examinationData
    DCard(
        action = onTap,
        content = {
            Row(
                verticalAlignment = Alignment.Top,
            ) {
                if (examinationData.photos.isNotEmpty())
                    Box(
                        Modifier.padding(
                            end = theme.size.s20,
                        ),
                    ) {
                        examinationData.photos.forEach { photo ->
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
                                                    ?: photo
                                                        .data,
                                                Base64
                                                    .DEFAULT,
                                            )
                                        requireNotNull(
                                                BitmapFactory
                                                    .decodeByteArray(
                                                        bytes,
                                                        0,
                                                        bytes
                                                            .size,
                                                    ),
                                            )
                                            .asImageBitmap()
                                    }
                                val offset =
                                    remember(
                                        photo.id,
                                    ) {
                                        val random =
                                            Random(
                                                photo.id
                                                    .hashCode(),
                                            )
                                        Triple(
                                            random.nextFloat() * 8 -
                                                4,
                                            random.nextFloat() * 8 -
                                                4,
                                            random.nextFloat() * 16 -
                                                8,
                                        )
                                    }
                                Box(
                                    Modifier.offset(
                                            offset.first.dp,
                                            offset.second.dp,
                                        )
                                        .graphicsLayer {
                                            rotationZ = offset.third
                                        },
                                ) {
                                    DPhotoCard(
                                        image,
                                    )
                                    DCardBackground(
                                        theme.size
                                            .cardCornerRadius,
                                        borderColor =
                                            theme.color
                                                .grayscaleBackground,
                                        lineWidth = .5.dp,
                                        modifier =
                                            Modifier
                                                .matchParentSize(),
                                    )
                                }
                            }
                        }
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
                            examinationData.patientName,
                            theme.typography.linkSmall,
                            modifier =
                                Modifier.weight(
                                        1f,
                                    )
                                    .padding(
                                        end = theme.size.s8,
                                    ),
                        )
                        DText(
                            Instant.parse(
                                    report.date,
                                )
                                .localizedTime(),
                            theme.typography.textSmall,
                            theme.color.grayscaleLabel,
                        )
                    }
                    DText(
                        container.ultrasoundExaminationTypesById[
                                examinationData.ultrasoundExaminationTypeId]
                            ?.title
                            .orEmpty(),
                        theme.typography.linkSmall,
                        theme.color.grayscalePlacehold,
                    )
                    DText(
                        examinationData
                            .examinationDescription,
                        theme.typography.textSmall,
                        theme.color.grayscaleLabel,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        },
        accessibilityIdentifier =
            "history.report.${report.id}",
    )
}
