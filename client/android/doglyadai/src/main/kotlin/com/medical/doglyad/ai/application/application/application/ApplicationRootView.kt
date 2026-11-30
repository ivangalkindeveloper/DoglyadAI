package com.medical.doglyad.ai.application.root

import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.testTagsAsResourceId
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.medical.doglyad.ai.application.error.ErrorRootView
import com.medical.doglyad.ai.ui.DAnimatedContent

@Composable
fun ApplicationRootView(
    viewModel: ApplicationRootViewModel,
    captureSplash: Boolean = false,
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    var waitingForSplashCapture by rememberSaveable {
        mutableStateOf(
            captureSplash,
        )
    }
    LaunchedEffect(
        viewModel,
        waitingForSplashCapture,
    ) {
        if (!waitingForSplashCapture) viewModel.initialize()
    }
    val captureGesture =
        if (waitingForSplashCapture)
            Modifier.semantics { testTagsAsResourceId = true }
                .pointerInput(
                    Unit,
                ) {
                    detectTapGestures { waitingForSplashCapture = false }
                }
        else Modifier
    DAnimatedContent(
        state,
        viewModel.animation,
        modifier = captureGesture,
        contentKey = { it.id },
    ) { snapshot ->
        when (snapshot.id) {
            ApplicationRootViewType.splash -> ApplicationSplashView()
            ApplicationRootViewType.main ->
                MainRootView(
                    (snapshot as ApplicationRootSuccessState)
                        .container,
                )
            ApplicationRootViewType.error -> {
                val failure =
                    when (val current = snapshot) {
                        is ApplicationRootErrorState -> current
                        is ApplicationRootLoadingState -> current.previousFailure
                        else -> null
                    }
                if (failure != null)
                    ErrorRootView(
                        failure.error,
                        viewModel.analytics,
                        snapshot
                            is ApplicationRootLoadingState,
                        viewModel::retryInitialization,
                    )
            }
        }
    }
}
