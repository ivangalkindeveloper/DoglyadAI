package com.medical.doglyad.ai.application.manager

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import androidx.core.content.ContextCompat

class PermissionManager
constructor(
    private val context: Context,
    private val requestPermission:
        suspend (String) -> Boolean,
) : PermissionManagerInterface {
    override suspend fun isGranted(
        type: PermissionType,
    ): Boolean {
        val permission =
            when (type) {
                PermissionType.camera -> Manifest.permission.CAMERA
                PermissionType.microphone -> Manifest.permission.RECORD_AUDIO

                PermissionType.photoLibrary -> return true
            }
        if (
            ContextCompat.checkSelfPermission(
                context,
                permission,
            ) == PackageManager.PERMISSION_GRANTED
        )
            return true
        return requestPermission(
            permission,
        )
    }
}
