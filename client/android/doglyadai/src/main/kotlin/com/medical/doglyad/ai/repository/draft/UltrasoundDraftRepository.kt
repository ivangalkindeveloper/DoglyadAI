package com.medical.doglyad.ai.repository

import com.medical.doglyad.ai.database.*
import com.medical.doglyad.ai.domain.*

class UltrasoundDraftRepository
constructor(
    private val database: DDatabaseInterface,
) : UltrasoundDraftRepositoryInterface {
    override fun getGeneration(): Int = database.examinationDraft.generation

    override suspend fun getDraft(): UltrasoundExaminationDraft? {
        return database.examinationDraft.fetchDraft {
            it?.let(
                UltrasoundExaminationDraft::fromDB,
            )
        }
    }

    override suspend fun saveForm(
        generation: Int,
        form: UltrasoundExaminationDraftForm,
    ) =
        database.examinationDraft.upsertDraftForm(
            generation,
            form.toDB(),
        )

    override suspend fun savePhotos(
        generation: Int,
        photos: List<UltrasoundExaminationScanPhoto>,
        currentForm: UltrasoundExaminationDraftForm,
    ) =
        database.examinationDraft.replaceDraftPhotos(
            generation,
            photos.mapIndexed { index, photo ->
                photo.toDraftDB(
                    index,
                )
            },
            currentForm.toDB(),
        )

    override suspend fun clearDraft(
        generation: Int,
    ) =
        database.examinationDraft.clearDraft(
            generation,
        )
}
