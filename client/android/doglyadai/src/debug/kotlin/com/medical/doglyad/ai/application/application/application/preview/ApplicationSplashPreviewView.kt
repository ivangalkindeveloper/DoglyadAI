package com.medical.doglyad.ai.application.root

import androidx.compose.runtime.*
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import com.medical.doglyad.ai.application.error.ErrorRootView
import com.medical.doglyad.ai.ui.DThemeWrapperModifier

@Composable
fun ApplicationSplashPreviewView(
    error: Throwable,
    isRetrying: Boolean = false,
) {
    val context = LocalContext.current
    val configuration = LocalConfiguration.current
    val localizedContext =
        remember(
            context,
            configuration,
        ) {
            context.createConfigurationContext(
                android.content.res
                    .Configuration(
                        configuration,
                    )
                    .apply {
                        setLocale(
                            java.util.Locale.forLanguageTag(
                                "ru",
                            ),
                        )
                    },
            )
        }
    CompositionLocalProvider(
        LocalContext provides localizedContext,
        LocalConfiguration provides
            localizedContext.resources.configuration,
    ) {
        DThemeWrapperModifier {
            ErrorRootView(
                error,
                null,
                isRetrying,
                {},
            )
        }
    }
}
