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

@Composable
fun TemplateListBottomView() {
    val viewModel = LocalTemplateListViewModel.current
    val state by viewModel.state.collectAsStateWithLifecycle()
    val (title, action) =
        when (state) {
            is TemplateListErrorState -> L10NKey.buttonUpdate to viewModel::onTapRetry
            else -> L10NKey.templateListAddButton to viewModel::onTapAdd
        }
    Box(
        Modifier.padding(
            DTheme.current.size.s16,
        ),
    ) {
        DButton(
            title = viewModel.l10n[title],
            action = action,
            accessibilityIdentifier = "templateList.action",
        )
    }
}
