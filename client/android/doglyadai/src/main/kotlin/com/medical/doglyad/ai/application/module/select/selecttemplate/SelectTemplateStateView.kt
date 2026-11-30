package com.medical.doglyad.ai.module.selecttemplate

import androidx.compose.runtime.*
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.medical.doglyad.ai.application.view.TemplateListItemCardView

@Composable
fun SelectTemplateStateView() {
    val viewModel = LocalSelectTemplateViewModel.current
    val state by viewModel.state.collectAsStateWithLifecycle()
    state.templates.forEach { template ->
        key(
            template.id,
        ) {
            TemplateListItemCardView(
                template,
                {
                    viewModel.onTemplateTap(
                        template,
                    )
                },
                state.currentTemplateID == template.id,
            )
        }
    }
}
