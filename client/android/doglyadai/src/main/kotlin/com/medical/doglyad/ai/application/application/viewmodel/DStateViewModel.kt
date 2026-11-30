package com.medical.doglyad.ai.application.viewmodel

import androidx.compose.runtime.*
import androidx.compose.runtime.snapshots.Snapshot
import androidx.lifecycle.ViewModel
import com.medical.doglyad.ai.ui.DAnimation
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

open class DStateViewModel<S>
constructor(
    state: S,
) : ViewModel() {
    private val mutableState =
        MutableStateFlow(
            state,
        )
    val state: StateFlow<S> = mutableState.asStateFlow()
    var animation: DAnimation? by
        mutableStateOf(
            null,
        )
        private set

    protected fun emit(
        newState: S,
        animation: DAnimation? = DAnimation.default,
    ) {
        if (mutableState.value == newState) return
        animate(
            animation,
        ) {
            mutableState.value = newState
        }
    }

    protected fun animate(
        animation: DAnimation? = DAnimation.default,
        updates: () -> Unit,
    ) {
        Snapshot.withMutableSnapshot {
            this.animation = animation
            updates()
        }
    }
}
