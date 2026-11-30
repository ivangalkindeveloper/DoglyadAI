@testable import DoglyadAI
import Foundation

@MainActor
final class DesignTemplateRepository: TemplateRepositoryProtocol {
    var isReadFailed = true
    var onRead: (() async -> Void)?
    let template: UltrasoundExaminationTemplate

    init(
        template: UltrasoundExaminationTemplate,
    ) {
        self.template = template
    }

    func getSelectedTemplateId() async throws -> UUID? {
        nil
    }

    func setSelectedTemplateId(
        id _: UUID,
    ) async throws {}

    func clearSelectedTemplateId() async throws {}

    func getReadyMadeTemplates() async throws -> [UltrasoundExaminationReadyMadeTemplate] {
        []
    }

    func getTemplates(
        ultrasoundExaminationTypesById _: [String: UltrasoundExaminationType],
    ) async throws -> [UltrasoundExaminationTemplate] {
        [template]
    }

    func getTemplate(
        id _: UUID,
        ultrasoundExaminationTypesById _: [String: UltrasoundExaminationType],
    ) async throws -> UltrasoundExaminationTemplate? {
        await onRead?()
        if isReadFailed {
            throw CocoaError(
                .fileReadUnknown,
            )
        }
        return template
    }

    func saveTemplate(
        template _: UltrasoundExaminationTemplate,
    ) async throws {}

    func deleteTemplate(
        id _: UUID,
    ) async throws {}
}
