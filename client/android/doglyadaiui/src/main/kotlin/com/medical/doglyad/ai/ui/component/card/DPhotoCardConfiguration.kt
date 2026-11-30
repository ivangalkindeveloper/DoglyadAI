package com.medical.doglyad.ai.ui

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.draw.*
import androidx.compose.ui.graphics.*
import androidx.compose.ui.text.style.*
import androidx.compose.ui.unit.*

data class DPhotoCardConfiguration
constructor(
    val badge: Badge? = null,
) {
    val isBadgeVisible: Boolean
        get() = badge != null

    sealed class Badge private constructor() {
        class Delete
        constructor(
            val action: () -> Unit,
        ) : Badge()

        data object Warning : Badge()
    }
}
