package com.medical.doglyad.ai.module.newversion

import androidx.compose.foundation.layout.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import com.medical.doglyad.ai.R
import com.medical.doglyad.ai.ui.*
import com.medical.doglyad.ai.utility.store.StoreType

@Composable
fun NewVersionView(
    onTapUpdate: (StoreType?) -> Unit,
    store: StoreType?,
) {
    val theme = DTheme.current
    DScreen(
        title =
            stringResource(
                R.string.new_version_title,
            ),
        onTapBack = null,
        content = { toolbarHeight, bottomHeight ->
            Column(
                Modifier.fillMaxSize()
                    .padding(
                        top = toolbarHeight,
                    )
                    .padding(
                        theme.size.s16,
                    )
                    .padding(
                        bottom = bottomHeight,
                    ),
                horizontalAlignment =
                    Alignment.CenterHorizontally,
            ) {
                Spacer(
                    Modifier.weight(
                        1f,
                    ),
                )
                DAssetScaleImage(
                    com.medical.doglyad.ai.ui.R.drawable
                        .doglyad_stars,
                    DAssetImageWidthScale.regular,
                )
                DText(
                    stringResource(
                        R.string
                            .new_version_update_description,
                    ),
                    theme.typography.linkSmall,
                    alignment = TextAlign.Center,
                    modifier =
                        Modifier.padding(
                            bottom = theme.size.s16,
                        ),
                )
                DText(
                    stringResource(
                        R.string
                            .new_version_availability_description,
                    ),
                    theme.typography.textSmall,
                    color = theme.color.grayscalePlacehold,
                    alignment = TextAlign.Center,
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
                    theme.size.s16,
                ),
                verticalArrangement =
                    Arrangement.spacedBy(
                        theme.size.s8,
                    ),
            ) {
                if (store != null) {
                    DButton(
                        title =
                            stringResource(
                                R.string.button_update,
                            ),
                        action = {
                            onTapUpdate(
                                null,
                            )
                        },
                        accessibilityIdentifier =
                            "newVersion.update",
                    )
                } else {
                    DButton(
                        title =
                            stringResource(
                                R.string
                                    .new_version_ru_store_button,
                            ),
                        action = {
                            onTapUpdate(
                                StoreType.ruStore,
                            )
                        },
                        accessibilityIdentifier =
                            "newVersion.update.ruStore",
                    )
                    DButton(
                        title =
                            stringResource(
                                R.string
                                    .new_version_google_play_button,
                            ),
                        action = {
                            onTapUpdate(
                                StoreType.googlePlay,
                            )
                        },
                        accessibilityIdentifier =
                            "newVersion.update.googlePlay",
                    )
                }
            }
        },
        accessibilityIdentifier = "newVersion.screen",
    )
}
