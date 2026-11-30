package com.medical.doglyad.ai.domain

import com.medical.doglyad.ai.database.UltrasoundExaminationTemplateDB
import com.medical.doglyad.ai.neuralmodel.*
import kotlinx.serialization.Serializable

@Serializable
data class UltrasoundExaminationTemplate
constructor(
    val id: String = java.util.UUID.randomUUID().toString(),
    val ultrasoundExaminationType: UltrasoundExaminationType,
    val name: String,
    val content: String,
) {
    fun toDB(): UltrasoundExaminationTemplateDB =
        UltrasoundExaminationTemplateDB(
            id,
            ultrasoundExaminationType.id,
            name,
            content,
        )

    companion object {
        fun fromDB(
            db: UltrasoundExaminationTemplateDB,
            ultrasoundExaminationType:
                UltrasoundExaminationType,
        ): UltrasoundExaminationTemplate =
            UltrasoundExaminationTemplate(
                db.id,
                ultrasoundExaminationType,
                db.name,
                db.content,
            )
    }
}
