package com.medical.doglyad.ai.utility.permission

import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.ActivityResultRegistry
import androidx.activity.result.contract.ActivityResultContracts
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleOwner
import kotlinx.coroutines.*

class RuntimePermissionController constructor() : androidx.lifecycle.ViewModel() {
    private var owner: LifecycleOwner? = null
    private var launcher: ActivityResultLauncher<String>? = null
    private var pending: Request? = null

    fun attach(
        owner: LifecycleOwner,
        registry: ActivityResultRegistry,
    ) {
        if (this.owner === owner) return
        launcher?.unregister()
        this.owner = owner
        launcher =
            registry.register(
                "doglyad.runtimePermission",
                owner,
                ActivityResultContracts.RequestPermission(),
            ) { isGranted ->
                val request = pending ?: return@register
                pending = null
                request.result.complete(
                    isGranted,
                )
            }
    }

    fun detach(
        owner: LifecycleOwner,
    ) {
        if (this.owner !== owner) return
        launcher?.unregister()
        launcher = null
        this.owner = null
    }

    suspend fun request(
        permission: String,
    ): Boolean =
        withContext(
            Dispatchers.Main.immediate,
        ) {
            requestOnMain(
                permission,
            )
        }

    fun close() {
        pending?.result?.cancel()
        pending = null
        launcher?.unregister()
        launcher = null
        owner = null
    }

    override fun onCleared() {
        close()
        super.onCleared()
    }

    private suspend fun requestOnMain(
        permission: String,
    ): Boolean {
        currentCoroutineContext().ensureActive()
        val request =
            pending
                ?: run {
                    if (
                        owner
                            ?.lifecycle
                            ?.currentState
                            ?.isAtLeast(
                                Lifecycle.State.STARTED,
                            ) != true
                    )
                        return false
                    val activeLauncher = launcher ?: return false
                    val next =
                        Request(
                            permission,
                            CompletableDeferred(),
                        )
                    pending = next
                    try {
                        activeLauncher.launch(
                            permission,
                        )
                    } catch (
                    error: Exception,
                    ) {
                        pending = null
                        next.result.completeExceptionally(
                            error,
                        )
                    }
                    next
                }

        val isGranted = request.result.await()
        return if (request.permission == permission) isGranted
        else
            requestOnMain(
                permission,
            )
    }

    private class Request
    constructor(
        val permission: String,
        val result: CompletableDeferred<Boolean>,
    )
}
