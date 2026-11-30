import DoglyadAIDatabase
import Foundation

final class UltrasoundDraftRepository: UltrasoundDraftRepositoryProtocol {
    private let database: DDatabaseProtocol

    init(
        database: DDatabaseProtocol,
    ) {
        self.database = database
    }

    func getDraft() async throws -> UltrasoundExaminationDraft? {
        try await database.examinationDraft.fetchDraft { draft in
            draft.map {
                UltrasoundExaminationDraft.fromDB(
                    db: $0,
                )
            }
        }
    }

    func saveForm(
        form: UltrasoundExaminationDraftForm,
    ) async throws {
        try await database.examinationDraft.upsertDraftForm(
            value: form.toDB(),
        )
    }

    func savePhotos(
        photos: [UltrasoundExaminationScanPhoto],
        currentForm: UltrasoundExaminationDraftForm,
    ) async throws {
        let values = photos.toDraftDB()
        try await database.examinationDraft.replaceDraftPhotos(
            values: values,
            currentForm: currentForm.toDB(),
        )
    }

    func clearDraft() async throws {
        try await database.examinationDraft.clearDraft()
    }
}
