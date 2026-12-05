import Foundation
import UIKit

@MainActor
final class ErrorRootViewModel: DStateViewModel<any ErrorRootStateProtocol> {
    private let analytics: AnalyticsManager?

    init(
        error: Error,
        analytics: AnalyticsManager?,
    ) {
        self.analytics = analytics
        let state: any ErrorRootStateProtocol = switch error as? InitializationError {
        case .newVersion:
            ErrorRootNewVersionState(
                error: error,
            )
        case .noInternetConnection:
            ErrorRootOfflineErrorState(
                error: error,
            )
        case let .serviceUnavailable(
            email,
        ):
            ErrorRootServiceUnavailableErrorState(
                error: error,
                email: email,
                descriptionResource: .serviceUnavailableDescription,
            )
        case let .serviceUnavailableFromCountry(
            email,
        ):
            ErrorRootServiceUnavailableErrorState(
                error: error,
                email: email,
                descriptionResource: .serviceCountryUnavailableDescription,
            )
        case let .serviceUnavailableFromUnknownCountry(
            email,
        ):
            ErrorRootServiceUnavailableErrorState(
                error: error,
                email: email,
                descriptionResource: .serviceCountryUnknownDescription,
            )
        case .ultrasoundExaminationTypesEmpty, .ultrasoundExaminationNeuralModelsEmpty, .common, .none:
            ErrorRootUnknownErrorState(
                error: error,
            )
        }
        super.init(
            state: state,
        )
    }

    func onAppear() {
        switch state {
        case _ as ErrorRootNewVersionState:
            analytics?.screenViewed(
                screen: .newVersion,
            )
        case _ as ErrorRootOfflineErrorState, _ as ErrorRootServiceUnavailableErrorState, _ as ErrorRootUnknownErrorState:
            analytics?.screenViewed(
                screen: .initializationError,
                parameters: .initializationError(
                    error: state.error,
                ),
            )
        default:
            preconditionFailure(
                "Unexpected initialization error state",
            )
        }
    }

    func onTapRetry(
        onRetryInitialization: () -> Void = {},
    ) {
        analytics?.buttonTapped(
            button: .initializationRetry,
        )
        onRetryInitialization()
    }

    func onTapServiceUnavailableEmail() {
        analytics?.buttonTapped(
            button: .serviceUnavailableEmail,
        )

        let email: String
        switch state {
        case let state as ErrorRootServiceUnavailableErrorState: email = state.email
        default: return
        }
        guard let encodedEmail = email.addingPercentEncoding(
            withAllowedCharacters: .urlPathAllowed,
        ) else {
            return
        }
        guard let url = URL(
            string: "mailto:\(encodedEmail)",
        ) else {
            return
        }
        UIApplication.shared.open(
            url,
        )
    }

    func onTapNewVersionUpdate() {
        switch state {
        case let state as ErrorRootNewVersionState:
            analytics?.buttonTapped(
                button: .newVersionUpdate,
            )
            UIApplication.openAppStore(
                url: state.update.appleUpdateUrl,
            )
        default: break
        }
    }
}
