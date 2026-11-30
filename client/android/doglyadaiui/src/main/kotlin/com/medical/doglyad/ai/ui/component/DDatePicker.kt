package com.medical.doglyad.ai.ui

import android.content.res.Configuration
import android.view.ContextThemeWrapper
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.viewinterop.AndroidView
import java.time.LocalDate
import java.util.Locale

@Composable
fun DDatePicker(
    title: String,
    range: ClosedRange<LocalDate>,
    selection: LocalDate,
    onSelectionChanged: (LocalDate) -> Unit,
    locale: Locale = Locale.getDefault(),
    isDisabled: Boolean = false,
    accessibilityElement: DAccessibilityChildBehavior? =
        null,
    accessibilityIdentifier: String? = null,
) {
    val onChanged by
        rememberUpdatedState(
            onSelectionChanged,
        )
    val value =
        selection.coerceIn(
            range,
        )
    key(
        locale,
    ) {
        AndroidView(
            modifier =
                Modifier.fillMaxWidth()
                    .dAccessibility(
                        accessibilityElement,
                        accessibilityIdentifier,
                    ),
            factory = { context ->
                val configuration =
                    Configuration(
                            context.resources.configuration,
                        )
                        .apply {
                            setLocale(
                                locale,
                            )
                        }
                val localized =
                    ContextThemeWrapper(
                        context.createConfigurationContext(
                            configuration,
                        ),
                        android.R.style
                            .Theme_Material_Light_NoActionBar,
                    )
                DDatePickerWheels(
                    localized,
                    locale,
                )
            },
            update = { picker ->
                picker.update(
                    range,
                    value,
                    isDisabled,
                    onChanged,
                )
            },
        )
    }
}
