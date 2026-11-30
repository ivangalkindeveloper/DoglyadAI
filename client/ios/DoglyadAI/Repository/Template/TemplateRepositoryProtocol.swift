import Foundation

protocol TemplateRepositoryProtocol: AnyObject {
    func getSelectedTemplateId() async throws -> UUID?

    func setSelectedTemplateId(
        id: UUID,
    ) async throws

    func clearSelectedTemplateId() async throws

    func getReadyMadeTemplates() async throws -> [UltrasoundExaminationReadyMadeTemplate]

    func getTemplates(
        ultrasoundExaminationTypesById: [String: UltrasoundExaminationType],
    ) async throws -> [UltrasoundExaminationTemplate]

    func getTemplate(
        id: UUID,
        ultrasoundExaminationTypesById: [String: UltrasoundExaminationType],
    ) async throws -> UltrasoundExaminationTemplate?

    func saveTemplate(
        template: UltrasoundExaminationTemplate,
    ) async throws

    func deleteTemplate(
        id: UUID,
    ) async throws
}
