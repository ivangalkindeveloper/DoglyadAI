package com.medical.doglyad.ai.camera

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.compose.LocalLifecycleOwner

@Composable
fun DCameraView(
    controller: DCameraControllerInterface,
    modifier: Modifier = Modifier,
) {
    val owner = LocalLifecycleOwner.current
    AndroidView(
        factory = {
            controller.makePreviewView(
                it,
                owner,
            )
        },
        modifier = modifier,
        update = controller::updatePreviewView,
    )
}
