struct UltrasoundExaminationRequest: Codable {
    let settingsAI: SettingsAI
    let examinationData: UltrasoundExaminationData
    let template: String?
    private let isRecommendationsIncluded: Bool
    private let isPhotoRemarks: Bool
    private let isDescriptionRemarks: Bool

    init(
        settingsAI: SettingsAI,
        examinationData: UltrasoundExaminationData,
        template: String?,
        isRecommendationsIncluded: Bool,
        isPhotoRemarks: Bool,
        isDescriptionRemarks: Bool,
    ) {
        self.settingsAI = settingsAI
        self.examinationData = examinationData
        self.template = template
        self.isRecommendationsIncluded = isRecommendationsIncluded
        self.isPhotoRemarks = isPhotoRemarks
        self.isDescriptionRemarks = isDescriptionRemarks
    }
}
