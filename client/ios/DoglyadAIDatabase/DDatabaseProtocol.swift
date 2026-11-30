import Foundation

public protocol DDatabaseProtocol: AnyObject,
    DDatabaseOnBoardingProtocol,
    DDatabaseLegalProtocol,
    DDatabaseSettingsAIProtocol,
    DDatabaseUltrasoundExaminationTemplateProtocol,
    DDatabaseUltrasoundExaminationTypeProtocol,
    DDatabaseUserSettingsProtocol,
    DDatabaseClearProtocol
{
    var examinationReports: DExaminationReportsStore {
        get
    }
    var examinationTemplates: DExaminationTemplatesStore {
        get
    }
    var examinationDraft: DExaminationDraftStore {
        get
    }
}
