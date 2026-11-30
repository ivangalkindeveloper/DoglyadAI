package com.medical.doglyad.ai.tests

import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.Assert.*
import org.junit.Test

class PaymentReturnInstrumentedTest constructor() {
    @Test
    fun backendReturnUriResolvesToThisApplication() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val intent =
            Intent(
                    Intent.ACTION_VIEW,
                    Uri.parse(
                        "doglyad://subscription/complete",
                    ),
                )
                .setPackage(
                    context.packageName,
                )
        assertEquals(
            "com.medical.doglyad.ai.MainActivity",
            context.packageManager
                .resolveActivity(
                    intent,
                    PackageManager.MATCH_DEFAULT_ONLY,
                )
                ?.activityInfo
                ?.name,
        )
    }

    @Test
    fun unrelatedCallbackHostIsNotClaimed() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val intent =
            Intent(
                    Intent.ACTION_VIEW,
                    Uri.parse(
                        "doglyad://unrelated/complete",
                    ),
                )
                .setPackage(
                    context.packageName,
                )
        assertNull(
            context.packageManager.resolveActivity(
                intent,
                PackageManager.MATCH_DEFAULT_ONLY,
            ),
        )
    }
}
