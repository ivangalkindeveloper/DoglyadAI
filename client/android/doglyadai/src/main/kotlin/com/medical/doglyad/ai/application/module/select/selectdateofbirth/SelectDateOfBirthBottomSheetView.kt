package com.medical.doglyad.ai.module.selectdateofbirth

import androidx.compose.foundation.layout.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.medical.doglyad.ai.application.l10n.*
import com.medical.doglyad.ai.ui.*

internal val LocalSelectDateOfBirthViewModel =
    staticCompositionLocalOf<SelectDateOfBirthViewModel> {
        error(
            "SelectDateOfBirthBottomSheetView provides its model",
        )
    }

@Composable
fun SelectDateOfBirthBottomSheetView(
    viewModel: SelectDateOfBirthViewModel,
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val theme = DTheme.current
    CompositionLocalProvider(
        LocalSelectDateOfBirthViewModel provides viewModel,
        LocalL10N provides viewModel.l10n,
    ) {
        DBottomSheet(
            title =
                viewModel.l10n[
                        L10NKey.selectDateOfBirthTitle],
            onDismiss = viewModel::onTapBack,
            fraction = .5,
            content = { toolbarHeight, _ ->
                Column(
                    Modifier.fillMaxSize()
                        .padding(
                            theme.size.s16,
                        )
                        .padding(
                            top = toolbarHeight,
                        ),
                ) {
                    DDatePicker(
                        viewModel.l10n[
                                L10NKey
                                    .selectDateOfBirthTitle],
                        viewModel.fromDate..viewModel.toDate,
                        state.date,
                        viewModel::onDateChanged,
                        locale = viewModel.l10n.locale,
                        accessibilityIdentifier =
                            "selectDateOfBirth.date",
                    )
                    Spacer(
                        Modifier.height(
                            theme.size.s16,
                        ),
                    )
                    Spacer(
                        Modifier.weight(
                            1f,
                        ),
                    )
                }
            },
            bottom = {
                Column(
                    Modifier.padding(
                        horizontal = theme.size.s16,
                    ),
                ) {
                    DButton(
                        title =
                            viewModel.l10n[
                                    L10NKey.buttonSelect],
                        action = viewModel::onTapSelect,
                        accessibilityIdentifier =
                            "selectDateOfBirth.select",
                    )
                }
            },
        )
    }
}
