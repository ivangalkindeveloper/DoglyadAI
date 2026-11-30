package com.medical.doglyad.ai.module.photoview

import com.medical.doglyad.ai.domain.*
import io.ivangalkindeveloper.router.RouteArgumentsProtocol
import kotlinx.coroutines.flow.Flow

data class PhotoViewArguments
constructor(
    val getPhotos:
        () -> List<UltrasoundExaminationScanPhoto>,
    val getPhotoRemarks: () -> List<UltrasoundExaminationPhotoRemarks> = {
        emptyList()
    },
    val observePhotoChanges:
        (() -> Flow<
                Pair<List<UltrasoundExaminationScanPhoto>, List<UltrasoundExaminationPhotoRemarks>>
            >)? =
        null,
    val initialPhotoID: String,
    val subTitle: String? = null,
    val onDelete: ((UltrasoundExaminationScanPhoto) -> Unit)? =
        null,
) : RouteArgumentsProtocol
