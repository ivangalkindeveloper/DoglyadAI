package com.medical.doglyad.ai.application.manager

interface PermissionManagerInterface {
    suspend fun isGranted(
        type: PermissionType,
    ): Boolean
}
