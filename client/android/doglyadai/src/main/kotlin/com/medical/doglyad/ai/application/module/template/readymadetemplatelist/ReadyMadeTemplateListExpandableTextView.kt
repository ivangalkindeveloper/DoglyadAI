package com.medical.doglyad.ai.module.readymadetemplatelist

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
fun ReadyMadeTemplateListExpandableTextView(
    text: String,
    backgroundColor: androidx.compose.ui.graphics.Color,
    collapsedLineLimit: Int = 3,
    onTapContent: (() -> Unit)? = null,
) {
    val theme = DTheme.current
    ExpandableContentView(
        text,
        backgroundColor,
        collapsedLineLimit,
        onTapContent = onTapContent,
        content = {
            DText(
                text,
                theme.typography.textMedium.copy(
                    lineHeight = 22.4.sp,
                ),
                theme.color.grayscaleHeader,
            )
        },
    )
}
