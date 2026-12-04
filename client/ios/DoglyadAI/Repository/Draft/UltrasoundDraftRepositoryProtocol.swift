import Foundation

protocol UltrasoundDraftRepositoryProtocol: AnyObject {
    @MainActor func getGeneration() -> Int

    func getDraft() async throws -> UltrasoundExaminationDraft?

    func saveForm(
        generation: Int,
        form: UltrasoundExaminationDraftForm,
    ) async throws

    func savePhotos(
        generation: Int,
        photos: [UltrasoundExaminationScanPhoto],
        currentForm: UltrasoundExaminationDraftForm,
    ) async throws

    func clearDraft(
        generation: Int,
    ) async throws
}
