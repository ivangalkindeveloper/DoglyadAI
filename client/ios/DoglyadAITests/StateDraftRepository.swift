@testable import DoglyadAI
import Foundation

@MainActor
final class StateDraftRepository: UltrasoundDraftRepositoryProtocol {
    var isReadFailed = false
    var draft: UltrasoundExaminationDraft?
    var onRead: (() async throws -> UltrasoundExaminationDraft?)?
    var onClear: (() async throws -> Void)?
    private(set) var savedForms: [UltrasoundExaminationDraftForm] = []
    private(set) var savedPhotos: [[UltrasoundExaminationScanPhoto]] = []
    private(set) var clearCount = 0

    init() {}

    func getDraft() async throws -> UltrasoundExaminationDraft? {
        if let onRead {
            return try await onRead()
        }
        if isReadFailed {
            throw CocoaError(
                .fileReadUnknown,
            )
        }
        return draft
    }

    func saveForm(
        form: UltrasoundExaminationDraftForm,
    ) async throws {
        savedForms.append(
            form,
        )
        draft = UltrasoundExaminationDraft(
            form: form,
            photos: draft?.photos ?? [],
        )
    }

    func savePhotos(
        photos: [UltrasoundExaminationScanPhoto],
        currentForm: UltrasoundExaminationDraftForm,
    ) async throws {
        savedPhotos.append(
            photos,
        )
        draft = UltrasoundExaminationDraft(
            form: draft?.form ?? currentForm,
            photos: photos,
        )
    }

    func clearDraft() async throws {
        clearCount += 1
        try await onClear?()
        draft = nil
    }
}
