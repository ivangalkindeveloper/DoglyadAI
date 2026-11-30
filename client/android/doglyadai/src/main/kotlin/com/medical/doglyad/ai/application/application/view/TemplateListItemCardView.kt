package com.medical.doglyad.ai.application.view

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.unit.*
import com.medical.doglyad.ai.application.l10n.*
import com.medical.doglyad.ai.domain.*
import com.medical.doglyad.ai.ui.*
import com.medical.doglyad.ai.ui.R

@Composable
fun TemplateListItemCardView(
    template: UltrasoundExaminationTemplate,
    action: () -> Unit,
    isSelected: Boolean = false,
) {
    val theme = DTheme.current
    DCard(
        action,
        content = {
            Column(
                Modifier.fillMaxWidth(),
                verticalArrangement =
                    Arrangement.spacedBy(
                        theme.size.s4,
                    ),
            ) {
                Row(
                    verticalAlignment = Alignment.Top,
                ) {
                    DText(
                        template.ultrasoundExaminationType
                            .title,
                        theme.typography.linkSmall,
                        modifier =
                            Modifier.weight(
                                1f,
                            ),
                    )
                    if (isSelected) {
                        Spacer(
                            Modifier.width(
                                theme.size.s16,
                            ),
                        )
                        DIcon(
                            R.drawable.check,
                            theme.color.successDefault,
                        )
                    }
                }
                DText(
                    template.name,
                    theme.typography.textSmall,
                    theme.color.grayscalePlacehold,
                )
                DText(
                    template.content,
                    theme.typography.textXSmall,
                    theme.color.grayscalePlacehold,
                    maxLines = 4,
                )
            }
        },
        isSelected = isSelected,
    )
}
