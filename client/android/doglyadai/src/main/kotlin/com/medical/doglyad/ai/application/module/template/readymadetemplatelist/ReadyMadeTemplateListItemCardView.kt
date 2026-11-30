package com.medical.doglyad.ai.module.readymadetemplatelist

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.input.*
import androidx.compose.ui.unit.*
import com.medical.doglyad.ai.application.l10n.*
import com.medical.doglyad.ai.application.view.*
import com.medical.doglyad.ai.domain.*
import com.medical.doglyad.ai.ui.*

@Composable
fun ReadyMadeTemplateListItemCardView(
    template: UltrasoundExaminationReadyMadeTemplate,
    examinationTypeTitle: String,
    action: () -> Unit,
) {
    val theme = DTheme.current
    Column(
        Modifier.fillMaxWidth()
            .clip(
                RoundedCornerShape(
                    theme.size.cardCornerRadius,
                ),
            )
            .background(
                theme.color.grayscaleBackground,
            )
            .padding(
                theme.size.s16,
            ),
        verticalArrangement =
            Arrangement.spacedBy(
                theme.size.s8,
            ),
    ) {
        DTextButton(
            action,
            content = {
                Column(
                    Modifier.fillMaxWidth(),
                    verticalArrangement =
                        Arrangement.spacedBy(
                            theme.size.s4,
                        ),
                ) {
                    DText(
                        examinationTypeTitle,
                        theme.typography.linkSmall,
                    )
                    DText(
                        template.title,
                        theme.typography.linkSmall,
                        theme.color.grayscalePlacehold,
                    )
                }
            },
        )
        ReadyMadeTemplateListExpandableTextView(
            template.content,
            theme.color.grayscaleBackground,
            8,
            action,
        )
    }
}
