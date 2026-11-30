package com.medical.doglyad.ai.database

interface DDatabaseInterface :
    DDatabaseClearInterface,
    DDatabaseLegalInterface,
    DDatabaseOnBoardingInterface,
    DDatabaseSettingsAIInterface,
    DDatabaseUltrasoundExaminationTemplateInterface,
    DDatabaseUltrasoundExaminationTypeInterface,
    DDatabaseUserSettingsInterface {
    val examinationReports: DExaminationReportsStore
    val examinationTemplates: DExaminationTemplatesStore
    val examinationDraft: DExaminationDraftStore
}
