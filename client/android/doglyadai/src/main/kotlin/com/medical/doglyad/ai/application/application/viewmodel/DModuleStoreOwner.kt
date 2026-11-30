package com.medical.doglyad.ai.application.viewmodel

import androidx.lifecycle.ViewModelStore
import androidx.lifecycle.ViewModelStoreOwner

class DModuleStoreOwner constructor() : ViewModelStoreOwner {
    override val viewModelStore = ViewModelStore()
}
