package com.medical.doglyad.ai.module.photoview

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.pager.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.geometry.*
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.*
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.medical.doglyad.ai.application.l10n.*
import com.medical.doglyad.ai.ui.*
import kotlinx.coroutines.flow.distinctUntilChanged

internal val LocalPhotoViewViewModel =
    staticCompositionLocalOf<PhotoViewViewModel> {
        error(
            "PhotoViewViewModel is required",
        )
    }

@Composable
fun PhotoViewScreenView(
    viewModel: PhotoViewViewModel,
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val theme = DTheme.current
    val density = LocalDensity.current
    var controlsHeight by remember {
        mutableStateOf(
            0.dp,
        )
    }
    val pager =
        rememberPagerState(
            initialPage =
                (state.currentPage - 1).coerceAtLeast(
                    0,
                ),
            pageCount = { state.photos.size },
        )
    val photos by
        rememberUpdatedState(
            state.photos,
        )
    LaunchedEffect(
        state.selectedPhotoID,
        state.photos,
    ) {
        val index = state.photos.indexOfFirst { it.id == state.selectedPhotoID }
        if (index >= 0 && pager.currentPage != index)
            pager.scrollToPage(
                index,
            )
    }
    LaunchedEffect(
        pager,
    ) {
        snapshotFlow { pager.settledPage }
            .distinctUntilChanged()
            .collect { page ->
                photos
                    .getOrNull(
                        page,
                    )
                    ?.let {
                        viewModel.onPhotoSelected(
                            it.id,
                        )
                    }
            }
    }
    CompositionLocalProvider(
        LocalPhotoViewViewModel provides viewModel,
    ) {
        DScreen(
            title = viewModel.l10n[L10NKey.photoViewTitle],
            subTitle = viewModel.subTitle,
            onTapBack = viewModel::onTapBack,
            trailing = {
                if (viewModel.isDeletionAvailable)
                    DButton(
                        action = viewModel::onTapDelete,
                        image =
                            com.medical.doglyad.ai.ui.R.drawable
                                .delete,
                        style = DButtonStyleType.circle,
                        accessibilityIdentifier =
                            "photoView.delete",
                    )
            },
            content = { toolbarInset, bottomInset ->
                DMaterialScope {
                    Box(
                        Modifier.fillMaxSize(),
                    ) {
                        if (state.photos.isNotEmpty()) {
                            DMaterialSource(
                                Modifier.fillMaxSize(),
                            ) {
                                HorizontalPager(
                                    state = pager,
                                    key = {
                                        state.photos[it].id
                                    },
                                    modifier =
                                        Modifier
                                            .fillMaxSize(),
                                ) { page ->
                                    val photo = state.photos[page]
                                    PhotoViewZoomableImage(
                                        photo.id,
                                        photo.data,
                                        photo.id ==
                                            state
                                                .selectedPhotoID,
                                        PaddingValues(
                                            top =
                                                toolbarInset +
                                                    theme.size
                                                        .s16,
                                            start =
                                                theme.size
                                                    .s16,
                                            end =
                                                theme.size
                                                    .s16,
                                            bottom =
                                                controlsHeight +
                                                    bottomInset +
                                                    theme.size
                                                        .s16,
                                        ),
                                    )
                                }
                            }
                            Box(
                                Modifier.align(
                                        Alignment
                                            .BottomCenter,
                                    )
                                    .padding(
                                        bottom = bottomInset,
                                    )
                                    .padding(
                                        theme.size.s16,
                                    )
                                    .onSizeChanged {
                                        controlsHeight =
                                            with(
                                                density,
                                            ) {
                                                it.height.toDp()
                                            } + theme.size.s16 * 2
                                    },
                            ) {
                                PhotoViewControlsView()
                            }
                        }
                    }
                }
            },
        )
    }
}
