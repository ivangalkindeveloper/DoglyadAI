import DoglyadAIDatabase
import DoglyadAINetwork

final class UserSettingsRepository: UserSettingsRepositoryProtocol {
    private let database: DDatabaseProtocol
    let httpClient: DHttpClientProtocol
    private static let sendEmailEndpoint = "/send_report_email"

    init(
        database: DDatabaseProtocol,
        httpClient: DHttpClientProtocol,
    ) {
        self.database = database
        self.httpClient = httpClient
    }

    func getIsPhotoRemarks() async throws -> Bool {
        try database.getIsPhotoRemarks()
    }

    func setIsPhotoRemarks(
        isEnabled: Bool,
    ) async throws {
        database.setIsPhotoRemarks(
            isEnabled: isEnabled,
        )
    }

    func getIsDescriptionRemarks() async throws -> Bool {
        try database.getIsDescriptionRemarks()
    }

    func setIsDescriptionRemarks(
        isEnabled: Bool,
    ) async throws {
        database.setIsDescriptionRemarks(
            isEnabled: isEnabled,
        )
    }

    func getIsRemarksVisible() async throws -> Bool {
        try database.getIsRemarksVisible()
    }

    func setIsRemarksVisible(
        isVisible: Bool,
    ) async throws {
        database.setIsRemarksVisible(
            isVisible: isVisible,
        )
    }

    func getUserEmail() async throws -> String? {
        try database.getUserEmail()
    }

    func setUserEmail(
        email: String?,
    ) async throws {
        database.setUserEmail(
            value: email,
        )
    }

    func getIsNeedPatientConsent() async throws -> Bool {
        try database.getIsNeedPatientConsent()
    }

    func setIsNeedPatientConsent(
        isNeedPatientConsent: Bool,
    ) async throws {
        database.setIsNeedPatientConsent(
            isNeedPatientConsent: isNeedPatientConsent,
        )
    }

    func getIsRecommendationsIncluded() async throws -> Bool {
        try database.getIsRecommendationsIncluded()
    }

    func setIsRecommendationsIncluded(
        isIncluded: Bool,
    ) async throws {
        database.setIsRecommendationsIncluded(
            isIncluded: isIncluded,
        )
    }

    func sendEmail(
        email: ReportEmail,
    ) async throws {
        try await httpClient.post(
            endPoint: Self.sendEmailEndpoint,
            body: email,
        )
    }
}
