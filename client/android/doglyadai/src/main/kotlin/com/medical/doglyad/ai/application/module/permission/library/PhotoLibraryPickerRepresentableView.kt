package com.medical.doglyad.ai.module.photolibrarypicker

import android.graphics.Bitmap
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import com.medical.doglyad.ai.camera.DCameraImageDecoder

@Composable
fun PhotoLibraryPickerRepresentableView(
    selectionLimit: Int,
    onComplete: (List<Bitmap>, Boolean) -> Unit,
) {
    val context = LocalContext.current.applicationContext
    val coordinator: PhotoLibraryPickerCoordinator =
        viewModel(
            key = "PhotoLibraryPicker.coordinator",
        ) {
            PhotoLibraryPickerCoordinator(
                DCameraImageDecoder(
                    context,
                )::decode,
                onComplete,
            )
        }
    var isLaunched by rememberSaveable {
        mutableStateOf(
            false,
        )
    }
    val single =
        rememberLauncherForActivityResult(
            ActivityResultContracts.PickVisualMedia(),
        ) {
            coordinator.loadSelection(
                listOfNotNull(
                        it,
                    )
                    .take(
                        selectionLimit.coerceAtLeast(
                            0,
                        ),
                    ),
            )
        }
    val multiple =
        rememberLauncherForActivityResult(
            ActivityResultContracts.PickMultipleVisualMedia(
                maxItems =
                    selectionLimit.coerceAtLeast(
                        2,
                    ),
            ),
        ) {
            coordinator.loadSelection(
                it.take(
                    selectionLimit.coerceAtLeast(
                        0,
                    ),
                ),
            )
        }
    LaunchedEffect(
        coordinator,
    ) {
        if (!isLaunched) {
            isLaunched = true
            if (selectionLimit <= 0)
                coordinator.loadSelection(
                    emptyList(),
                )
            else if (selectionLimit == 1)
                single.launch(
                    PickVisualMediaRequest(
                        ActivityResultContracts.PickVisualMedia
                            .ImageOnly,
                    ),
                )
            else
                multiple.launch(
                    PickVisualMediaRequest(
                        ActivityResultContracts.PickVisualMedia
                            .ImageOnly,
                    ),
                )
        }
    }
}
