package com.medical.doglyad.ai.tests

import com.medical.doglyad.ai.application.manager.*

class PermissionManagerDouble
constructor(
    private val result: suspend (PermissionType) -> Boolean = {
        true
    },
) : PermissionManagerInterface {
    override suspend fun isGranted(
        type: PermissionType,
    ): Boolean =
        result(
            type,
        )
}
