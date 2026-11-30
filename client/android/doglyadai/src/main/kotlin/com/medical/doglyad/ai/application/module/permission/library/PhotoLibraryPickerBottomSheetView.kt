package com.medical.doglyad.ai.module.photolibrarypicker

import androidx.compose.runtime.Composable

@Composable
fun PhotoLibraryPickerBottomSheetView(
    viewModel: PhotoLibraryPickerViewModel,
) {
    PhotoLibraryPickerRepresentableView(
        viewModel.selectionLimit,
        viewModel::onComplete,
    )
}
