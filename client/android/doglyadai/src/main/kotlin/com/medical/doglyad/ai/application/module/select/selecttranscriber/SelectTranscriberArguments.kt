package com.medical.doglyad.ai.module.selecttranscriber

import androidx.compose.runtime.*
import com.medical.doglyad.ai.application.l10n.*
import com.medical.doglyad.ai.application.router.*
import com.medical.doglyad.ai.application.viewmodel.*
import com.medical.doglyad.ai.domain.*
import com.medical.doglyad.ai.ui.*
import io.ivangalkindeveloper.router.*
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.*

data class SelectTranscriberArguments
constructor(
    val currentValue: TranscriberType,
    val onSelected: suspend (TranscriberType) -> Unit,
) : RouteArgumentsProtocol
