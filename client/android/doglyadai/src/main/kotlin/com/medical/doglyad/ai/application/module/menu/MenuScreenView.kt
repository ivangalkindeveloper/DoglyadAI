package com.medical.doglyad.ai.module.menu

import androidx.compose.foundation.layout.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.medical.doglyad.ai.application.l10n.*
import com.medical.doglyad.ai.application.router.*
import com.medical.doglyad.ai.application.viewmodel.*
import com.medical.doglyad.ai.domain.*
import com.medical.doglyad.ai.ui.*
import io.ivangalkindeveloper.router.*
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.*

@Composable
fun MenuScreenView(
    viewModel: MenuViewModel,
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val theme = DTheme.current
    val historyDescription =
        remember(
            state,
        ) {
            viewModel.historyDescription
        }

    DScreen(
        title = viewModel.l10n[L10NKey.menuTitle],
        onTapBack = viewModel::onTapBack,
        accessibilityIdentifier = "menu.screen",
        content = { toolbarInset, _ ->
            DScrollVStack(
                alignment = Alignment.CenterHorizontally,
                spacing = 0.dp,
                padding =
                    androidx.compose.foundation.layout
                        .PaddingValues(
                            top =
                                toolbarInset +
                                    DTheme.current.size.s16,
                            bottom =
                                theme.size.s16 +
                                    theme.size.s32,
                            start = DTheme.current.size.s16,
                            end = DTheme.current.size.s16,
                        ),
                content = {
                    Column(
                        Modifier.padding(
                            bottom = theme.size.s32,
                        ),
                        verticalArrangement =
                            Arrangement.spacedBy(
                                theme.size.s8,
                            ),
                    ) {
                        DListButtonCard(
                            title =
                                viewModel.l10n[
                                        L10NKey
                                            .menuHistoryTitle],
                            description = historyDescription,
                            action = viewModel::onTapHistory,
                            image =
                                com.medical.doglyad.ai.R.drawable
                                    .icon_history,
                            accessibilityIdentifier =
                                "menu.history",
                        )
                        DListButtonCard(
                            title =
                                viewModel.l10n[
                                        L10NKey
                                            .menuTemplatesTitle],
                            description =
                                viewModel.l10n[
                                        L10NKey
                                            .menuTemplatesDescription],
                            action =
                                viewModel::onTapTemplates,
                            image =
                                com.medical.doglyad.ai.R.drawable
                                    .icon_templates,
                            accessibilityIdentifier =
                                "menu.templates",
                        )
                        DListButtonCard(
                            title =
                                viewModel.l10n[
                                        L10NKey
                                            .menuWorkSettingsTitle],
                            description =
                                viewModel.l10n[
                                        L10NKey
                                            .menuWorkSettingsDescription],
                            action =
                                viewModel::onTapWorkSettings,
                            image =
                                com.medical.doglyad.ai.R.drawable
                                    .icon_settings,
                            accessibilityIdentifier =
                                "menu.workSettings",
                        )
                        DListButtonCard(
                            title =
                                viewModel.l10n[
                                        L10NKey
                                            .menuSettingsAITitle],
                            description =
                                viewModel.l10n[
                                        L10NKey
                                            .menuSettingsAIDescription],
                            action =
                                viewModel::onTapSettingsAI,
                            image =
                                com.medical.doglyad.ai.R.drawable
                                    .icon_ai_settings,
                            accessibilityIdentifier =
                                "menu.settingsAI",
                        )
                        if (!viewModel.isFullAccess) {
                            DListButtonCard(
                                title =
                                    viewModel.l10n[
                                            L10NKey
                                                .buttonSubscriptionManage],
                                description =
                                    viewModel.l10n[
                                            L10NKey
                                                .menuSubscriptionManageDescription],
                                action =
                                    viewModel::
                                        onTapSubscription,
                                image =
                                    com.medical.doglyad.ai.R.drawable
                                        .icon_mail,
                                accessibilityIdentifier =
                                    "menu.subscription",
                            )
                        }

                        DListButtonCard(
                            title =
                                viewModel.l10n[
                                        L10NKey
                                            .menuStorageTitle],
                            description =
                                viewModel.l10n[
                                        L10NKey
                                            .menuStorageDescription],
                            action = viewModel::onTapStorage,
                            image =
                                com.medical.doglyad.ai.R.drawable
                                    .icon_file,
                            accessibilityIdentifier =
                                "menu.storage",
                        )
                        DListButtonCard(
                            title =
                                viewModel.l10n[
                                        L10NKey
                                            .menuPrivacyPolicyTitle],
                            description =
                                viewModel.l10n[
                                        L10NKey
                                            .menuPrivacyPolicyDescription],
                            action =
                                viewModel::
                                    onTapPrivacyPolicy,
                            image =
                                com.medical.doglyad.ai.R.drawable
                                    .icon_guard,
                        )
                        DListButtonCard(
                            title =
                                viewModel.l10n[
                                        L10NKey
                                            .menuTermsAndConditionsTitle],
                            description =
                                viewModel.l10n[
                                        L10NKey
                                            .menuTermsAndConditionsDescription],
                            action =
                                viewModel::
                                    onTapTermsAndConditions,
                            image =
                                com.medical.doglyad.ai.R.drawable
                                    .icon_documents,
                        )
                    }
                    Box(
                        Modifier.padding(
                            bottom = theme.size.s32,
                        ),
                    ) {
                        DButton(
                            title =
                                viewModel.l10n[
                                        L10NKey
                                            .menuAboutAppButton],
                            action =
                                viewModel::onTapAboutApp,
                            style =
                                DButtonStyleType.primaryText,
                            image =
                                com.medical.doglyad.ai.ui.R.drawable
                                    .info,
                            accessibilityIdentifier =
                                "menu.about",
                        )
                    }
                },
            )
        },
    )
}
