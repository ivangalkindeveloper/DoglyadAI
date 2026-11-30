import Foundation

public protocol DDatabaseUserSettingsProtocol: AnyObject {
    func getIsPhotoRemarks() throws -> Bool

    func setIsPhotoRemarks(
        isEnabled: Bool,
    )

    func getIsDescriptionRemarks() throws -> Bool

    func setIsDescriptionRemarks(
        isEnabled: Bool,
    )

    func getIsRemarksVisible() throws -> Bool

    func setIsRemarksVisible(
        isVisible: Bool,
    )

    func getUserEmail() throws -> String?

    func setUserEmail(
        value: String?,
    )

    func getIsNeedPatientConsent() throws -> Bool

    func setIsNeedPatientConsent(
        isNeedPatientConsent: Bool,
    )

    func getIsRecommendationsIncluded() throws -> Bool

    func setIsRecommendationsIncluded(
        isIncluded: Bool,
    )
}
