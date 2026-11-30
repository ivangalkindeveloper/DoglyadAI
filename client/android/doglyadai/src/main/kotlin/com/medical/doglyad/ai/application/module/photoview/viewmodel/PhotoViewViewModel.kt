package com.medical.doglyad.ai.module.photoview

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.lifecycle.viewModelScope
import com.medical.doglyad.ai.application.analytics.*
import com.medical.doglyad.ai.application.l10n.L10NKey
import com.medical.doglyad.ai.application.router.*
import com.medical.doglyad.ai.application.router.DRouter
import com.medical.doglyad.ai.application.viewmodel.DModuleViewModel
import com.medical.doglyad.ai.core.DependencyContainer
import com.medical.doglyad.ai.domain.*
import com.medical.doglyad.ai.ui.DMessager
import com.medical.doglyad.ai.utility.extension.showUnknownError
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.*

class PhotoViewViewModel
constructor(
    container: DependencyContainer,
    private val messager: DMessager,
    router: DRouter,
    getSubscriptionStatus: () -> SubscriptionStatus?,
    observeSubscriptionStatus:
        () -> kotlinx.coroutines.flow.Flow<
                SubscriptionStatus?
            >,
    onSubscriptionStatusUpdated:
        (SubscriptionStatus?) -> Unit,
    getSettingsAI: () -> SettingsAI,
    onRefreshSubscriptionStatus: suspend () -> Unit,
    private val arguments: PhotoViewArguments,
) :
    DModuleViewModel<PhotoViewStateInterface>(
        arguments.getPhotos().let { initialPhotos ->
            PhotoViewInitialState(
                initialPhotos,
                arguments.getPhotoRemarks(),
                initialPhotos.firstOrNull { it.id == arguments.initialPhotoID }?.id
                    ?: initialPhotos.firstOrNull()?.id
                    ?: arguments.initialPhotoID,
                container.initialUserSettings
                    .isRemarksVisible,
            )
        },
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
            AnalyticsRouteDestination.Screen(
                AnalyticsScreen.photoView,
            ),
    ) {
    private var photoObservation: Job? = null
    private var remarksReadTask: Job? = null

    val isDeletionAvailable: Boolean
        get() = arguments.onDelete != null

    val subTitle: String?
        get() = arguments.subTitle

    override fun onInit() = observeCurrentPhotos()

    override fun onReappear() {
        if (photoObservation == null && remarksReadTask == null && operationTask == null)
            observeCurrentPhotos()
    }

    override fun onDisappear() {
        super.onDisappear()
        remarksReadTask?.cancel()
        remarksReadTask = null
        photoObservation?.cancel()
        photoObservation = null
    }

    fun onTapBack() {
        if (router.state.value.screenEntries.isEmpty()) return
        cancelOperationTask()
        remarksReadTask?.cancel()
        remarksReadTask = null
        photoObservation?.cancel()
        photoObservation = null
        coordinator.pop()
    }

    fun onPhotoSelected(
        photoID: String,
    ) {
        if (state.value.photos.any { it.id == photoID })
            emit(
                state.value.copyWith(
                    selectedPhotoID = photoID,
                ),
            )
    }

    fun onTapDelete() {
        val onDelete = arguments.onDelete ?: return
        val photo =
            arguments.getPhotos().firstOrNull { it.id == state.value.selectedPhotoID } ?: return
        onDelete(
            photo,
        )
        synchronizePhotos(
            arguments.getPhotos(),
        )
    }

    fun setRemarksVisibility(
        isVisible: Boolean,
    ) {
        remarksReadTask?.cancel()
        remarksReadTask = null
        performLocalOperation(
            execute = {
                container.userSettingsRepository
                    .setIsRemarksVisible(
                        isVisible,
                    )
            },
            onSuccess = {
                emit(
                    state.value.copyWith(
                        isRemarksVisible = isVisible,
                    ),
                )
            },
            onFailure = {
                messager.showUnknownError(
                    l10n,
                )
            },
        )
    }

    fun onTapRemark(
        point: UltrasoundExaminationPhotoRemarkPoint,
    ) {
        coordinator.sheet(
            SheetType.photoRemark,
            com.medical.doglyad.ai.module.photoremark
                .PhotoRemarkArguments(
                    point.title,
                    point.description,
                ),
        )
    }

    fun remarkPoints(
        photoId: String,
    ): List<UltrasoundExaminationPhotoRemarkPoint> =
        state.value.photoRemarks.firstOrNull { it.photoId == photoId }?.points.orEmpty()

    fun synchronizePhotos(
        updated: List<UltrasoundExaminationScanPhoto>,
        photoRemarks: List<UltrasoundExaminationPhotoRemarks>? =
            null,
    ) {
        val current = state.value
        val isCleared = current.photos.isNotEmpty() && updated.isEmpty()
        val oldIndex =
            (current.currentPage - 1).coerceAtLeast(
                0,
            )
        val selected =
            if (updated.isEmpty() || updated.any { it.id == current.selectedPhotoID })
                current.selectedPhotoID
            else
                updated[
                        oldIndex.coerceAtMost(
                            updated.lastIndex,
                        )]
                    .id
        emit(
            current.copyWith(
                photos = updated,
                photoRemarks =
                    photoRemarks ?: current.photoRemarks,
                selectedPhotoID = selected,
            ),
        )
        if (isCleared) onTapBack()
    }

    fun fittedImageSize(
        image: Size,
        contentInsets: androidx.compose.ui.geometry.Rect,
        viewport: Size,
    ): Size {
        if (image.width <= 0f || image.height <= 0f) return Size.Zero
        val availableWidth =
            (viewport.width - contentInsets.left - contentInsets.right)
                .coerceAtLeast(
                    0f,
                )
        val availableHeight =
            (viewport.height - contentInsets.top - contentInsets.bottom)
                .coerceAtLeast(
                    0f,
                )
        val scale =
            minOf(
                availableWidth / image.width,
                availableHeight / image.height,
            )
        return Size(
            image.width * scale,
            image.height * scale,
        )
    }

    fun transformed(
        transform: PhotoViewImageTransform,
        zoom: Float,
        pan: Offset,
        centroid: Offset,
        imageSize: Size,
        viewport: Size,
        center: Offset,
    ): PhotoViewImageTransform {
        val zoomed =
            transform.zoomed(
                transform.scale * zoom,
                centroid,
                center,
            )
        return zoomed
            .copy(
                offset = zoomed.offset + pan,
            )
            .constrained(
                imageSize,
                viewport,
                center,
            )
    }

    fun onDoubleTapPhoto(
        transform: PhotoViewImageTransform,
        location: Offset,
        imageSize: Size,
        viewport: Size,
        center: Offset,
    ): PhotoViewImageTransform =
        if (transform.scale > 1f) PhotoViewImageTransform()
        else
            transform
                .zoomed(
                    2.5f,
                    location,
                    center,
                )
                .constrained(
                    imageSize,
                    viewport,
                    center,
                )

    private fun observeCurrentPhotos() {
        val photos = arguments.getPhotos()
        if (photos.isEmpty()) {
            emit(
                state.value.copyWith(
                    photos = emptyList(),
                    photoRemarks = emptyList(),
                ),
            )
            onTapBack()
            return
        }
        synchronizePhotos(
            photos,
            arguments.getPhotoRemarks(),
        )
        photoObservation?.cancel()
        photoObservation =
            arguments.observePhotoChanges?.let { observe ->
                viewModelScope.launch {
                    observe().collect { (photos, remarks) ->
                        ensureActive()
                        synchronizePhotos(
                            photos,
                            remarks,
                        )
                    }
                }
            }
        remarksReadTask?.cancel()
        remarksReadTask =
            viewModelScope.launch {
                try {
                    val isVisible = container.userSettingsRepository.getIsRemarksVisible()
                    if (isActive)
                        emit(
                            state.value.copyWith(
                                isRemarksVisible = isVisible,
                            ),
                        )
                } catch (
                error: CancellationException,
                ) {
                    throw error
                } catch (
                _: Exception,
                ) {
                    if (isActive)
                        messager.showUnknownError(
                            l10n,
                        )
                }
            }
    }
}
