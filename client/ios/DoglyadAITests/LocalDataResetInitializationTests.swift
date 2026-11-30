@testable import DependencyInitializer
@testable import DoglyadAI
import DoglyadAIDatabase
import Foundation
import Testing

@MainActor
struct LocalDataResetInitializationTests {
    init() {}

    @Test(
        arguments: ["com.medical.doglyad.local", "com.medical.doglyad.development", "com.medical.doglyad"],
    )
    func cleanArgumentAppliesOnlyToLocalBundle(
        bundleIdentifier: String,
    ) async throws {
        let fixture = try LocalResetTestDatabase()
        defer {
            fixture.removeDefaults()
        }
        let store = LocalResetTestSecurityDatabase()
        let process = InitializationProcess()
        process.database = fixture.database
        process.securityDatabase = store
        process.environment = EnvironmentBase(
            type: .development,
            baseUrl: URL(
                string: "http://127.0.0.1:8000",
            )!,
        )
        var isFailed = false
        await DependencyInitializer<InitializationProcess, DependencyContainer>(
            createProcess: {
                process
            },
            stepSets: [InitializationProcess.stepsTier2(
                arguments: ["--reset-local-data"],
                bundleIdentifier: bundleIdentifier,
            )],
            onError: { _, _, _, _ in
                isFailed = true
            },
        ).run()
        #expect(
            !isFailed,
        )
        #expect(
            await store.clearCount == (bundleIdentifier == "com.medical.doglyad.local" ? 1 : 0),
        )
        #expect(
            try fixture.database.getOnBoardingCompleted() == (bundleIdentifier != "com.medical.doglyad.local"),
        )
        #expect(
            await store.removalCount == 0,
        )
    }

    @Test(
        arguments: [EnvironmentType.development, .production],
    )
    func ordinaryLaunchPreservesBothDatabases(
        environment: EnvironmentType,
    ) async throws {
        let fixture = try LocalResetTestDatabase()
        defer {
            fixture.removeDefaults()
        }
        let store = LocalResetTestSecurityDatabase()
        let process = InitializationProcess()
        process.database = fixture.database
        process.securityDatabase = store
        process.environment = EnvironmentBase(
            type: environment,
            baseUrl: URL(
                string: "http://127.0.0.1:8000",
            )!,
        )
        await DependencyInitializer<InitializationProcess, DependencyContainer>(
            createProcess: {
                process
            },
            stepSets: [InitializationProcess.stepsTier2(
                arguments: [],
                bundleIdentifier: "com.medical.doglyad.local",
            )],
        ).run()
        #expect(
            await store.removalCount == 0,
        )
        #expect(
            await store.clearCount == 0,
        )
        #expect(
            try fixture.database.getOnBoardingCompleted(),
        )
    }

    @Test
    func productionConfigurationIgnoresCleanArgument() async throws {
        let fixture = try LocalResetTestDatabase()
        defer {
            fixture.removeDefaults()
        }
        let store = LocalResetTestSecurityDatabase()
        let process = InitializationProcess()
        process.database = fixture.database
        process.securityDatabase = store
        process.environment = EnvironmentBase(
            type: .production,
            baseUrl: URL(
                string: "https://api.doglyad.ru",
            )!,
        )
        await DependencyInitializer<InitializationProcess, DependencyContainer>(
            createProcess: {
                process
            },
            stepSets: [InitializationProcess.stepsTier2(
                arguments: ["--reset-local-data"],
                bundleIdentifier: "com.medical.doglyad.local",
            )],
        ).run()
        #expect(
            await store.removalCount == 0,
        )
        #expect(
            await store.clearCount == 0,
        )
        #expect(
            try fixture.database.getOnBoardingCompleted(),
        )
    }

    @Test
    func failedSecureClearStopsBeforeRegistrationAndCanBeRetried() async throws {
        let fixture = try LocalResetTestDatabase()
        defer {
            fixture.removeDefaults()
        }
        let store = LocalResetTestSecurityDatabase(
            isClearFailed: true,
        )
        let process = InitializationProcess()
        process.database = fixture.database
        process.securityDatabase = store
        process.environment = EnvironmentBase(
            type: .development,
            baseUrl: URL(
                string: "http://127.0.0.1:8000",
            )!,
        )
        var failedStep: String?
        var isNextTierStarted = false
        let reset = InitializationProcess.stepsTier2(
            arguments: ["--reset-local-data"],
            bundleIdentifier: "com.medical.doglyad.local",
        )
        let next = StepSet(
            sync: [SyncInitializationStep<InitializationProcess>(
                title: "Registration",
            ) { _ in
                isNextTierStarted = true
            }],
        )
        await DependencyInitializer<InitializationProcess, DependencyContainer>(
            createProcess: {
                process
            },
            stepSets: [reset, next],
            onError: { _, _, step, _ in
                failedStep = step.title
            },
        ).run()
        #expect(
            failedStep == "Local data reset",
        )
        #expect(
            !isNextTierStarted,
        )
        #expect(
            try !fixture.database.getOnBoardingCompleted(),
        )
        await store.setIsClearFailed(
            value: false,
        )
        await DependencyInitializer<InitializationProcess, DependencyContainer>(
            createProcess: {
                process
            },
            stepSets: [reset, next],
        ).run()
        #expect(
            isNextTierStarted,
        )
        #expect(
            await store.clearCount == 2,
        )
    }
}
