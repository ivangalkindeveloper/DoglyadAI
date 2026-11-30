import FirebaseAnalytics

@MainActor
final class AnalyticsManager {
    private static var isApplicationOpenedLogged = false
    private let isEnabled: Bool

    init(
        isEnabled: Bool = true,
    ) {
        self.isEnabled = isEnabled
    }

    func applicationOpened(
        environment: EnvironmentType,
        appVersion: String,
    ) {
        guard isEnabled, !Self.isApplicationOpenedLogged else {
            return
        }
        Self.isApplicationOpenedLogged = true

        log(
            event: .applicationOpened,
            parameters: AnalyticsParameters(
                values: [
                    .appVersion: .string(
                        appVersion,
                    ),
                    .environment: .string(
                        environment.rawValue,
                    ),
                ],
            ),
        )
    }

    func screenViewed(
        screen: AnalyticsScreen,
        parameters: AnalyticsParameters = .empty,
    ) {
        log(
            event: .screenViewed,
            parameters: AnalyticsParameters(
                values: [
                    .screen: .string(
                        screen.rawValue,
                    ),
                    .screenClass: .string(
                        screen.rawValue,
                    ),
                ],
            ).merging(
                other: parameters,
            ),
        )
    }

    func bottomSheetViewed(
        bottomSheet: AnalyticsBottomSheet,
        parameters: AnalyticsParameters = .empty,
    ) {
        log(
            event: .bottomSheetViewed,
            parameters: AnalyticsParameters(
                values: [
                    .bottomSheet: .string(
                        bottomSheet.rawValue,
                    ),
                ],
            ).merging(
                other: parameters,
            ),
        )
    }

    func buttonTapped(
        button: AnalyticsButton,
        parameters: AnalyticsParameters = .empty,
    ) {
        log(
            event: .buttonTapped,
            parameters: AnalyticsParameters(
                values: [
                    .button: .string(
                        button.rawValue,
                    ),
                ],
            ).merging(
                other: parameters,
            ),
        )
    }

    func actionCompleted(
        action: AnalyticsAction,
        parameters: AnalyticsParameters = .empty,
    ) {
        log(
            event: .actionCompleted,
            parameters: AnalyticsParameters(
                values: [
                    .action: .string(
                        action.rawValue,
                    ),
                ],
            ).merging(
                other: parameters,
            ),
        )
    }

    private func log(
        event: AnalyticsEvent,
        parameters: AnalyticsParameters,
    ) {
        guard isEnabled else {
            return
        }

        Analytics.logEvent(
            event.rawValue,
            parameters: parameters.firebaseParameters,
        )
    }
}
