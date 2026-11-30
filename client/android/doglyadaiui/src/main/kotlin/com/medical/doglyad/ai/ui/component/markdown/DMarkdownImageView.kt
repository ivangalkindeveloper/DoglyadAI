package com.medical.doglyad.ai.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.platform.testTag
import coil3.ImageLoader
import coil3.compose.SubcomposeAsyncImage

@Composable
internal fun DMarkdownImageView(
    image: DMarkdownInlineRun.Image,
) {
    val context = LocalContext.current
    val uriHandler = LocalUriHandler.current

    val loader =
        remember(
            context,
        ) {
            ImageLoader.Builder(
                    context,
                )
                .diskCache(
                    null,
                )
                .build()
        }
    DisposableEffect(
        loader,
    ) {
        onDispose { loader.shutdown() }
    }
    SubcomposeAsyncImage(
        model = image.source,
        imageLoader = loader,
        contentDescription = null,
        contentScale = ContentScale.Fit,
        modifier =
            Modifier.fillMaxWidth()
                .testTag(
                    "markdown.image",
                )
                .then(
                    if (image.link == null) Modifier
                    else
                        Modifier.clickable {
                            uriHandler.openUri(
                                image.link,
                            )
                        },
                ),
        loading = {
            if (image.alternative.isNotEmpty())
                DText(
                    image.alternative,
                )
        },
        error = {
            if (image.alternative.isNotEmpty())
                DText(
                    image.alternative,
                )
        },
    )
}
