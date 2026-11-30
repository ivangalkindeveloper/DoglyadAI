import Foundation

protocol UserSettingsRepositoryProtocol: AnyObject {
    func getIsPhotoRemarks() async throws -> Bool

    func setIsPhotoRemarks(
        isEnabled: Bool,
    ) async throws

    func getIsDescriptionRemarks() async throws -> Bool

    func setIsDescriptionRemarks(
        isEnabled: Bool,
    ) async throws

    func getIsRemarksVisible() async throws -> Bool

    func setIsRemarksVisible(
        isVisible: Bool,
    ) async throws

    func getUserEmail() async throws -> String?

    func setUserEmail(
        email: String?,
    ) async throws

    func getIsNeedPatientConsent() async throws -> Bool

    func setIsNeedPatientConsent(
        isNeedPatientConsent: Bool,
    ) async throws

    func getIsRecommendationsIncluded() async throws -> Bool

    func setIsRecommendationsIncluded(
        isIncluded: Bool,
    ) async throws

    func sendEmail(
        email: ReportEmail,
    ) async throws
}
