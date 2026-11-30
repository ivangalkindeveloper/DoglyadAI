import Foundation

struct UltrasoundExaminationNeuralModel: Codable, Identifiable, Equatable {
    let id: String
    let title: String
    let format: String
    let entitlement: SubscriptionType
    let accessibility: UltrasoundExaminationNeuralModelAccessibility
    let contextLength: Int
    let description: String

    init(
        id: String,
        title: String,
        format: String,
        entitlement: SubscriptionType,
        accessibility: UltrasoundExaminationNeuralModelAccessibility,
        contextLength: Int,
        description: String,
    ) {
        self.id = id
        self.title = title
        self.format = format
        self.entitlement = entitlement
        self.accessibility = accessibility
        self.contextLength = contextLength
        self.description = description
    }

    private var localizedDescription: LocalizedStringResource {
        LocalizedStringResource(
            stringLiteral: description,
        )
    }
}
