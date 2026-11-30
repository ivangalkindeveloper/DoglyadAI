package com.medical.doglyad.ai.application.error

import androidx.compose.foundation.layout.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.medical.doglyad.ai.ui.*

@Composable
fun ErrorView(
    title: String,
    buttonTitle: String? = null,
    action: (() -> Unit)? = null,
    isInitializing: Boolean = false,
    description: @Composable () -> Unit,
) {
    val theme = DTheme.current
    DScreen(
        content = { _, bottomInset ->
            Box(
                Modifier.fillMaxSize()
                    .padding(
                        bottom = bottomInset,
                    ),
            ) {
                ErrorInitializationView(
                    title,
                    description,
                )
            }
        },
        bottom =
            if (buttonTitle != null && action != null) {
                {
                    Box(
                        Modifier.padding(
                            theme.size.s16,
                        ),
                    ) {
                        DButton(
                            title = buttonTitle,
                            action = action,
                            isLoading = isInitializing,
                            accessibilityIdentifier =
                                "initialization.retry",
                        )
                    }
                }
            } else null,
        accessibilityIdentifier = "initialization.error",
    )
}
