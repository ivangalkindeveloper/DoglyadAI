package com.medical.doglyad.ai.module.onboarding

import androidx.compose.foundation.layout.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.medical.doglyad.ai.ui.*

internal val LocalOnBoardingViewModel =
    staticCompositionLocalOf<OnBoardingViewModel> {
        error(
            "OnBoardingScreenView must supply its view model",
        )
    }

@Composable
fun OnBoardingScreenView(
    viewModel: OnBoardingViewModel,
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val theme = DTheme.current
    val (isDisabled, isProcessing) =
        when (val current = state) {
            is OnBoardingLegalState -> !current.isLegalAccepted to false
            is OnBoardingLoadingState -> false to true
            else -> false to false
        }
    CompositionLocalProvider(
        LocalOnBoardingViewModel provides viewModel,
    ) {
        DScreen(
            content = { _, bottomHeight ->
                Column(
                    Modifier.fillMaxSize()
                        .statusBarsPadding()
                        .padding(
                            theme.size.s16,
                        )
                        .padding(
                            bottom = bottomHeight,
                        ),
                ) {
                    DPageIndicator(
                        5,
                        state.index,
                    )
                    Spacer(
                        Modifier.height(
                            theme.size.s16,
                        ),
                    )
                    DAnimatedContent(
                        state,
                        viewModel.animation,
                        contentKey = { it.index },
                    ) { snapshot ->
                        OnBoardingCurrentPageView(
                            snapshot,
                        )
                    }
                }
            },
            bottom = {
                Row(
                    Modifier.fillMaxWidth()
                        .padding(
                            theme.size.s16,
                        ),
                    horizontalArrangement =
                        Arrangement.spacedBy(
                            theme.size.s8,
                        ),
                ) {
                    OnBoardingBackButtonView()
                    Box(
                        Modifier.weight(
                            1f,
                        ),
                    ) {
                        DButton(
                            title =
                                viewModel.l10n[
                                        state
                                            .primaryButtonTitleKey],
                            action =
                                viewModel::onPressedNext,
                            isLoading = isProcessing,
                            isDisabled = isDisabled,
                            accessibilityIdentifier =
                                "onboarding.primary",
                        )
                    }
                }
            },
            accessibilityIdentifier = "onboarding.screen",
        )
    }
}
