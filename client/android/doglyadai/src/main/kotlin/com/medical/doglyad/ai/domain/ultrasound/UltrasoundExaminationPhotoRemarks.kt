package com.medical.doglyad.ai.domain

import com.medical.doglyad.ai.database.*
import com.medical.doglyad.ai.neuralmodel.*
import kotlinx.serialization.Serializable

@Serializable
data class UltrasoundExaminationPhotoRemarks
constructor(
    val photoId: String,
    val points: List<UltrasoundExaminationPhotoRemarkPoint>,
) {
    fun toDB(): UltrasoundExaminationPhotoRemarksDB =
        UltrasoundExaminationPhotoRemarksDB(
            photoId,
            points.map { it.toDB() },
        )

    companion object {
        fun fromDB(
            db: UltrasoundExaminationPhotoRemarksDB,
        ): UltrasoundExaminationPhotoRemarks =
            UltrasoundExaminationPhotoRemarks(
                db.photoId,
                db.points.map {
                    UltrasoundExaminationPhotoRemarkPoint
                        .fromDB(
                            it,
                        )
                },
            )
    }
}
