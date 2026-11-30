import DependencyInitializer
import Foundation

extension InitializationProcess {
    static func stepsTier2(
        arguments: [String] = ProcessInfo.processInfo.arguments,
        bundleIdentifier: String? = Bundle.main.bundleIdentifier,
    ) -> StepSet<InitializationProcess> {
        StepSet(
            async: [
                AsyncInitializationStep<InitializationProcess>(
                    title: "Local data reset",
                    run: { @MainActor (process: InitializationProcess) async throws in
                        #if DEBUG
                            guard process.environment?.type == .development,
                                  bundleIdentifier == "com.medical.doglyad.local"
                            else {
                                return
                            }
                            if arguments.contains(
                                "--reset-local-data",
                            ) {
                                try await process.database!.clearAll()
                                try await process.securityDatabase!.clearAll()
                                return
                            }
                            #if DOGLYAD_REGRESSION
                                if UserDefaults.standard.bool(
                                    forKey: "regressionNewBillingOwner",
                                ) {
                                    try await process.securityDatabase!.removeBillingIdentity()
                                }
                            #endif
                        #endif
                    },
                ),
            ],
        )
    }
}
