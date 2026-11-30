package com.medical.doglyad.ai.tests

import androidx.activity.result.ActivityResultRegistry
import androidx.activity.result.contract.ActivityResultContract
import androidx.core.app.ActivityOptionsCompat

class PermissionActivityResultRegistry constructor() : ActivityResultRegistry() {
    val requests = mutableListOf<Pair<Int, String>>()

    override fun <I, O> onLaunch(
        requestCode: Int,
        contract: ActivityResultContract<I, O>,
        input: I,
        options: ActivityOptionsCompat?,
    ) {
        requests.add(
            requestCode to input as String,
        )
    }
}
