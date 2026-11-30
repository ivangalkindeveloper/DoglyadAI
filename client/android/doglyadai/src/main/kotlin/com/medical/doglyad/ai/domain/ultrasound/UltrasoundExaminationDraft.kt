package com.medical.doglyad.ai.domain

import com.medical.doglyad.ai.database.UltrasoundExaminationDraftDB

data class UltrasoundExaminationDraft
constructor(
    val form: UltrasoundExaminationDraftForm,
    val photos: List<UltrasoundExaminationScanPhoto>,
) {
    fun toDB(): UltrasoundExaminationDraftDB =
        form.toDB(
            photos.mapIndexed { index, photo ->
                photo.toDraftDB(
                    index,
                )
            },
        )

    companion object {
        fun fromDB(
            db: UltrasoundExaminationDraftDB,
        ): UltrasoundExaminationDraft =
            UltrasoundExaminationDraft(
                UltrasoundExaminationDraftForm.fromDB(
                    db,
                ),
                db.photos
                    .sortedBy { it.position }
                    .mapNotNull(
                        UltrasoundExaminationScanPhoto::
                            fromDraftDB,
                    ),
            )
    }
}
