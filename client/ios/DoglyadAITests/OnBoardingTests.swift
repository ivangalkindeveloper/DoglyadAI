import Combine
@testable import DoglyadAI
@testable import DoglyadAINetwork
@testable import DoglyadAIUI
import Foundation
@testable import Router
import Testing

@MainActor
struct OnBoardingTests {
    init() {}

    @Test
    func completionHandlesEveryFailureAndRetries() async {
        for error: Error in [DHttpApiError(), DHttpConnectionError(), CocoaError(
            .fileWriteUnknown,
        )] {
            let backend = SubscriptionTestBackendRepository()
            backend.onFetchStatus = {
                throw error
            }
            let fixture = Fixture(
                backend: backend,
            )
            fixture.model.emit(
                newState: OnBoardingFinalState(),
            )
            fixture.model.onPressedNext()
            await fixture.model.operationTask?.value
            #expect(
                fixture.model.state is OnBoardingErrorState,
            )
            #expect(
                fixture.messager.message != nil,
            )
            #expect(
                fixture.router.rootRoute.type == .onBoarding,
            )
            backend.onFetchStatus = nil
            fixture.model.onPressedNext()
            await fixture.model.operationTask?.value
            #expect(
                fixture.router.rootRoute.type == .subscriptionPaywall,
            )
            fixture.model.onDisappear()
        }
    }

    @Test
    func cancelledCompletionCannotPublishSubscriptionOrNavigate() async throws {
        let backend = SubscriptionTestBackendRepository()
        backend.isAccessAvailable = true
        var response: CheckedContinuation<Void, Never>?
        backend.onFetchStatus = {
            await withCheckedContinuation {
                response = $0
            }
        }
        var updates = 0
        let fixture = Fixture(
            backend: backend,
            onSubscriptionStatusUpdated: { _ in
                updates += 1
            },
        )
        defer {
            response?.resume()
            fixture.model.onDisappear()
        }
        fixture.model.emit(
            newState: OnBoardingFinalState(),
        )
        fixture.model.onPressedNext()
        let operation = fixture.model.operationTask
        let deadline = ContinuousClock.now + .seconds(
            5,
        )
        while response == nil, ContinuousClock.now < deadline {
            try await Task.sleep(
                for: .milliseconds(
                    5,
                ),
            )
        }
        let pending = try #require(
            response,
        )
        fixture.model.onPressedBack()
        response = nil
        pending.resume()
        await operation?.value
        #expect(
            updates == 0,
        )
        #expect(
            fixture.model.state is OnBoardingExaminationTypeState,
        )
        #expect(
            fixture.router.rootRoute.type == .onBoarding,
        )
        #expect(
            fixture.messager.message == nil,
        )
    }

    @Test
    func delayedExaminationChoiceCannotReplaceThePageAfterBack() async throws {
        let repository = StateReportRepository()
        var response: CheckedContinuation<Void, Never>?
        repository.onSelectionSave = {
            await withCheckedContinuation {
                response = $0
            }
        }
        let fixture = Fixture(
            repository: repository,
        )
        defer {
            response?.resume()
            fixture.model.onDisappear()
        }
        fixture.model.emit(
            newState: OnBoardingExaminationTypeState(),
        )
        fixture.model.onPressedNext()
        let arguments = try #require(
            fixture.router.sheet?.arguments as? SelectUltrasoundExaminationTypeArguments,
        )
        let selection = Task {
            try await arguments.onSelected(
                fixture.container.ultrasoundExaminationTypeDefault,
            )
        }
        let deadline = ContinuousClock.now + .seconds(
            5,
        )
        while response == nil, ContinuousClock.now < deadline {
            try await Task.sleep(
                for: .milliseconds(
                    5,
                ),
            )
        }
        let pending = try #require(
            response,
        )
        fixture.model.onPressedBack()
        response = nil
        pending.resume()
        try await selection.value
        #expect(
            fixture.model.state is OnBoardingLegalState,
        )
        #expect(
            repository.selectionSaveCount == 1,
        )
    }

    @MainActor
    private struct Fixture {
        let container: DependencyContainer
        let router: DRouter
        let messager: DMessager
        let model: OnBoardingViewModel

        init(
            repository: StateReportRepository? = nil,
            backend: SubscriptionTestBackendRepository? = nil,
            onSubscriptionStatusUpdated: @escaping (SubscriptionStatus?) -> Void = { _ in },
        ) {
            let container = makeStateTestContainer(
                reportRepository: repository ?? StateReportRepository(),
                draftRepository: StateDraftRepository(),
                subscriptionBackendRepository: backend ?? SubscriptionTestBackendRepository(),
            )
            let router = DRouter(
                initialRoute: RouteScreen(
                    type: .onBoarding,
                ),
            )
            let messager = DMessager()
            self.container = container
            self.router = router
            self.messager = messager
            model = OnBoardingViewModel(
                container: container,
                messager: messager,
                router: router,
                getSubscriptionStatus: {
                    nil
                },
                observeSubscriptionStatus: { _ in
                    AnyCancellable {}
                },
                onSubscriptionStatusUpdated: onSubscriptionStatusUpdated,
                getSettingsAI: {
                    container.initialSettingsAI
                },
                onRefreshSubscriptionStatus: {},
            )
        }
    }
}
