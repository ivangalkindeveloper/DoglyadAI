package com.medical.doglyad.ai.module.photolibrarypicker

import android.graphics.Bitmap
import io.ivangalkindeveloper.router.RouteArgumentsProtocol

data class PhotoLibraryPickerArguments
constructor(
    val selectionLimit: Int,
    val onComplete: (List<Bitmap>) -> Unit,
) : RouteArgumentsProtocol
