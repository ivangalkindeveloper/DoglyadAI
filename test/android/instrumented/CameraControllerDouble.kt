package com.medical.doglyad.ai.tests

import android.content.Context
import android.graphics.Bitmap
import android.view.View
import androidx.lifecycle.LifecycleOwner
import com.medical.doglyad.ai.camera.*
import kotlinx.coroutines.flow.*

class CameraControllerDouble constructor() : DCameraControllerInterface {
    private val mutableState =
        MutableStateFlow<DCameraSessionState>(
            DCameraSessionState.Stopped,
        )
    override val state = mutableState.asStateFlow()
    private var completion: ((Result<Bitmap>) -> Unit)? = null
    var captures = 0
    var starts = 0
    var stops = 0
    var region: DCameraCropRegion? = null

    override fun startSession() {
        starts++
        mutableState.value = DCameraSessionState.Running
    }

    override fun stopSession() {
        stops++
        mutableState.value = DCameraSessionState.Stopped
    }

    override fun takePhoto(
        cropRegion: DCameraCropRegion,
        completion: (Result<Bitmap>) -> Unit,
    ) {
        captures++
        region = cropRegion
        this.completion = completion
        mutableState.value = DCameraSessionState.Capturing
    }

    override fun makePreviewView(
        context: Context,
        lifecycleOwner: LifecycleOwner,
    ): View =
        View(
            context,
        )

    override fun updatePreviewView(
        view: View,
    ) = Unit

    fun complete(
        result: Result<Bitmap>,
    ) {
        mutableState.value = DCameraSessionState.Running
        completion?.invoke(
            result,
        )
        completion = null
    }
}
