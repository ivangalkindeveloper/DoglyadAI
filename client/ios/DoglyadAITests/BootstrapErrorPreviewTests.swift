@testable import DoglyadAI
import Foundation
import Testing

@MainActor
struct BootstrapErrorPreviewTests {
    init() {}

    @Test
    func availabilityErrorsSelectTheirDescriptionAndAnalyticsCategory() throws {
        let email = "support@example.com"
        let cases: [(InitializationError, LocalizedStringResource, String)] = [
            (.serviceUnavailable(
                email: email,
            ), .serviceUnavailableDescription, "service_unavailable"),
            (.serviceUnavailableFromCountry(
                email: email,
            ), .serviceCountryUnavailableDescription, "service_unavailable_from_country"),
            (.serviceUnavailableFromUnknownCountry(
                email: email,
            ), .serviceCountryUnknownDescription, "service_unavailable_from_unknown_country"),
        ]
        for (error, description, category) in cases {
            let model = ErrorRootViewModel(
                error: error,
                analytics: nil,
            )
            let state = try #require(
                model.state as? ErrorRootServiceUnavailableErrorState,
            )
            #expect(
                state.descriptionResource.key == description.key,
            )
            #expect(
                state.email == email,
            )
            #expect(
                AnalyticsParameters.initializationError(
                    error: state.error,
                ).firebaseParameters[
                    "error",
                ] as? String == category,
            )
        }
    }

    @Test
    func bootstrapErrorsSelectTheirRealPresentationWithoutInitializedServices() {
        #expect(
            ErrorRootViewModel(
                error: InitializationError.noInternetConnection,
                analytics: nil,
            ).state is ErrorRootOfflineErrorState,
        )
        let unavailable = ErrorRootViewModel(
            error: InitializationError.serviceUnavailable(
                email: "support@doglyad.ru",
            ),
            analytics: nil,
        )
        #expect(
            (unavailable.state as? ErrorRootServiceUnavailableErrorState)?.email == "support@doglyad.ru",
        )
        #expect(
            ErrorRootViewModel(
                error: InitializationError.ultrasoundExaminationTypesEmpty,
                analytics: nil,
            ).state is ErrorRootUnknownErrorState,
        )
        var retries = 0
        unavailable.onTapRetry {
            retries += 1
        }
        #expect(
            retries == 1,
        )
    }
}
