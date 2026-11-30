@testable import DoglyadAI
import Foundation

@MainActor
final class PhotoViewSettingsRepository: UserSettingsRepositoryProtocol {
    private let wrapped: UserSettingsRepositoryProtocol
    private var isRemarksVisible = true
    var onRead: (() async throws -> Bool)?
    private var onWrite: ((Bool) async throws -> Void)?

    init(
        wrapped: UserSettingsRepositoryProtocol,
    ) {
        self.wrapped = wrapped
    }

    func getIsPhotoRemarks() async throws -> Bool {
        try await wrapped.getIsPhotoRemarks()
    }

    func setIsPhotoRemarks(
        isEnabled: Bool,
    ) async throws {
        try await wrapped.setIsPhotoRemarks(
            isEnabled: isEnabled,
        )
    }

    func getIsDescriptionRemarks() async throws -> Bool {
        try await wrapped.getIsDescriptionRemarks()
    }

    func setIsDescriptionRemarks(
        isEnabled: Bool,
    ) async throws {
        try await wrapped.setIsDescriptionRemarks(
            isEnabled: isEnabled,
        )
    }

    func getIsRemarksVisible() async throws -> Bool {
        try await onRead?() ?? isRemarksVisible
    }

    func setIsRemarksVisible(
        isVisible: Bool,
    ) async throws {
        try await onWrite?(
            isVisible,
        )
        isRemarksVisible = isVisible
    }

    func getUserEmail() async throws -> String? {
        try await wrapped.getUserEmail()
    }

    func setUserEmail(
        email: String?,
    ) async throws {
        try await wrapped.setUserEmail(
            email: email,
        )
    }

    func getIsNeedPatientConsent() async throws -> Bool {
        try await wrapped.getIsNeedPatientConsent()
    }

    func setIsNeedPatientConsent(
        isNeedPatientConsent: Bool,
    ) async throws {
        try await wrapped.setIsNeedPatientConsent(
            isNeedPatientConsent: isNeedPatientConsent,
        )
    }

    func getIsRecommendationsIncluded() async throws -> Bool {
        try await wrapped.getIsRecommendationsIncluded()
    }

    func setIsRecommendationsIncluded(
        isIncluded: Bool,
    ) async throws {
        try await wrapped.setIsRecommendationsIncluded(
            isIncluded: isIncluded,
        )
    }

    func sendEmail(
        email: ReportEmail,
    ) async throws {
        try await wrapped.sendEmail(
            email: email,
        )
    }
}
