package com.medical.doglyad.ai.module.templatelist

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.text.input.*
import androidx.compose.ui.unit.*
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.medical.doglyad.ai.application.l10n.*
import com.medical.doglyad.ai.application.view.*
import com.medical.doglyad.ai.domain.*
import com.medical.doglyad.ai.ui.*

internal val LocalTemplateListViewModel =
    staticCompositionLocalOf<TemplateListViewModel> {
        error(
            "TemplateList owner is required",
        )
    }

@Composable
fun TemplateListScreenView(
    viewModel: TemplateListViewModel,
) {
    val theme = DTheme.current
    val state by viewModel.state.collectAsStateWithLifecycle()
    CompositionLocalProvider(
        LocalTemplateListViewModel provides viewModel,
        LocalL10N provides viewModel.l10n,
    ) {
        DScreen(
            title =
                viewModel.l10n[L10NKey.templateListTitle],
            onTapBack = viewModel::onTapBack,
            content = { toolbarInset, bottomInset ->
                val padding =
                    PaddingValues(
                        top = toolbarInset + theme.size.s8,
                        bottom =
                            bottomInset + theme.size.s16,
                        start = theme.size.s16,
                        end = theme.size.s16,
                    )
                when (val current = state) {
                    is TemplateListInitialState -> Unit
                    is TemplateListEmptyState ->
                        DScrollVStack(
                            spacing = theme.size.s4,
                            padding = padding,
                            content = {
                                TemplateListEmptyView()
                            },
                        )
                    is TemplateListContentState ->
                        DScrollVStack(
                            spacing = theme.size.s4,
                            padding = padding,
                            content = {
                                current.templates.forEach { template ->
                                    key(
                                        template.id,
                                    ) {
                                        TemplateListItemCardView(
                                            template,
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
                    is TemplateListErrorState ->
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
                                            .errorUnknownDescription],
                            )
                        }
                }
            },
            bottom = { TemplateListBottomView() },
            accessibilityIdentifier = "templateList.screen",
        )
    }
}
