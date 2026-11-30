package com.medical.doglyad.ai.application.root

import androidx.lifecycle.viewModelScope
import com.medical.doglyad.ai.application.analytics.AnalyticsManager
import com.medical.doglyad.ai.application.viewmodel.DStateViewModel
import com.medical.doglyad.ai.core.initialization.*
import io.ivangalkindeveloper.dependencyinitializer.*
import kotlinx.coroutines.*

class ApplicationRootViewModel
constructor(
    private val createProcess: () -> InitializationProcess,
    private val stepSets: List<StepSet<InitializationProcess>> =
        listOf(
            InitializationProcess.stepsTier1,
            InitializationProcess.stepsTier2(),
            InitializationProcess.stepsTier3,
            InitializationProcess.stepsTier4,
            InitializationProcess.stepsTier5,
            InitializationProcess.stepsTier6,
        ),
) :
    DStateViewModel<ApplicationRootStateInterface>(
        ApplicationRootInitialState(),
    ) {
    private var task: Job? = null
    var analytics: AnalyticsManager? = null
        private set

    fun initialize() {
        if (
            task?.isActive == true ||
                state.value is ApplicationRootLoadingState ||
                state.value is ApplicationRootSuccessState
        )
            return
        val previousFailure = state.value as? ApplicationRootErrorState
        emit(
            ApplicationRootLoadingState(
                previousFailure,
            ),
        )
        task =
            viewModelScope.launch {
                var process: InitializationProcess? = null
                var resultState: ApplicationRootStateInterface? = null
                try {
                    process = createProcess()
                    val attempt = process
                    DependencyInitializer(
                            createProcess = { attempt },
                            stepSets = stepSets,
                            onSuccess = { result, _ ->
                                analytics = result.container.analytics
                                resultState =
                                    ApplicationRootSuccessState(
                                        result.container,
                                    )
                            },
                            onError = { error, failedProcess, step, _ ->
                                InitializationLogger
                                    .logFailure(
                                        step.title,
                                        error,
                                    )
                                analytics = failedProcess.analytics
                                resultState =
                                    ApplicationRootErrorState(
                                        error,
                                    )
                            },
                        )
                        .run()
                } catch (
                cancelled: CancellationException,
                ) {
                    throw cancelled
                } catch (
                error: Exception,
                ) {

                    InitializationLogger.logFailure(
                        null,
                        error,
                    )
                    analytics = process?.analytics
                    resultState =
                        ApplicationRootErrorState(
                            error,
                        )
                } finally {
                    if (
                        !currentCoroutineContext().isActive ||
                            resultState !is ApplicationRootSuccessState
                    )
                        process?.connectionManager?.stop()
                    task = null
                }
                resultState?.let {
                    emit(
                        it,
                    )
                }
            }
    }

    fun retryInitialization() {
        initialize()
    }

    override fun onCleared() {
        task?.cancel()
        (state.value as? ApplicationRootSuccessState)?.container?.connectionManager?.stop()
        super.onCleared()
    }
}
