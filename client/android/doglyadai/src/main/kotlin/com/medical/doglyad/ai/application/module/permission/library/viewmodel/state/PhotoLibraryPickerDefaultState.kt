package com.medical.doglyad.ai.module.photolibrarypicker

class PhotoLibraryPickerDefaultState constructor() : PhotoLibraryPickerStateInterface {
    override fun equals(
        other: Any?,
    ): Boolean = other is PhotoLibraryPickerDefaultState

    override fun hashCode(): Int = javaClass.hashCode()
}
