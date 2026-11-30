package com.medical.doglyad.ai.module.scancamera

import androidx.compose.foundation.layout.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.medical.doglyad.ai.application.l10n.L10NKey
import com.medical.doglyad.ai.ui.*

internal val LocalScanCameraViewModel =
    staticCompositionLocalOf<ScanCameraViewModel> {
        error(
            "ScanCamera scope is missing",
        )
    }

@Composable
fun ScanCameraBottomSheetView(
    viewModel: ScanCameraViewModel,
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val isCapturing =
        when (state) {
            is ScanCameraCaptureLoadingState -> true
            else -> false
        }
    CompositionLocalProvider(
        LocalScanCameraViewModel provides viewModel,
    ) {
        DBottomSheet(
            type = DBottomSheetType.blur,
            title = viewModel.l10n[L10NKey.scanCameraTitle],
            fraction = .9,
            onDismiss = viewModel::onTapBack,
            content = { toolbarInset, bottomInset ->
                Box(
                    Modifier.fillMaxSize(),
                    contentAlignment = Alignment.BottomCenter,
                ) {
                    ScanCameraFeedView()
                    Column(
                        Modifier.fillMaxSize()
                            .padding(
                                top = toolbarInset,
                                bottom = bottomInset,
                            )
                            .padding(
                                DTheme.current.size.s16,
                            ),
                        horizontalAlignment =
                            Alignment.CenterHorizontally,
                    ) {
                        Box(
                            Modifier.weight(
                                1f,
                            ),
                            contentAlignment =
                                Alignment.Center,
                        ) {
                            ScanCameraFrameStateView()
                        }
                        ScanCameraCaptureButtonView(
                            isCapturing,
                        )
                    }
                }
            },
            bottom = {
                Column(
                    Modifier.fillMaxWidth(),
                    verticalArrangement =
                        Arrangement.spacedBy(
                            DTheme.current.size.s8,
                        ),
                ) {
                    ScanCameraDescriptionView()
                    ScanCameraPhotoListView()
                }
            },
        )
    }
}
