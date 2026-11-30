package com.medical.doglyad.ai.application.root

import androidx.lifecycle.viewModelScope
import com.medical.doglyad.ai.application.viewmodel.DStateViewModel
import com.medical.doglyad.ai.core.DependencyContainer
import kotlinx.coroutines.*

class MainRootViewModel
constructor(
    private val container: DependencyContainer,
) :
    DStateViewModel<MainRootStateInterface>(
        MainRootDefaultState(),
    ) {
    private var isReviewRequestChecked = false

    fun onAppear(
        requestReview: suspend () -> Unit,
    ) {
        if (isReviewRequestChecked) return
        isReviewRequestChecked = true
        viewModelScope.launch {
            requestReviewIfEligible(
                requestReview,
            )
        }
    }

    private suspend fun requestReviewIfEligible(
        requestReview: suspend () -> Unit,
    ) {
        try {
            val reportsCount = container.ultrasoundReportRepository.getReportsCount()
            currentCoroutineContext().ensureActive()
            if (reportsCount <= 0) return
            delay(
                2000,
            )
            requestReview()
        } catch (
        error: CancellationException,
        ) {
            throw error
        } catch (
        _: Exception,
        ) {}
    }
}
