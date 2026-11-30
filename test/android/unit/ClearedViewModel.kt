package com.medical.doglyad.ai.tests

import androidx.lifecycle.ViewModel

class ClearedViewModel constructor() : ViewModel() {
    var isCleared = false

    override fun onCleared() {
        isCleared = true
    }
}
