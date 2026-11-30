package com.medical.doglyad.ai.camera

import android.content.Context
import android.graphics.Bitmap
import android.view.View
import androidx.lifecycle.LifecycleOwner
import kotlinx.coroutines.flow.StateFlow

interface DCameraControllerInterface {
    val state: StateFlow<DCameraSessionState>

    fun startSession()

    fun stopSession()

    fun takePhoto(
        cropRegion: DCameraCropRegion,
        completion: (Result<Bitmap>) -> Unit,
    )

    fun makePreviewView(
        context: Context,
        lifecycleOwner: LifecycleOwner,
    ): View

    fun updatePreviewView(
        view: View,
    )
}
