package com.medical.doglyad.ai.tests

import com.medical.doglyad.ai.domain.*
import com.medical.doglyad.ai.repository.TemplateRepositoryInterface

class TemplateRepositoryDouble
constructor(
    private val delegate: TemplateRepositoryInterface,
) : TemplateRepositoryInterface by delegate {
    var readyMade: suspend () -> List<UltrasoundExaminationReadyMadeTemplate> =
        delegate::getReadyMadeTemplates
    var list:
        suspend (Map<String, UltrasoundExaminationType>) -> List<UltrasoundExaminationTemplate> =
        delegate::getTemplates
    var read:
        suspend (String, Map<String, UltrasoundExaminationType>) -> UltrasoundExaminationTemplate? =
        delegate::getTemplate
    var save: suspend (UltrasoundExaminationTemplate) -> Unit = delegate::saveTemplate
    var delete: suspend (String) -> Unit = delegate::deleteTemplate

    override suspend fun getReadyMadeTemplates() = readyMade()

    override suspend fun getTemplates(
        ultrasoundExaminationTypesById:
            Map<String, UltrasoundExaminationType>,
    ) =
        list(
            ultrasoundExaminationTypesById,
        )

    override suspend fun getTemplate(
        id: String,
        ultrasoundExaminationTypesById:
            Map<String, UltrasoundExaminationType>,
    ) =
        read(
            id,
            ultrasoundExaminationTypesById,
        )

    override suspend fun saveTemplate(
        template: UltrasoundExaminationTemplate,
    ) =
        save(
            template,
        )

    override suspend fun deleteTemplate(
        id: String,
    ) =
        delete(
            id,
        )
}
