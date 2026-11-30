package com.medical.doglyad.ai.tests

import com.medical.doglyad.ai.domain.*
import com.medical.doglyad.ai.repository.UltrasoundDraftRepositoryInterface

class ScanDraftRepositoryDouble constructor() : UltrasoundDraftRepositoryInterface {
    var draft: UltrasoundExaminationDraft? = null
    var reads = 0
    val forms = mutableListOf<UltrasoundExaminationDraftForm>()
    val photoWrites = mutableListOf<List<UltrasoundExaminationScanPhoto>>()
    var clears = 0
    var read: suspend () -> UltrasoundExaminationDraft? = { draft }
    var save: suspend (UltrasoundExaminationDraftForm) -> Unit = {}
    var clear: suspend () -> Unit = {}

    override suspend fun getDraft(): UltrasoundExaminationDraft? {
        reads++
        return read()
    }

    override suspend fun saveForm(
        form: UltrasoundExaminationDraftForm,
    ) {
        save(
            form,
        )
        forms.add(
            form,
        )
        draft =
            UltrasoundExaminationDraft(
                form,
                draft?.photos.orEmpty(),
            )
    }

    override suspend fun savePhotos(
        photos: List<UltrasoundExaminationScanPhoto>,
        currentForm: UltrasoundExaminationDraftForm,
    ) {
        photoWrites.add(
            photos,
        )
        draft =
            UltrasoundExaminationDraft(
                draft?.form ?: currentForm,
                photos,
            )
    }

    override suspend fun clearDraft() {
        clear()
        clears++
        draft = null
    }
}
