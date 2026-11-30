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
fun ReadyMadeTemplateListBottomView() {
    val viewModel = LocalReadyMadeTemplateListViewModel.current
    val state by viewModel.state.collectAsStateWithLifecycle()
    when (state) {
        is ReadyMadeTemplateListErrorState ->
            Box(
                Modifier.padding(
                    DTheme.current.size.s16,
                ),
            ) {
                DButton(
                    title =
                        viewModel.l10n[L10NKey.buttonUpdate],
                    action = viewModel::onTapRetry,
                    accessibilityIdentifier =
                        "readyMade.retry",
                )
            }
        else -> Unit
    }
}
