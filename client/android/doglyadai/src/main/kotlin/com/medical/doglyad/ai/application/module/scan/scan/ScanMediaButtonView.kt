package com.medical.doglyad.ai.module.scan

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.*
import com.medical.doglyad.ai.application.l10n.*
import com.medical.doglyad.ai.domain.*
import com.medical.doglyad.ai.ui.*
import com.medical.doglyad.ai.ui.R

@Composable
fun ScanMediaButtonView(
    isCompact: Boolean = false,
    action: () -> Unit,
    isDisabled: Boolean = false,
) {
    val theme = DTheme.current
    val l10n = LocalL10N.current
    Box(
        Modifier.then(
            if (isCompact)
                Modifier.padding(
                        top = theme.size.s8,
                    )
                    .size(
                        theme.size.s64,
                    )
            else
                Modifier.fillMaxWidth()
                    .height(
                        theme.size.s64 + theme.size.s8,
                    ),
        ),
    ) {
        DTextButton(
            action,
            content = {
                Box(
                    Modifier.fillMaxSize(),
                ) {
                    DCardBackground(
                        theme.size.cardCornerRadius,
                        if (isDisabled) theme.color.grayscaleInput
                        else theme.color.grayscaleBackground,
                        borderColor =
                            theme.color.primaryDefault,
                        lineWidth = theme.size.s1,
                        dash =
                            listOf(
                                theme.size.s8,
                                theme.size.s4,
                            ),
                        modifier = Modifier.matchParentSize(),
                    )
                    Row(
                        Modifier.fillMaxSize()
                            .padding(
                                if (isCompact) 0.dp
                                else theme.size.s16,
                            ),
                        horizontalArrangement =
                            Arrangement.Center,
                        verticalAlignment =
                            Alignment.CenterVertically,
                    ) {
                        DIcon(
                            R.drawable.import_icon,
                            theme.color.primaryDefault,
                            theme.size.s24,
                        )
                        if (!isCompact) {
                            Spacer(
                                Modifier.width(
                                    theme.size.s8,
                                ),
                            )
                            DText(
                                l10n[
                                    L10NKey
                                        .scanImportButton],
                                theme.typography.linkSmall,
                                theme.color.primaryDefault,
                                alignment = TextAlign.Center,
                            )
                        }
                    }
                }
            },
            isDisabled = isDisabled,
            accessibilityIdentifier = "scan.importMedia",
        )
    }
}
