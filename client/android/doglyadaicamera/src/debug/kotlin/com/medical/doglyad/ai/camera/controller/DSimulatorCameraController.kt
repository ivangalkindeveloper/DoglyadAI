package com.medical.doglyad.ai.camera

import android.content.Context
import android.graphics.Bitmap
import android.view.View
import android.widget.ImageView
import androidx.lifecycle.LifecycleOwner
import java.util.UUID
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.*

class DSimulatorCameraController constructor() : DCameraControllerInterface {
    private val mutableState =
        MutableStateFlow<DCameraSessionState>(
            DCameraSessionState.Stopped,
        )
    override val state = mutableState.asStateFlow()
    private var image =
        SimulatorCameraImageFactory.makeImage(
            0,
        )
    private var previewView: ImageView? = null
    private var captureNumber = 0
    private var sessionID: UUID? = null
    private var captureTask: Job? = null
    private val scope =
        CoroutineScope(
            SupervisorJob() + Dispatchers.Main.immediate,
        )

    override fun startSession() {
        if (sessionID != null) return
        sessionID = UUID.randomUUID()
        mutableState.value = DCameraSessionState.Running
    }

    override fun stopSession() {
        sessionID = null
        captureTask?.cancel()
        captureTask = null
        mutableState.value = DCameraSessionState.Stopped
    }

    override fun takePhoto(
        cropRegion: DCameraCropRegion,
        completion: (Result<Bitmap>) -> Unit,
    ) {
        val identity = sessionID ?: return
        if (state.value != DCameraSessionState.Running) return
        mutableState.value = DCameraSessionState.Capturing
        captureNumber++
        val captureNumber = captureNumber
        captureTask =
            scope.launch {
                delay(
                    100,
                )
                if (sessionID != identity) return@launch
                val previous = image
                image =
                    SimulatorCameraImageFactory.makeImage(
                        captureNumber,
                    )
                previewView?.setImageBitmap(
                    image,
                )
                previous.recycle()
                captureTask = null
                mutableState.value = DCameraSessionState.Running
                completion(
                    runCatching {
                        val cropped =
                            requireNotNull(
                                DCameraPhotoCrop.crop(
                                    image,
                                    cropRegion,
                                ),
                            )
                        if (cropped === image)
                            requireNotNull(
                                image.copy(
                                    Bitmap.Config.ARGB_8888,
                                    false,
                                ),
                            )
                        else cropped
                    },
                )
            }
    }

    override fun makePreviewView(
        context: Context,
        lifecycleOwner: LifecycleOwner,
    ): View =
        ImageView(
                context,
            )
            .apply {
                scaleType = ImageView.ScaleType.CENTER_CROP
                setImageBitmap(
                    image,
                )
                previewView = this
            }

    override fun updatePreviewView(
        view: View,
    ) {}
}
