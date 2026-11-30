package com.medical.doglyad.ai.module.templatelist

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.text.input.*
import androidx.compose.ui.unit.*
import com.medical.doglyad.ai.application.l10n.*
import com.medical.doglyad.ai.application.view.*
import com.medical.doglyad.ai.domain.*
import com.medical.doglyad.ai.ui.*

@Composable
fun TemplateListEmptyView() {
    Box(
        Modifier.padding(
            top = DTheme.current.size.screenHeight / 6,
        ),
    ) {
        EmptyTemplatesBodyView(
            LocalL10N.current[
                    L10NKey.templateListEmptyDescription],
        )
    }
}
