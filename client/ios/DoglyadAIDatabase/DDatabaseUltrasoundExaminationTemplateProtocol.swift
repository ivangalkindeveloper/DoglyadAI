import Foundation

public protocol DDatabaseUltrasoundExaminationTemplateProtocol: AnyObject {
    func getSelectedUltrasoundExaminationTemplateId() throws -> UUID?

    func setSelectedUltrasoundExaminationTemplateId(
        value: UUID,
    )

    func removeSelectedUltrasoundExaminationTemplateId()
}
