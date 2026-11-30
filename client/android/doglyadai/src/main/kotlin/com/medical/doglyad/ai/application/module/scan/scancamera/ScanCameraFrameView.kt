package com.medical.doglyad.ai.module.scancamera

import androidx.compose.foundation.layout.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.layout.*
import com.medical.doglyad.ai.ui.DCaptureFrame

@Composable
fun ScanCameraFrameView(
    onFrameChanged: (Rect) -> Unit,
) {
    DCaptureFrame(
        Modifier.fillMaxWidth()
            .aspectRatio(
                3f / 2f,
            )
            .onGloballyPositioned {
                onFrameChanged(
                    it.boundsInWindow(),
                )
            },
    )
}
