package com.medical.doglyad.ai.camera

import android.content.Context

object DCameraControllerFactory {
    fun make(
        context: Context,
    ): DCameraControllerInterface =
        DDeviceCameraController(
            context.applicationContext,
        )
}
