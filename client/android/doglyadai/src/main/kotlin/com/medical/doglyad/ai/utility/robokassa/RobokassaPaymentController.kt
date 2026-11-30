package com.medical.doglyad.ai.utility.robokassa

import android.content.Intent
import android.net.Uri
import androidx.activity.ComponentActivity
import com.medical.doglyad.ai.domain.SubscriptionError
import java.lang.ref.WeakReference
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException
import kotlinx.coroutines.CancellableContinuation
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext

class RobokassaPaymentController
constructor(
    private val launchCheckout: (ComponentActivity, String) -> Unit = { host, url ->
        host.startActivity(
            Intent(
                Intent.ACTION_VIEW,
                Uri.parse(
                    url,
                ),
            ),
        )
    },
) : androidx.lifecycle.ViewModel() {
    private var activity =
        WeakReference<ComponentActivity>(
            null,
        )
    private val continuation =
        java.util.concurrent.atomic.AtomicReference<
            CancellableContinuation<Boolean>?
        >(
            null,
        )
    private var isDeparted = false

    fun attach(
        activity: ComponentActivity,
    ) {
        this.activity =
            WeakReference(
                activity,
            )
    }

    fun detach(
        activity: ComponentActivity,
    ) {
        if (this.activity.get() === activity) this.activity.clear()
    }

    fun onPause() {
        if (continuation.get() != null) isDeparted = true
    }

    fun onResume() {
        if (isDeparted)
            finish(
                false,
            )
    }

    fun onNewIntent(
        intent: Intent,
    ) {
        val uri = intent.data ?: return
        if (uri.scheme == "doglyad" && uri.host == "subscription" && uri.path == "/complete")
            finish(
                true,
            )
    }

    suspend fun open(
        url: String,
    ): Boolean =
        withContext(
            Dispatchers.Main.immediate,
        ) {
            if (continuation.get()?.isActive == true) throw SubscriptionError.purchasePending
            val host = activity.get() ?: throw SubscriptionError.offeringsUnavailable
            suspendCancellableCoroutine { pending ->
                continuation.set(
                    pending,
                )
                isDeparted = false
                pending.invokeOnCancellation {
                    continuation.compareAndSet(
                        pending,
                        null,
                    )
                }

                try {
                    launchCheckout(
                        host,
                        url,
                    )
                } catch (
                error: Exception,
                ) {
                    continuation.compareAndSet(
                        pending,
                        null,
                    )
                    if (pending.isActive)
                        pending.resumeWithException(
                            error,
                        )
                }
            }
        }

    override fun onCleared() {
        continuation
            .getAndSet(
                null,
            )
            ?.cancel()
        activity.clear()
        isDeparted = false
        super.onCleared()
    }

    private fun finish(
        isReturned: Boolean,
    ) {
        val pending =
            continuation.getAndSet(
                null,
            ) ?: return
        isDeparted = false
        if (pending.isActive)
            pending.resume(
                isReturned,
            )
    }
}
