package com.medical.doglyad.ai.module.photoview

import androidx.compose.runtime.*
import androidx.compose.ui.platform.LocalContext
import com.medical.doglyad.ai.domain.*
import com.medical.doglyad.ai.ui.DThemeWrapperModifier
import com.medical.doglyad.ai.utility.mock.ModulePreviewFactory

@Composable
fun PhotoViewPreviewView(
    photos: List<UltrasoundExaminationScanPhoto>? = null,
    isRemarks: Boolean = false,
    isDeletionAvailable: Boolean = true,
) {
    val context = LocalContext.current
    val factory = remember {
        ModulePreviewFactory(
            context,
        )
    }
    val values = photos ?: factory.photos
    val model =
        remember(
            values,
            isRemarks,
            isDeletionAvailable,
        ) {
            PhotoViewViewModel(
                    arguments =
                        PhotoViewArguments(
                            getPhotos = { values },
                            getPhotoRemarks = {
                                if (isRemarks)
                                    PhotoViewPreviewFactory
                                        .remarks(
                                            values,
                                        )
                                else emptyList()
                            },
                            initialPhotoID =
                                values.first().id,
                            subTitle =
                                factory.examinationType
                                    .title,
                            onDelete =
                                if (isDeletionAvailable) { _ -> }
                                else null,
                        ),
                    container = factory.container,
                    router = factory.router,
                    messager = factory.messager,
                    getSettingsAI = factory.getSettingsAI,
                    getSubscriptionStatus =
                        factory.getSubscriptionStatus,
                    observeSubscriptionStatus =
                        factory.observeSubscriptionStatus,
                    onSubscriptionStatusUpdated =
                        factory.onSubscriptionStatusUpdated,
                    onRefreshSubscriptionStatus =
                        factory.onRefreshSubscriptionStatus,
                )
                .apply {
                    preparePreview(
                        state.value,
                    )
                }
        }
    DThemeWrapperModifier {
        PhotoViewScreenView(
            model,
        )
    }
}
