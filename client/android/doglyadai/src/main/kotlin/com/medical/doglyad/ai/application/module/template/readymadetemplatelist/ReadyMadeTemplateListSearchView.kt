package com.medical.doglyad.ai.module.readymadetemplatelist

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

@Composable
fun ReadyMadeTemplateListSearchView(
    focus: MutableState<ReadyMadeTemplateListFocus?>,
) {
    val viewModel = LocalReadyMadeTemplateListViewModel.current
    val theme = DTheme.current
    val state by viewModel.state.collectAsStateWithLifecycle()
    when (state) {
        is ReadyMadeTemplateListSuccessState ->
            Box(
                Modifier.padding(
                    top = theme.size.s8,
                    start = theme.size.s16,
                    end = theme.size.s16,
                ),
            ) {
                DTextField(
                    controller =
                        viewModel.searchTextController,
                    title =
                        viewModel.l10n[
                                L10NKey
                                    .readyMadeTemplateListSearchLabel],
                    placeholder =
                        viewModel.l10n[
                                L10NKey
                                    .readyMadeTemplateListSearchPlaceholder],
                    focus =
                        DTextFieldFocus(
                            ReadyMadeTemplateListFocus
                                .search,
                            focus,
                        ),
                    mode =
                        DTextFieldSingleLineMode(
                            ImeAction.Done,
                        ),
                    autocapitalization =
                        KeyboardCapitalization.None,
                    onSubmit = viewModel::unfocus,
                    accessibilityIdentifier =
                        "readyMade.search",
                )
            }
        else -> Unit
    }
}
