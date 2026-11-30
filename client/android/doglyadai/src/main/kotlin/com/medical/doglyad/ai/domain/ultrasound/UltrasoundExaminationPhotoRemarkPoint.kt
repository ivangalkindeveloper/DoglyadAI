package com.medical.doglyad.ai.domain

import com.medical.doglyad.ai.database.*
import com.medical.doglyad.ai.neuralmodel.*
import kotlinx.serialization.Serializable

@Serializable
data class UltrasoundExaminationPhotoRemarkPoint
constructor(
    val id: String = java.util.UUID.randomUUID().toString(),
    val x: Double,
    val y: Double,
    val title: String,
    val description: String,
) {
    fun toDB(): UltrasoundExaminationPhotoRemarkPointDB =
        UltrasoundExaminationPhotoRemarkPointDB(
            id,
            x,
            y,
            title,
            description,
        )

    companion object {
        fun fromDB(
            db: UltrasoundExaminationPhotoRemarkPointDB,
        ): UltrasoundExaminationPhotoRemarkPoint =
            UltrasoundExaminationPhotoRemarkPoint(
                db.id,
                db.x,
                db.y,
                db.title,
                db.remarkDescription,
            )
    }
}
