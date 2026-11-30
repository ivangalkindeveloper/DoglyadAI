package com.medical.doglyad.ai.application.root

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import com.medical.doglyad.ai.ui.*

@Composable
fun ApplicationSplashView() {
    DAssetImage(
        com.medical.doglyad.ai.ui.R.drawable.splash,
        contentMode = ContentScale.Crop,
        modifier = Modifier.fillMaxSize(),
        accessibilityIdentifier = "application.splash",
    )
}
