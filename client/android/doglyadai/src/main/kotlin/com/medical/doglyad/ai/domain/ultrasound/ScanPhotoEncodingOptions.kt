package com.medical.doglyad.ai.domain

data class ScanPhotoEncodingOptions
constructor(
    val resizeMaxDimension: Double,
    val compressionQuality: Double,
)
