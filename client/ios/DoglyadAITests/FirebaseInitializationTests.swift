@testable import DependencyInitializer
@testable import DoglyadAI
import FirebaseCore
import XCTest

@MainActor
final class FirebaseInitializationTests: XCTestCase {
    func testRetriesReuseDefaultAppAcrossProcesses() throws {
        let firebaseStep: SyncInitializationStep<InitializationProcess>
        switch InitializationProcess.stepsTier1.kind {
        case let .sync(
            steps,
        ):
            firebaseStep = try XCTUnwrap(
                steps.first {
                    $0.title == "Firebase"
                },
            )
        case .async:
            XCTFail(
                "Tier 1 must contain synchronous steps",
            )
            return
        }

        let process = makeProcess()
        try firebaseStep.run(
            process,
        )
        let app = try XCTUnwrap(
            FirebaseApp.app(),
        )

        try firebaseStep.run(
            process,
        )
        XCTAssertTrue(
            FirebaseApp.app() === app,
        )

        let nextProcess = makeProcess()
        try firebaseStep.run(
            nextProcess,
        )
        XCTAssertTrue(
            FirebaseApp.app() === app,
        )
    }

    private func makeProcess() -> InitializationProcess {
        let process = InitializationProcess()
        process.analytics = AnalyticsManager(
            isEnabled: false,
        )
        process.environment = EnvironmentBase(
            type: .development,
            baseUrl: URL(
                string: "https://example.invalid",
            )!,
        )
        return process
    }
}
