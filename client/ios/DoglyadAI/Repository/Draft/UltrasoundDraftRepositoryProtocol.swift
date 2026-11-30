import Foundation

protocol UltrasoundDraftRepositoryProtocol: AnyObject {
    func getDraft() async throws -> UltrasoundExaminationDraft?

    func saveForm(
        form: UltrasoundExaminationDraftForm,
    ) async throws

    func savePhotos(
        photos: [UltrasoundExaminationScanPhoto],
        currentForm: UltrasoundExaminationDraftForm,
    ) async throws

    func clearDraft() async throws
}
