import DependencyInitializer
import Foundation

extension InitializationProcess {
    static let stepsTier4 = StepSet(
        sync: [
            SyncInitializationStep<InitializationProcess>(
                title: "Service availability",
                run: { (process: InitializationProcess) in
                    let applicationConfig = process.applicationConfig!
                    guard applicationConfig.isServiceAvailable else {
                        throw InitializationError.serviceUnavailable(
                            email: applicationConfig.contactEmail,
                        )
                    }
                    switch applicationConfig.serviceAvailability {
                    case .available: break
                    case .countryUnavailable:
                        throw InitializationError.serviceUnavailableFromCountry(
                            email: applicationConfig.contactEmail,
                        )
                    case .countryUnknown:
                        throw InitializationError.serviceUnavailableFromUnknownCountry(
                            email: applicationConfig.contactEmail,
                        )
                    }
                },
            ),
            SyncInitializationStep<InitializationProcess>(
                title: "Application version",
                run: { (process: InitializationProcess) in
                    let applicationConfig = process.applicationConfig!
                    let applicationVersion = Bundle.shortVersion
                    guard applicationVersion.major < applicationConfig.actualVersion.major
                    else {
                        return
                    }

                    throw InitializationError.newVersion(
                        update: applicationConfig.update,
                    )
                },
            ),
            SyncInitializationStep<InitializationProcess>(
                title: "Network configuration",
                run: { (process: InitializationProcess) in
                    let network = process.applicationConfig!.network
                    process.httpClient!.updateConfiguration(
                        timeoutIntervalForRequest: network.timeoutIntervalForRequest,
                        timeoutIntervalForResource: network.timeoutIntervalForResource,
                    )
                },
            ),
        ],
    )
}
