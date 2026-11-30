package com.medical.doglyad.ai.module.permission

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview

@Preview(
    name = "01 PermissionDefaultState CameraAccess",
    locale = "ru",
    showSystemUi = true,
)
@Composable
fun PermissionPreview01() =
    PermissionPreviewView(
        PermissionDefaultState(),
        PermissionArguments.Kind.camera,
    )

@Preview(
    name = "02 PermissionDefaultState MicrophoneAccess",
    locale = "ru",
    showSystemUi = true,
)
@Composable
fun PermissionPreview02() =
    PermissionPreviewView(
        PermissionDefaultState(),
        PermissionArguments.Kind.speech,
    )

@Preview(
    name = "03 PermissionDefaultState PhotoLibraryAccess",
    locale = "ru",
    showSystemUi = true,
)
@Composable
fun PermissionPreview03() =
    PermissionPreviewView(
        PermissionDefaultState(),
        PermissionArguments.Kind.photoLibrary,
    )
