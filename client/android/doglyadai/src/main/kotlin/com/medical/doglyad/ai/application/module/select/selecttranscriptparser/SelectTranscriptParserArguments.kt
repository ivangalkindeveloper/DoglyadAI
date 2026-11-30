package com.medical.doglyad.ai.module.selecttranscriptparser

import androidx.compose.runtime.*
import com.medical.doglyad.ai.application.l10n.*
import com.medical.doglyad.ai.application.router.*
import com.medical.doglyad.ai.application.viewmodel.*
import com.medical.doglyad.ai.domain.*
import com.medical.doglyad.ai.ui.*
import io.ivangalkindeveloper.router.*
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.*

data class SelectTranscriptParserArguments
constructor(
    val currentValue: TranscriptParserType,
    val onSelected: suspend (TranscriptParserType) -> Unit,
) : RouteArgumentsProtocol
