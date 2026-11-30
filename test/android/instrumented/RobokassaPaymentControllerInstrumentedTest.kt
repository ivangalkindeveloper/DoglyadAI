package com.medical.doglyad.ai.tests

import android.content.Intent
import android.net.Uri
import androidx.activity.ComponentActivity
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import com.medical.doglyad.ai.domain.SubscriptionError
import com.medical.doglyad.ai.utility.robokassa.RobokassaPaymentController
import kotlinx.coroutines.*
import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test

class RobokassaPaymentControllerInstrumentedTest constructor() {
    @get:Rule val compose = createAndroidComposeRule<ComponentActivity>()

    @Test
    fun onlyMatchingCallbackResolvesTheBrowserContinuation() {
        var launchCount = 0
        val controller = RobokassaPaymentController { host, url ->
            assertSame(
                compose.activity,
                host,
            )
            assertEquals(
                "https://auth.robokassa.ru/checkout",
                url,
            )
            launchCount++
        }
        runBlocking(
            Dispatchers.Main,
        ) {
            controller.attach(
                compose.activity,
            )
            val result =
                async(
                    start = CoroutineStart.UNDISPATCHED,
                ) {
                    controller.open(
                        "https://auth.robokassa.ru/checkout",
                    )
                }
            controller.onResume()
            assertFalse(
                result.isCompleted,
            )
            controller.onNewIntent(
                Intent(
                    Intent.ACTION_VIEW,
                    Uri.parse(
                        "doglyad://other/complete",
                    ),
                ),
            )
            assertFalse(
                result.isCompleted,
            )
            controller.onPause()
            controller.onNewIntent(
                Intent(
                    Intent.ACTION_VIEW,
                    Uri.parse(
                        "doglyad://subscription/complete",
                    ),
                ),
            )
            controller.onResume()
            assertTrue(
                result.await(),
            )
            assertEquals(
                1,
                launchCount,
            )
        }
    }

    @Test
    fun ordinaryReturnIsAbandonedAndCancelledCheckoutDoesNotOwnNextContinuation() {
        val controller = RobokassaPaymentController { _, _ -> }
        runBlocking(
            Dispatchers.Main,
        ) {
            controller.attach(
                compose.activity,
            )
            val cancelled =
                async(
                    start = CoroutineStart.UNDISPATCHED,
                ) {
                    controller.open(
                        "https://auth.robokassa.ru/checkout",
                    )
                }
            cancelled.cancelAndJoin()
            val next =
                async(
                    start = CoroutineStart.UNDISPATCHED,
                ) {
                    controller.open(
                        "https://auth.robokassa.ru/checkout",
                    )
                }
            controller.onPause()
            controller.onResume()
            assertFalse(
                next.await(),
            )
            controller.onNewIntent(
                Intent(
                    Intent.ACTION_VIEW,
                    Uri.parse(
                        "doglyad://subscription/complete",
                    ),
                ),
            )
            assertTrue(
                cancelled.isCancelled,
            )
        }
    }

    @Test
    fun duplicateOpenAndDetachedActivityCannotLaunchCheckout() {
        val controller = RobokassaPaymentController { _, _ -> }
        runBlocking(
            Dispatchers.Main,
        ) {
            controller.attach(
                compose.activity,
            )
            val result =
                async(
                    start = CoroutineStart.UNDISPATCHED,
                ) {
                    controller.open(
                        "https://auth.robokassa.ru/checkout",
                    )
                }
            try {
                controller.open(
                    "https://auth.robokassa.ru/checkout",
                )
                fail(
                    "Duplicate browser opened",
                )
            } catch (
            error: SubscriptionError,
            ) {
                assertEquals(
                    SubscriptionError.Code.purchasePending,
                    error.code,
                )
            }
            result.cancelAndJoin()
            controller.detach(
                compose.activity,
            )
            try {
                controller.open(
                    "https://auth.robokassa.ru/checkout",
                )
                fail(
                    "Detached host used",
                )
            } catch (
            error: SubscriptionError,
            ) {
                assertEquals(
                    SubscriptionError.Code
                        .offeringsUnavailable,
                    error.code,
                )
            }
        }
    }
}
