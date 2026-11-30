package com.medical.doglyad.ai.utility.store

import android.content.Context
import android.os.Build

class StoreFactory
constructor(
    private val getInstallerPackage: () -> String?,
) {
    constructor(
        context: Context,
    ) : this(
        {
        if (Build.VERSION.SDK_INT >= 30)
            context.packageManager
                .getInstallSourceInfo(
                    context.packageName,
                )
                .installingPackageName
        else {
            @Suppress(
                "DEPRECATION",
            )
            context.packageManager.getInstallerPackageName(
                context.packageName,
            )
        }
    },
        )

    fun make(): StoreType? =
        try {
            when (getInstallerPackage()) {
                "ru.vk.store" -> StoreType.ruStore
                "com.android.vending" -> StoreType.googlePlay
                else -> null
            }
        } catch (
        _: Exception,
        ) {
            null
        }
}
