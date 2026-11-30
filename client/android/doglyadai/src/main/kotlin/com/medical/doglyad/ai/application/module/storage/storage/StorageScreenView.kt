package com.medical.doglyad.ai.module.storage

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import com.medical.doglyad.ai.application.l10n.L10NKey
import com.medical.doglyad.ai.ui.*

@Composable
fun StorageScreenView(
    viewModel: StorageViewModel,
) {
    val size = DTheme.current.size
    DScreen(
        title = viewModel.l10n[L10NKey.storageTitle],
        onTapBack = viewModel::onTapBack,
        content = { toolbarInset, _ ->
            DScrollVStack(
                alignment = Alignment.CenterHorizontally,
                spacing = size.s8,
                padding =
                    PaddingValues(
                        top = toolbarInset + size.s16,
                        bottom = size.s16 + size.s32,
                        start = size.s16,
                        end = size.s16,
                    ),
                content = {
                    DListButtonCard(
                        title =
                            viewModel.l10n[
                                    L10NKey
                                        .storageClearProtocolsTitle],
                        description =
                            viewModel.l10n[
                                    L10NKey
                                        .storageClearProtocolsDescription],
                        action =
                            viewModel::onTapClearProtocols,
                        accessibilityIdentifier =
                            "storage.clearProtocols",
                    )
                    if (viewModel.isSpeechModelAvailable) {
                        DListButtonCard(
                            title =
                                viewModel.l10n[
                                        L10NKey
                                            .storageDeleteSpeechModelButton],
                            description =
                                viewModel.l10n[
                                        L10NKey
                                            .storageDeleteSpeechModelDescription],
                            action =
                                viewModel::
                                    onTapDeleteSpeechModel,
                            accessibilityIdentifier =
                                "storage.deleteSpeechModel",
                        )
                    }
                    DListButtonCard(
                        title =
                            viewModel.l10n[
                                    L10NKey
                                        .storageClearAllTitle],
                        description =
                            viewModel.l10n[
                                    L10NKey
                                        .storageClearAllDescription],
                        action = viewModel::onTapClearAll,
                        accessibilityIdentifier =
                            "storage.clearAll",
                    )
                },
                accessibilityIdentifier = "storage.list",
            )
        },
        accessibilityIdentifier = "storage.screen",
    )
}
