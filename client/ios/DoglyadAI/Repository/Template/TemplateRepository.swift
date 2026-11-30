import DoglyadAIDatabase
import DoglyadAINetwork
import Foundation

final class TemplateRepository: TemplateRepositoryProtocol {
    private let database: DDatabaseProtocol
    private let httpClient: DHttpClientProtocol

    init(
        database: DDatabaseProtocol,
        httpClient: DHttpClientProtocol,
    ) {
        self.database = database
        self.httpClient = httpClient
    }

    func getSelectedTemplateId() async throws -> UUID? {
        try database.getSelectedUltrasoundExaminationTemplateId()
    }

    func setSelectedTemplateId(
        id: UUID,
    ) async throws {
        database.setSelectedUltrasoundExaminationTemplateId(
            value: id,
        )
    }

    func clearSelectedTemplateId() async throws {
        database.removeSelectedUltrasoundExaminationTemplateId()
    }

    func getReadyMadeTemplates() async throws -> [UltrasoundExaminationReadyMadeTemplate] {
        try await httpClient.get(
            endPoint: "/templates/ready_made_list",
        )
    }

    func getTemplates(
        ultrasoundExaminationTypesById: [String: UltrasoundExaminationType],
    ) async throws -> [UltrasoundExaminationTemplate] {
        try await database.examinationTemplates.fetchExaminationTemplates { dbs in
            dbs.compactMap { db in
                guard let type = ultrasoundExaminationTypesById[
                    db.ultrasoundExaminationTypeId,
                ] else {
                    return nil
                }
                return UltrasoundExaminationTemplate.fromDB(
                    db: db,
                    ultrasoundExaminationType: type,
                )
            }
        }
    }

    func getTemplate(
        id: UUID,
        ultrasoundExaminationTypesById: [String: UltrasoundExaminationType],
    ) async throws -> UltrasoundExaminationTemplate? {
        let templates = try await getTemplates(
            ultrasoundExaminationTypesById: ultrasoundExaminationTypesById,
        )
        return templates.first {
            $0.id == id
        }
    }

    func saveTemplate(
        template: UltrasoundExaminationTemplate,
    ) async throws {
        try await database.examinationTemplates.upsertExaminationTemplate(
            value: template.toDB(),
        )
    }

    func deleteTemplate(
        id: UUID,
    ) async throws {
        try await database.examinationTemplates.deleteExaminationTemplate(
            id: id,
        )
    }
}
