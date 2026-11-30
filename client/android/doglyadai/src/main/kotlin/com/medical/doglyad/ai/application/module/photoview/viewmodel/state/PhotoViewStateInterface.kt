package com.medical.doglyad.ai.module.photoview

import com.medical.doglyad.ai.domain.*

sealed interface PhotoViewStateInterface {
    val photos: List<UltrasoundExaminationScanPhoto>
    val photoRemarks: List<UltrasoundExaminationPhotoRemarks>
    val selectedPhotoID: String
    val isRemarksVisible: Boolean
    val currentPage: Int

    fun copyWith(
        photos: List<UltrasoundExaminationScanPhoto>? = null,
        photoRemarks: List<UltrasoundExaminationPhotoRemarks>? =
            null,
        selectedPhotoID: String? = null,
        isRemarksVisible: Boolean? = null,
    ): PhotoViewInitialState
}
