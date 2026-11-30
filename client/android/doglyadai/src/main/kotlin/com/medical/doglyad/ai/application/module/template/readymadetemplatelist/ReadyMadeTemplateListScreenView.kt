package com.medical.doglyad.ai.module.readymadetemplatelist

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.input.*
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.*
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.medical.doglyad.ai.application.l10n.*
import com.medical.doglyad.ai.application.view.*
import com.medical.doglyad.ai.domain.*
import com.medical.doglyad.ai.ui.*

internal val LocalReadyMadeTemplateListViewModel =
    staticCompositionLocalOf<ReadyMadeTemplateListViewModel> {
        error(
            "ReadyMadeTemplateList owner is required",
        )
    }

@Composable
fun ReadyMadeTemplateListScreenView(
    viewModel: ReadyMadeTemplateListViewModel,
) {
    val theme = DTheme.current
    val state by viewModel.state.collectAsStateWithLifecycle()
    val focusManager = LocalFocusManager.current
    val focus = remember {
        mutableStateOf<ReadyMadeTemplateListFocus?>(
            null,
        )
    }
    LaunchedEffect(
        viewModel.focus,
    ) {
        focus.value = viewModel.focus
        if (viewModel.focus == null) focusManager.clearFocus()
    }
    LaunchedEffect(
        focus.value,
    ) {
        viewModel.onFocusChanged(
            focus.value,
        )
    }
    CompositionLocalProvider(
        LocalReadyMadeTemplateListViewModel provides
            viewModel,
        LocalL10N provides viewModel.l10n,
    ) {
        DScreen(
            title =
                viewModel.l10n[
                        L10NKey.readyMadeTemplateListTitle],
            onTapBack = viewModel::onTapBack,
            onTapBody = viewModel::unfocus,
            toolbarContent = {
                ReadyMadeTemplateListSearchView(
                    focus,
                )
            },
            content = { toolbarInset, bottomInset ->
                val padding =
                    PaddingValues(
                        top = toolbarInset + theme.size.s16,
                        bottom =
                            bottomInset + theme.size.s16,
                        start = theme.size.s16,
                        end = theme.size.s16,
                    )
                DAnimatedContent(
                    state,
                    viewModel.animation,
                    modifier = Modifier.fillMaxSize(),
                    contentKey = { it::class },
                ) { snapshot ->
                    when (val current = snapshot) {
                        is ReadyMadeTemplateListLoadingState ->
                            DScrollVStack(
                                spacing = theme.size.s4,
                                padding = padding,
                                content = {
                                    repeat(
                                        5,
                                    ) {
                                        ReadyMadeTemplateListLoadingCardView()
                                    }
                                },
                            )
                        is ReadyMadeTemplateListErrorState ->
                            Box(
                                Modifier.fillMaxSize()
                                    .padding(
                                        padding,
                                    ),
                                contentAlignment =
                                    Alignment.Center,
                            ) {
                                ErrorBodyView(
                                    viewModel.l10n[
                                            L10NKey
                                                .readyMadeTemplateListErrorDescription],
                                )
                            }
                        is ReadyMadeTemplateListSuccessState ->
                            if (current.templates.isEmpty()) {
                                Box(
                                    Modifier.fillMaxSize()
                                        .padding(
                                            padding,
                                        ),
                                    contentAlignment =
                                        Alignment.Center,
                                ) {
                                    EmptyTemplatesBodyView(
                                        viewModel
                                            .emptyDescription,
                                    )
                                }
                            } else
                                DScrollVStack(
                                    spacing = theme.size.s4,
                                    padding =
                                        PaddingValues(
                                            top =
                                                toolbarInset +
                                                    theme.size
                                                        .s16,
                                            bottom =
                                                bottomInset +
                                                    theme.size
                                                        .s32,
                                            start =
                                                theme.size
                                                    .s16,
                                            end =
                                                theme.size
                                                    .s16,
                                        ),
                                    content = {
                                        if (
                                            viewModel
                                                .filteredTemplates(
                                                    current
                                                        .templates,
                                                )
                                                .isEmpty()
                                        )
                                            DText(
                                                viewModel
                                                    .emptyDescription,
                                                theme.typography
                                                    .textSmall,
                                                theme.color
                                                    .grayscalePlacehold,
                                                alignment =
                                                    TextAlign
                                                        .Center,
                                                modifier =
                                                    Modifier.fillMaxWidth()
                                                        .padding(
                                                            theme.size
                                                                .s16,
                                                        ),
                                            )
                                        else
                                            viewModel
                                                .filteredTemplates(
                                                    current
                                                        .templates,
                                                )
                                                .forEach { template ->
                                                    key(
                                                        template
                                                            .id,
                                                    ) {
                                                        ReadyMadeTemplateListItemCardView(
                                                            template,
                                                            viewModel
                                                                .examinationTypeTitle(
                                                                    template,
                                                                ),
                                                            {
                                                                viewModel
                                                                    .onTapTemplate(
                                                                        template,
                                                                    )
                                                            },
                                                        )
                                                    }
                                                }
                                    },
                                )
                    }
                }
            },
            bottom = { ReadyMadeTemplateListBottomView() },
            keyboardToolbar = {
                if (focus.value != null)
                    DToolbar(
                        onTapDone = viewModel::unfocus,
                    )
            },
            accessibilityIdentifier = "readyMade.screen",
        )
    }
}
