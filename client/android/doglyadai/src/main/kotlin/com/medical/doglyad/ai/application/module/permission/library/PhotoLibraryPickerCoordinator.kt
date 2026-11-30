package com.medical.doglyad.ai.module.photolibrarypicker

import android.graphics.Bitmap
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.*

class PhotoLibraryPickerCoordinator
constructor(
    private val loadImage: suspend (Uri) -> Bitmap,
    private val onComplete: (List<Bitmap>, Boolean) -> Unit,
) : ViewModel() {
    private var loadingTask: Job? = null

    fun loadSelection(
        providers: List<Uri>,
    ) {
        if (loadingTask != null) return
        val task =
            viewModelScope.launch(
                start = CoroutineStart.LAZY,
            ) {
                val images = mutableListOf<Bitmap>()
                try {
                    for (provider in providers) {
                        ensureActive()
                        try {
                            images +=
                                loadImage(
                                    provider,
                                )
                        } catch (
                        error: CancellationException,
                        ) {
                            throw error
                        } catch (
                        _: Exception,
                        ) {}
                    }
                    ensureActive()
                    val result = images.toList()
                    images.clear()
                    onComplete(
                        result,
                        result.size != providers.size,
                    )
                } finally {
                    images.forEach(
                        Bitmap::recycle,
                    )
                    if (loadingTask === currentCoroutineContext()[Job]) loadingTask = null
                }
            }
        loadingTask = task
        task.start()
    }
}
