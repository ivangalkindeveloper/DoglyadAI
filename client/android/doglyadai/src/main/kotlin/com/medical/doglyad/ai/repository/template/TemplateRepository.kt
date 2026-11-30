package com.medical.doglyad.ai.repository

import com.medical.doglyad.ai.database.DDatabaseInterface
import com.medical.doglyad.ai.domain.*
import com.medical.doglyad.ai.network.DHttpClientInterface
import kotlinx.serialization.json.Json

class TemplateRepository
constructor(
    private val database: DDatabaseInterface,
    private val httpClient: DHttpClientInterface,
    private val json: Json,
) : TemplateRepositoryInterface {
    override suspend fun getSelectedTemplateId(): String? =
        database.getSelectedUltrasoundExaminationTemplateId()

    override suspend fun setSelectedTemplateId(
        id: String,
    ) =
        database.setSelectedUltrasoundExaminationTemplateId(
            id,
        )

    override suspend fun clearSelectedTemplateId() =
        database.removeSelectedUltrasoundExaminationTemplateId()

    override suspend fun getReadyMadeTemplates(): List<UltrasoundExaminationReadyMadeTemplate> =
        json.decodeFromString(
            httpClient.get(
                "/templates/ready_made_list",
            ),
        )

    override suspend fun getTemplates(
        ultrasoundExaminationTypesById:
            Map<String, UltrasoundExaminationType>,
    ): List<UltrasoundExaminationTemplate> =
        database.examinationTemplates.fetchExaminationTemplates { values ->
            values.mapNotNull { db ->
                ultrasoundExaminationTypesById[db.ultrasoundExaminationTypeId]?.let {
                    UltrasoundExaminationTemplate.fromDB(
                        db,
                        it,
                    )
                }
            }
        }

    override suspend fun getTemplate(
        id: String,
        ultrasoundExaminationTypesById:
            Map<String, UltrasoundExaminationType>,
    ): UltrasoundExaminationTemplate? =
        getTemplates(
                ultrasoundExaminationTypesById,
            )
            .firstOrNull { it.id == id }

    override suspend fun saveTemplate(
        template: UltrasoundExaminationTemplate,
    ) =
        database.examinationTemplates
            .upsertExaminationTemplate(
                template.toDB(),
            )

    override suspend fun deleteTemplate(
        id: String,
    ) =
        database.examinationTemplates
            .deleteExaminationTemplate(
                id,
            )
}
