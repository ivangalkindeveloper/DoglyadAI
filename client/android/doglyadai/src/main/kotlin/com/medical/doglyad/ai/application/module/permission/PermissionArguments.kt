package com.medical.doglyad.ai.module.permission

import com.medical.doglyad.ai.application.analytics.AnalyticsBottomSheet
import io.ivangalkindeveloper.router.RouteArgumentsProtocol

data class PermissionArguments
constructor(
    val kind: Kind,
) : RouteArgumentsProtocol {
    enum class Kind {
        camera,
        photoLibrary,
        speech;

        val analyticsDestination: AnalyticsBottomSheet
            get() =
                when (this) {
                    camera -> AnalyticsBottomSheet.permissionCamera
                    photoLibrary -> AnalyticsBottomSheet.permissionPhotoLibrary
                    speech -> AnalyticsBottomSheet.permissionSpeech
                }
    }
}
