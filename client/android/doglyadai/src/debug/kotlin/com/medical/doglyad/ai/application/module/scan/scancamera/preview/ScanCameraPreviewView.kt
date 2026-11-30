package com.medical.doglyad.ai.module.scancamera

import androidx.compose.runtime.*
import androidx.compose.ui.platform.LocalContext
import com.medical.doglyad.ai.camera.DSimulatorCameraController
import com.medical.doglyad.ai.ui.*
import com.medical.doglyad.ai.utility.mock.ModulePreviewFactory

@Composable
fun ScanCameraPreviewView(
    state: ScanCameraStateInterface,
    photoCount: Int = 1,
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
            photoCount,
        ) {
            val photos =
                if (photoCount == 1) factory.photos
                else
                    factory.cameraPhotos.take(
                        photoCount,
                    )
            ScanCameraViewModel(
                    arguments =
                        ScanCameraArguments(
                            DSimulatorCameraController(),
                            { photos },
                            {},
                            6,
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
                        state,
                    )
                }
        }
    DThemeWrapperModifier {
        ScanCameraBottomSheetView(
            model,
        )
    }
}
