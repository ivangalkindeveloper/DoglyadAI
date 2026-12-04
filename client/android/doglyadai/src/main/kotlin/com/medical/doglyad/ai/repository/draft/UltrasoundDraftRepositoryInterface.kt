package com.medical.doglyad.ai.repository

import com.medical.doglyad.ai.domain.*

interface UltrasoundDraftRepositoryInterface {
    fun getGeneration(): Int

    suspend fun getDraft(): UltrasoundExaminationDraft?

    suspend fun saveForm(
        generation: Int,
        form: UltrasoundExaminationDraftForm,
    )

    suspend fun savePhotos(
        generation: Int,
        photos: List<UltrasoundExaminationScanPhoto>,
        currentForm: UltrasoundExaminationDraftForm,
    )

    suspend fun clearDraft(
        generation: Int,
    )
}
