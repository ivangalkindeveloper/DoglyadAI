package com.medical.doglyad.ai.utility.extension

import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException
import kotlinx.coroutines.suspendCancellableCoroutine
import ru.rustore.sdk.core.tasks.Task

suspend fun <T> Task<T>.awaitResult(): T = suspendCancellableCoroutine { continuation ->
    continuation.invokeOnCancellation { cancel() }
    addOnSuccessListener {
        if (continuation.isActive)
            continuation.resume(
                it,
            )
    }
    addOnFailureListener {
        if (continuation.isActive)
            continuation.resumeWithException(
                it,
            )
    }
}
