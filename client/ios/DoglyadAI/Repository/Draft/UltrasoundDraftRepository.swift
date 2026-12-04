import DoglyadAIDatabase
import Foundation

final class UltrasoundDraftRepository: UltrasoundDraftRepositoryProtocol {
    private let database: DDatabaseProtocol

    init(
        database: DDatabaseProtocol,
    ) {
        self.database = database
    }

    func getGeneration() -> Int {
        database.examinationDraft.generation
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
        generation: Int,
        form: UltrasoundExaminationDraftForm,
    ) async throws {
        try await database.examinationDraft.upsertDraftForm(
            generation: generation,
            value: form.toDB(),
        )
    }

    func savePhotos(
        generation: Int,
        photos: [UltrasoundExaminationScanPhoto],
        currentForm: UltrasoundExaminationDraftForm,
    ) async throws {
        let values = photos.toDraftDB()
        try await database.examinationDraft.replaceDraftPhotos(
            generation: generation,
            values: values,
            currentForm: currentForm.toDB(),
        )
    }

    func clearDraft(
        generation: Int,
    ) async throws {
        try await database.examinationDraft.clearDraft(
            generation: generation,
        )
    }
}
