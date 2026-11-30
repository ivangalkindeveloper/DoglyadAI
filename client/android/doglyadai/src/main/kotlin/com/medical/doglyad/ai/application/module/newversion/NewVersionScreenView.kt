package com.medical.doglyad.ai.module.newversion

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle

@Composable
fun NewVersionScreenView(
    viewModel: NewVersionViewModel,
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    NewVersionView(
        onTapUpdate = viewModel::onTapUpdate,
        store = (state as NewVersionDefaultState).store,
    )
}
