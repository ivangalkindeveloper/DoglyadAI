package com.medical.doglyad.ai.repository

import com.medical.doglyad.ai.database.*
import com.medical.doglyad.ai.domain.*

class UltrasoundDraftRepository
constructor(
    private val database: DDatabaseInterface,
) : UltrasoundDraftRepositoryInterface {
    override suspend fun getDraft(): UltrasoundExaminationDraft? {
        return database.examinationDraft.fetchDraft {
            it?.let(
                UltrasoundExaminationDraft::fromDB,
            )
        }
    }

    override suspend fun saveForm(
        form: UltrasoundExaminationDraftForm,
    ) =
        database.examinationDraft.upsertDraftForm(
            form.toDB(),
        )

    override suspend fun savePhotos(
        photos: List<UltrasoundExaminationScanPhoto>,
        currentForm: UltrasoundExaminationDraftForm,
    ) =
        database.examinationDraft.replaceDraftPhotos(
            photos.mapIndexed { index, photo ->
                photo.toDraftDB(
                    index,
                )
            },
            currentForm.toDB(),
        )

    override suspend fun clearDraft() = database.examinationDraft.clearDraft()
}
