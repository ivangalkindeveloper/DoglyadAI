package com.medical.doglyad.ai.module.photoview

import com.medical.doglyad.ai.domain.*

data class PhotoViewInitialState
constructor(
    override val photos:
        List<UltrasoundExaminationScanPhoto>,
    override val photoRemarks:
        List<UltrasoundExaminationPhotoRemarks>,
    override val selectedPhotoID: String,
    override val isRemarksVisible: Boolean,
) : PhotoViewStateInterface {
    override val currentPage: Int
        get() = photos.indexOfFirst { it.id == selectedPhotoID } + 1

    override fun copyWith(
        photos: List<UltrasoundExaminationScanPhoto>?,
        photoRemarks:
            List<UltrasoundExaminationPhotoRemarks>?,
        selectedPhotoID: String?,
        isRemarksVisible: Boolean?,
    ): PhotoViewInitialState =
        copy(
            photos = photos ?: this.photos,
            photoRemarks = photoRemarks ?: this.photoRemarks,
            selectedPhotoID =
                selectedPhotoID ?: this.selectedPhotoID,
            isRemarksVisible =
                isRemarksVisible ?: this.isRemarksVisible,
        )
}
