package com.medical.doglyad.ai.module.templatedelete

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
import com.medical.doglyad.ai.ui.R

@Composable
fun TemplateDeleteBottomSheetView(
    viewModel: TemplateDeleteViewModel,
) {
    DInfoBottomSheet(
        fraction = .5,
        title = viewModel.l10n[L10NKey.templateDeleteTitle],
        image = R.drawable.doglyad_question,
        description =
            viewModel.l10n[
                    L10NKey.templateDeleteDescription],
        buttonTitle = viewModel.l10n[L10NKey.buttonDelete],
        onTap = viewModel::onTapConfirm,
        onDismiss = viewModel::onTapBack,
        accessibilityIdentifier = "templateDelete.sheet",
        buttonAccessibilityIdentifier =
            "templateDelete.confirm",
    )
}
