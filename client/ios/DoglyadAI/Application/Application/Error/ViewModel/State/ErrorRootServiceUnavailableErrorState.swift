import Foundation

@MainActor
final class ErrorRootServiceUnavailableErrorState: ErrorRootStateProtocol, @MainActor Equatable {
    let error: Error
    let email: String
    let descriptionResource: LocalizedStringResource

    init(
        error: Error,
        email: String,
        descriptionResource: LocalizedStringResource,
    ) {
        self.error = error
        self.email = email
        self.descriptionResource = descriptionResource
    }

    static func == (
        lhs: ErrorRootServiceUnavailableErrorState,
        rhs: ErrorRootServiceUnavailableErrorState,
    ) -> Bool {
        lhs === rhs || lhs.email == rhs.email && lhs.descriptionResource == rhs.descriptionResource && lhs.error.isEqual(
            to: rhs.error,
        )
    }
}
