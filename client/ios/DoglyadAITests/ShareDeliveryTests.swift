import Combine
@testable import DoglyadAI
@testable import DoglyadAINetwork
@testable import DoglyadAIUI
import Foundation
import Router
import Testing

@MainActor
struct ShareDeliveryTests {
    init() {}

    @Test
    func deliveryCapturesTheReportAndRejectsDuplicateActions() async throws {
        var continuation: CheckedContinuation<Void, Never>?
        var requests: [ReportEmail] = []
        let repository = ReportEmailRepository(
            wrapped: DependencyContainer.previewable.userSettingsRepository,
        ) { email in
            requests.append(
                email,
            )
            await withCheckedContinuation {
                continuation = $0
            }
        }
        let model = makeModel(
            repository: repository,
        )
        model.onAppear()
        model.onTapUserEmail()
        model.onTapUserEmail()
        for _ in 0 ..< 100 where continuation == nil {
            await Task.yield()
        }
        let pending = try #require(
            continuation,
        )
        #expect(
            requests.count == 1,
        )
        #expect(
            model.state is ShareLoadingState,
        )
        #expect(
            requests[
                0,
            ].body == model.shareMessage,
        )
        #expect(
            requests[
                0,
            ].recipientEmail == "doctor@example.com",
        )
        let operation = model.lastTask
        model.onTapCopy()
        model.onTapEmail()
        #expect(
            model.state is ShareLoadingState,
        )
        pending.resume()
        await operation?.value
        #expect(
            model.state is ShareInitialState,
        )
        model.onDisappear()
    }

    @Test
    func typedConnectionErrorRetainsTheReportAndRetriesOnlyDelivery() async {
        var count = 0
        let repository = ReportEmailRepository(
            wrapped: DependencyContainer.previewable.userSettingsRepository,
        ) { _ in
            count += 1
            if count == 1 {
                throw DHttpConnectionError()
            }
        }
        let model = makeModel(
            repository: repository,
        )
        let report = model.report
        model.onAppear()
        model.onTapUserEmail()
        await model.lastTask?.value
        #expect(
            model.state is ShareErrorState,
        )
        #expect(
            model.report == report,
        )
        model.onTapUserEmail()
        await model.lastTask?.value
        #expect(
            count == 2,
        )
        #expect(
            model.state is ShareInitialState,
        )
        #expect(
            model.report == report,
        )
        model.onDisappear()
    }

    @Test
    func cancelledDeliveryCannotReplaceTheRestoredPresentation() async throws {
        var continuation: CheckedContinuation<Void, Never>?
        let repository = ReportEmailRepository(
            wrapped: DependencyContainer.previewable.userSettingsRepository,
        ) { _ in
            await withCheckedContinuation {
                continuation = $0
            }
        }
        let model = makeModel(
            repository: repository,
        )
        model.onAppear()
        model.onTapUserEmail()
        let operation = model.lastTask
        for _ in 0 ..< 100 where continuation == nil {
            await Task.yield()
        }
        let pending = try #require(
            continuation,
        )
        model.onDisappear()
        model.onAppear()
        let restored = model.state
        #expect(
            restored is ShareInitialState,
        )
        pending.resume()
        await operation?.value
        #expect(
            model.state === restored,
        )
        model.onDisappear()
    }

    private func makeModel(
        repository: ReportEmailRepository,
    ) -> ShareViewModel {
        let container = makeStateTestContainer(
            reportRepository: StateReportRepository(),
            draftRepository: StateDraftRepository(),
            userSettingsRepository: repository,
        )
        let status = SubscriptionStatus(
            planId: "pro_monthly",
            type: .pro,
            entitlement: SubscriptionEntitlement(
                requestCountPerDay: 20,
                formCompletionViaMicrophone: .available,
                sendingReportByEmail: .available,
                settingsAI: .available,
            ),
            availableCountPerDay: 17,
        )
        return ShareViewModel(
            container: container,
            messager: DMessager(),
            router: DRouter(
                initialRoute: RouteScreen(
                    type: .scan,
                ),
            ),
            arguments: ShareArguments(
                report: UltrasoundExaminationReportPreviewFactory.makeReport(),
            ),
            getSubscriptionStatus: {
                status
            },
            observeSubscriptionStatus: { _ in
                AnyCancellable {}
            },
            onSubscriptionStatusUpdated: { _ in },
            getSettingsAI: {
                container.initialSettingsAI
            },
            onRefreshSubscriptionStatus: {},
            getUserEmail: {
                "doctor@example.com"
            },
        )
    }
}
