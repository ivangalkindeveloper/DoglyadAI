package com.medical.doglyad.ai.camera

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Matrix
import android.graphics.RectF
import android.util.Size
import android.view.View
import androidx.camera.core.*
import androidx.camera.core.resolutionselector.*
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.core.content.ContextCompat
import androidx.core.view.doOnLayout
import androidx.lifecycle.LifecycleOwner
import java.util.UUID
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.*

class DDeviceCameraController
constructor(
    private val context: Context,
) : DCameraControllerInterface {
    private val mutableState =
        MutableStateFlow<DCameraSessionState>(
            DCameraSessionState.Stopped,
        )
    override val state = mutableState.asStateFlow()
    private var previewView: PreviewView? = null
    private var lifecycleOwner: LifecycleOwner? = null
    private var provider: ProcessCameraProvider? = null
    private var preview: Preview? = null
    private var output: ImageCapture? = null
    private var sessionID: UUID? = null
    private var captureTask: Job? = null
    private var boundView: PreviewView? = null
    private val scope =
        CoroutineScope(
            SupervisorJob() + Dispatchers.Main.immediate,
        )

    override fun startSession() {
        if (sessionID != null) return
        sessionID = UUID.randomUUID()
        mutableState.value = DCameraSessionState.Loading
        configureSession()
    }

    override fun stopSession() {
        sessionID = null
        captureTask?.cancel()
        captureTask = null
        val cases =
            listOfNotNull(
                    preview,
                    output,
                )
                .toTypedArray()
        if (cases.isNotEmpty())
            provider?.unbind(
                *cases,
            )
        preview = null
        output = null
        boundView = null
        previewView = null
        lifecycleOwner = null
        mutableState.value = DCameraSessionState.Stopped
    }

    override fun takePhoto(
        cropRegion: DCameraCropRegion,
        completion: (Result<Bitmap>) -> Unit,
    ) {
        val capture = output ?: return
        val identity = sessionID ?: return
        if (state.value != DCameraSessionState.Running) return
        mutableState.value = DCameraSessionState.Capturing
        capture.targetRotation = previewView?.display?.rotation ?: capture.targetRotation
        capture.takePicture(
            ContextCompat.getMainExecutor(
                context,
            ),
            object : ImageCapture.OnImageCapturedCallback() {
                override fun onCaptureSuccess(
                    image: ImageProxy,
                ) {
                    if (sessionID != identity) {
                        image.close()
                        return
                    }
                    captureTask =
                        scope.launch(
                            start =
                                CoroutineStart.UNDISPATCHED,
                        ) {
                            var captured: Bitmap? = null
                            try {
                                withContext(
                                    Dispatchers.Default,
                                ) {
                                    captured =
                                        makeImage(
                                            image,
                                            cropRegion,
                                        )
                                }
                                ensureActive()
                                if (sessionID == identity) {
                                    val result =
                                        requireNotNull(
                                            captured,
                                        )
                                    captured = null
                                    mutableState.value = DCameraSessionState.Running
                                    completion(
                                        Result.success(
                                            result,
                                        ),
                                    )
                                }
                            } catch (
                            error: CancellationException,
                            ) {
                                throw error
                            } catch (
                            error: Exception,
                            ) {
                                if (sessionID == identity) {
                                    mutableState.value = DCameraSessionState.Running
                                    completion(
                                        Result.failure(
                                            error,
                                        ),
                                    )
                                }
                            } finally {
                                image.close()
                                captured?.recycle()
                            }
                        }
                }

                override fun onError(
                    exception: ImageCaptureException,
                ) {
                    if (sessionID != identity) return
                    mutableState.value = DCameraSessionState.Running
                    completion(
                        Result.failure(
                            exception,
                        ),
                    )
                }
            },
        )
    }

    override fun makePreviewView(
        context: Context,
        lifecycleOwner: LifecycleOwner,
    ): View {
        val view =
            PreviewView(
                    context,
                )
                .apply {
                    scaleType = PreviewView.ScaleType.FILL_CENTER
                    implementationMode = PreviewView.ImplementationMode.COMPATIBLE
                }
        previewView = view
        this.lifecycleOwner = lifecycleOwner
        view.doOnLayout { configureSession() }
        return view
    }

    override fun updatePreviewView(
        view: View,
    ) {
        if (previewView === view) configureSession()
    }

    private fun configureSession() {
        val identity = sessionID ?: return
        val view = previewView ?: return
        val owner = lifecycleOwner ?: return
        val viewport = view.viewPort ?: return
        if (boundView === view) return
        boundView = view
        val future =
            ProcessCameraProvider.getInstance(
                context,
            )
        future.addListener(
            {
                if (sessionID != identity || previewView !== view) return@addListener
                try {
                    val cameraProvider = future.get()
                    provider = cameraProvider
                    val resolution =
                        ResolutionSelector.Builder()
                            .setAspectRatioStrategy(
                                AspectRatioStrategy
                                    .RATIO_16_9_FALLBACK_AUTO_STRATEGY,
                            )
                            .setResolutionStrategy(
                                ResolutionStrategy(
                                    Size(
                                        1920,
                                        1080,
                                    ),
                                    ResolutionStrategy
                                        .FALLBACK_RULE_CLOSEST_LOWER_THEN_HIGHER,
                                ),
                            )
                            .build()
                    val preview =
                        Preview.Builder()
                            .setResolutionSelector(
                                resolution,
                            )
                            .build()
                    val output =
                        ImageCapture.Builder()
                            .setResolutionSelector(
                                resolution,
                            )
                            .setCaptureMode(
                                ImageCapture
                                    .CAPTURE_MODE_MINIMIZE_LATENCY,
                            )
                            .setFlashMode(
                                ImageCapture.FLASH_MODE_OFF,
                            )
                            .build()
                    preview.setSurfaceProvider(
                        view.surfaceProvider,
                    )
                    this.preview = preview
                    this.output = output
                    val group =
                        UseCaseGroup.Builder()
                            .addUseCase(
                                preview,
                            )
                            .addUseCase(
                                output,
                            )
                            .setViewPort(
                                viewport,
                            )
                            .build()
                    cameraProvider.bindToLifecycle(
                        owner,
                        CameraSelector.DEFAULT_BACK_CAMERA,
                        group,
                    )
                    mutableState.value = DCameraSessionState.Running
                } catch (
                error: Exception,
                ) {
                    boundView = null
                    sessionID = null
                    mutableState.value =
                        DCameraSessionState.Failed(
                            error,
                        )
                }
            },
            ContextCompat.getMainExecutor(
                context,
            ),
        )
    }

    private fun makeImage(
        image: ImageProxy,
        region: DCameraCropRegion,
    ): Bitmap {
        val raw = image.toBitmap()
        var upright: Bitmap? = null
        var visible: Bitmap? = null
        var result: Bitmap? = null
        try {
            val matrix =
                Matrix().apply {
                    setRotate(
                        image.imageInfo.rotationDegrees
                            .toFloat(),
                    )
                }
            val full =
                RectF(
                    0f,
                    0f,
                    raw.width.toFloat(),
                    raw.height.toFloat(),
                )
            matrix.mapRect(
                full,
            )
            val crop =
                RectF(
                    image.cropRect,
                )
            matrix.mapRect(
                crop,
            )
            crop.offset(
                -full.left,
                -full.top,
            )
            upright =
                Bitmap.createBitmap(
                    raw,
                    0,
                    0,
                    raw.width,
                    raw.height,
                    matrix,
                    true,
                )
            val left =
                crop.left
                    .toInt()
                    .coerceIn(
                        0,
                        upright.width - 1,
                    )
            val top =
                crop.top
                    .toInt()
                    .coerceIn(
                        0,
                        upright.height - 1,
                    )
            val width =
                crop
                    .width()
                    .toInt()
                    .coerceIn(
                        1,
                        upright.width - left,
                    )
            val height =
                crop
                    .height()
                    .toInt()
                    .coerceIn(
                        1,
                        upright.height - top,
                    )
            visible =
                Bitmap.createBitmap(
                    upright,
                    left,
                    top,
                    width,
                    height,
                )
            result =
                requireNotNull(
                    DCameraPhotoCrop.crop(
                        visible,
                        region,
                    ),
                )
            return result
        } finally {
            listOfNotNull(
                    raw,
                    upright,
                    visible,
                )
                .distinct()
                .filter { it !== result }
                .forEach { it.recycle() }
        }
    }
}
