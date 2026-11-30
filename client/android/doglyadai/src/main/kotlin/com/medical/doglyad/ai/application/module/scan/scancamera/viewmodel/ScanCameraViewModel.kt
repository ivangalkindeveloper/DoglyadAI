package com.medical.doglyad.ai.module.scancamera

import android.graphics.Bitmap
import androidx.compose.runtime.*
import androidx.compose.ui.geometry.Rect
import androidx.lifecycle.viewModelScope
import com.medical.doglyad.ai.application.analytics.*
import com.medical.doglyad.ai.application.l10n.L10NKey
import com.medical.doglyad.ai.application.router.*
import com.medical.doglyad.ai.application.router.DRouter
import com.medical.doglyad.ai.application.viewmodel.DModuleViewModel
import com.medical.doglyad.ai.camera.*
import com.medical.doglyad.ai.core.DependencyContainer
import com.medical.doglyad.ai.domain.*
import com.medical.doglyad.ai.domain.UltrasoundExaminationScanPhoto
import com.medical.doglyad.ai.module.photoview.PhotoViewArguments
import com.medical.doglyad.ai.ui.DMessager
import com.medical.doglyad.ai.utility.extension.showUnknownError
import io.ivangalkindeveloper.router.*
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.*

class ScanCameraViewModel
constructor(
    container: DependencyContainer,
    router: DRouter,
    getSubscriptionStatus: () -> SubscriptionStatus?,
    private val messager: DMessager,
    observeSubscriptionStatus:
        () -> kotlinx.coroutines.flow.Flow<
                SubscriptionStatus?
            >,
    onSubscriptionStatusUpdated:
        (SubscriptionStatus?) -> Unit,
    getSettingsAI: () -> SettingsAI,
    onRefreshSubscriptionStatus: suspend () -> Unit,
    private val arguments: ScanCameraArguments,
) :
    DModuleViewModel<ScanCameraStateInterface>(
        ScanCameraPreparationLoadingState(),
        container = container,
        router = router,
        getSubscriptionStatus = getSubscriptionStatus,
        observeSubscriptionStatus =
            observeSubscriptionStatus,
        getSettingsAI = getSettingsAI,
        onRefreshSubscriptionStatus =
            onRefreshSubscriptionStatus,
        onSubscriptionStatusUpdated =
            onSubscriptionStatusUpdated,
        analyticsDestination =
            AnalyticsRouteDestination.BottomSheet(
                AnalyticsBottomSheet.scanCamera,
            ),
    ) {
    val cameraController = arguments.cameraController
    var photos by
        mutableStateOf(
            arguments.getPhotos(),
        )
        private set

    private var captureFrame by
        mutableStateOf(
            Rect.Zero,
        )
        private set

    private var previewFrame by
        mutableStateOf(
            Rect.Zero,
        )
        private set

    val photoMaxCount = arguments.photoMaxCount
    private var cameraObservation: Job? = null

    val isCaptureFrameReady: Boolean
        get() =
            !captureFrame.isEmpty &&
                !previewFrame.isEmpty &&
                captureFrame.left >= previewFrame.left &&
                captureFrame.right <= previewFrame.right &&
                captureFrame.top >= previewFrame.top &&
                captureFrame.bottom <= previewFrame.bottom

    override fun onDisappear() {
        super.onDisappear()
        cancelCamera()
        emit(
            ScanCameraStoppedState(),
        )
    }

    fun onCameraAppear() {
        if (isPreviewSnapshot) return
        if (cameraObservation != null) return
        cameraObservation =
            viewModelScope
                .launch(
                    start = CoroutineStart.LAZY,
                ) {
                    cameraController.state.collect { snapshot ->
                        if (snapshot is DCameraSessionState.Failed)
                            messager.showUnknownError(
                                l10n,
                            )
                        refreshCameraState()
                    }
                }
                .also { it.start() }
        cameraController.startSession()
        refreshCameraState()
    }

    fun onTapBack() {
        cancelCamera()
        coordinator.dismissSheet()
    }

    fun onPermissionDenied() {
        cancelCamera()
        coordinator.dismissSheet()
        coordinator.sheet(
            SheetType.permissionCamera,
        )
    }

    fun updateCaptureFrame(
        frame: Rect,
    ) {
        captureFrame = frame
    }

    fun updatePreviewFrame(
        frame: Rect,
    ) {
        previewFrame = frame
    }

    fun onTapPhoto(
        photo: UltrasoundExaminationScanPhoto,
    ) {
        if (cameraObservation == null) return
        cancelCamera()
        coordinator.dismissSheet()
        coordinator.screen(
            ScreenType.photoView,
            PhotoViewArguments(
                getPhotos = arguments.getPhotos,
                initialPhotoID = photo.id,
                onDelete = { selected ->
                    arguments.onPhotosUpdated(
                        arguments.getPhotos().filter {
                            it.id != selected.id
                        },
                    )
                },
            ),
        )
    }

    fun onTapCapture() {
        val observation = cameraObservation ?: return
        when (state.value) {
            is ScanCameraReadyState -> Unit
            else -> return
        }
        if (!isCaptureFrameReady || photos.size >= photoMaxCount) return
        emit(
            ScanCameraCaptureLoadingState(),
        )
        analytics.buttonTapped(
            AnalyticsButton.scanCapture,
            AnalyticsParameters(
                mapOf(
                    AnalyticsParameter.itemCount to
                        AnalyticsValue.Int(
                            photos.size,
                        ),
                ),
            ),
        )
        val region =
            DCameraCropRegion(
                captureFrame.translate(
                    -previewFrame.left,
                    -previewFrame.top,
                ),
                previewFrame.size,
            )
        cameraController.takePhoto(
            region,
        ) { result ->
            if (cameraObservation !== observation) {
                result.getOrNull()?.recycle()
            } else
                result.fold(
                    onSuccess = ::onCapture,
                    onFailure = {
                        emit(
                            ScanCameraReadyState(),
                        )
                        refreshCameraState()
                        messager.showUnknownError(
                            l10n,
                        )
                    },
                )
        }
    }

    fun onTapDeletePhoto(
        photo: UltrasoundExaminationScanPhoto,
    ) {
        if (photos.none { it.id == photo.id }) return
        analytics.buttonTapped(
            AnalyticsButton.scanDeletePhoto,
            AnalyticsParameters(
                mapOf(
                    AnalyticsParameter.itemCount to
                        AnalyticsValue.Int(
                            photos.size,
                        ),
                ),
            ),
        )
        updatePhotos(
            photos.filter { it.id != photo.id },
        )
    }

    private fun cancelCamera() {
        cancelOperationTask()
        cameraObservation?.cancel()
        cameraObservation = null
        cameraController.stopSession()
    }

    private fun onCapture(
        image: Bitmap,
    ) {
        val observation = cameraObservation
        if (observation == null || photos.size >= photoMaxCount) {
            image.recycle()
            return
        }
        emit(
            ScanCameraCaptureLoadingState(),
        )
        operationTask =
            viewModelScope.launch(
                start = CoroutineStart.UNDISPATCHED,
            ) {
                try {
                    val photo =
                        UltrasoundExaminationScanPhoto.make(
                            image,
                        )
                    ensureActive()
                    if (cameraObservation !== observation || photos.size >= photoMaxCount)
                        return@launch
                    updatePhotos(
                        photos + photo,
                    )
                    emit(
                        ScanCameraReadyState(),
                    )
                    refreshCameraState()
                    if (photos.size >= photoMaxCount) onTapBack()
                } catch (
                error: CancellationException,
                ) {
                    throw error
                } catch (
                error: Exception,
                ) {
                    if (cameraObservation === observation) {
                        emit(
                            ScanCameraReadyState(),
                        )
                        refreshCameraState()
                        messager.showUnknownError(
                            l10n,
                        )
                    }
                } finally {
                    image.recycle()
                }
            }
    }

    private fun updatePhotos(
        photos: List<UltrasoundExaminationScanPhoto>,
    ) {
        animate {
            this.photos = photos
            arguments.onPhotosUpdated(
                photos,
            )
        }
    }

    private fun refreshCameraState() {
        if (cameraObservation == null) return
        when (state.value) {
            is ScanCameraCaptureLoadingState -> return
            else -> Unit
        }
        if (photos.size >= photoMaxCount) {
            emit(
                ScanCameraReadyState(),
            )
            return
        }
        emit(
            when (cameraController.state.value) {
                DCameraSessionState.Loading -> ScanCameraPreparationLoadingState()
                DCameraSessionState.Running -> ScanCameraReadyState()
                DCameraSessionState.Capturing -> ScanCameraCaptureLoadingState()
                DCameraSessionState.Stopped,
                is DCameraSessionState.Failed -> ScanCameraStoppedState()
            },
        )
    }
}
