package com.medical.doglyad.ai.module.onboarding

import androidx.compose.runtime.*
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.medical.doglyad.ai.ui.*
import com.medical.doglyad.ai.ui.R

@Composable
fun OnBoardingBackButtonView() {
    val viewModel = LocalOnBoardingViewModel.current
    val state by viewModel.state.collectAsStateWithLifecycle()
    val isVisible =
        when (state) {
            is OnBoardingInitialState -> false
            else -> true
        }
    DAnimatedVisibility(
        isVisible,
        viewModel.animation,
        DTransition.scale,
    ) {
        DButton(
            action = viewModel::onPressedBack,
            image = R.drawable.back,
            style = DButtonStyleType.circle,
            accessibilityIdentifier = "onboarding.back",
        )
    }
}
