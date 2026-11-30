package com.medical.doglyad.ai.repository

import com.medical.doglyad.ai.domain.*

interface UltrasoundDraftRepositoryInterface {
    suspend fun getDraft(): UltrasoundExaminationDraft?

    suspend fun saveForm(
        form: UltrasoundExaminationDraftForm,
    )

    suspend fun savePhotos(
        photos: List<UltrasoundExaminationScanPhoto>,
        currentForm: UltrasoundExaminationDraftForm,
    )

    suspend fun clearDraft()
}
