package com.medical.doglyad.ai.tests

import android.content.Context
import androidx.test.platform.app.InstrumentationRegistry
import com.google.android.gms.tasks.Task
import com.google.android.gms.tasks.Tasks
import com.google.firebase.FirebaseApp
import com.google.firebase.FirebaseOptions
import com.google.firebase.appcheck.debug.DebugAppCheckProviderFactory
import java.util.UUID
import java.util.concurrent.TimeUnit
import org.junit.Assert.assertTrue
import org.junit.Test

class AppCheckInstrumentedTest constructor() {
    @Test
    fun localResourceTakesPrecedenceOverAnOldSdkTokenWithoutAPreferenceInjection() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val app =
            FirebaseApp.initializeApp(
                context,
                FirebaseOptions.Builder()
                    .setApplicationId(
                        "1:123456789:android:0000000000000000",
                    )
                    .setProjectId(
                        "appcheck-offline-fixture",
                    )
                    .setApiKey(
                        "synthetic-offline-key",
                    )
                    .build(),
                "appcheck-offline-" + UUID.randomUUID(),
            )
        val preferences =
            context.getSharedPreferences(
                "com.google.firebase.appcheck.debug.store.${app.persistenceKey}",
                Context.MODE_PRIVATE,
            )
        val oldToken = "00000000-0000-4000-8000-000000000002"
        try {
            assertTrue(
                preferences
                    .edit()
                    .putString(
                        "com.google.firebase.appcheck.debug.DEBUG_SECRET",
                        oldToken,
                    )
                    .commit(),
            )
            val id =
                context.resources.getIdentifier(
                    "firebase_app_check_debug_token",
                    "string",
                    context.packageName,
                )
            val resourceToken =
                if (id != 0)
                    context.getString(
                        id,
                    )
                else ""
            val expected = resourceToken.ifEmpty { oldToken }
            repeat(
                2,
            ) {
                val provider =
                    DebugAppCheckProviderFactory.getInstance()
                        .create(
                            app,
                        )

                val task =
                    provider.javaClass
                        .getDeclaredField(
                            "debugSecretTask",
                        )
                        .apply { isAccessible = true }
                        .get(
                            provider,
                        ) as Task<*>
                val resolved =
                    requireNotNull(
                        Tasks.await(
                            task,
                            5,
                            TimeUnit.SECONDS,
                        ),
                    )
                val secret =
                    resolved.javaClass
                        .getDeclaredField(
                            "secret",
                        )
                        .apply { isAccessible = true }
                        .get(
                            resolved,
                        ) as String
                assertTrue(
                    "The SDK must select the configured Local resource before its stored token",
                    secret == expected,
                )
            }
        } finally {
            preferences.edit().clear().commit()
            app.delete()
        }
    }
}
