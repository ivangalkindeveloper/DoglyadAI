package com.medical.doglyad.ai.module.photolibrarypicker

import android.graphics.Bitmap
import androidx.compose.runtime.*
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import com.medical.doglyad.ai.ui.DScreen
import com.medical.doglyad.ai.ui.DThemeWrapperModifier
import com.medical.doglyad.ai.utility.mock.ModulePreviewFactory

@Composable
fun PhotoLibraryPickerPreviewView(
    state: PhotoLibraryPickerStateInterface,
) {
    val context = LocalContext.current
    val factory = remember {
        ModulePreviewFactory(
            context,
        )
    }
    val model =
        remember(
            state,
        ) {
            PhotoLibraryPickerViewModel(
                    arguments =
                        PhotoLibraryPickerArguments(
                            5,
                        ) { images ->
                            images.forEach(
                                Bitmap::recycle,
                            )
                        },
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
                        state,
                    )
                }
        }

    if (!LocalInspectionMode.current)
        DThemeWrapperModifier {
            DScreen(
                content = { _, _ ->
                    PhotoLibraryPickerBottomSheetView(
                        model,
                    )
                },
            )
        }
}
