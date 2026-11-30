import Combine
@testable import DoglyadAI
@testable import DoglyadAIUI
import Foundation
import Router
import Testing

@MainActor
struct ReportDetailBehaviorTests {
    init() {}

    @Test
    func repeatKeepsOriginalUntilGenerationSucceedsAndRejectsDuplicateActions() async throws {
        let backend = SubscriptionTestBackendRepository()
        backend.isAccessAvailable = true
        let original = UltrasoundExaminationReportPreviewFactory.makeReport()
        let candidate = original.replacingModelReport(
            model: UltrasoundExaminationModelReport(
                date: original.date,
                modelId: "next",
                description: "",
                conclusion: "",
                recommendations: nil,
                generation: UltrasoundReportGeneration(
                    status: .generating,
                ),
            ),
            isNewAttempt: true,
        )
        var starts = 0
        var request: UltrasoundExaminationRequest?
        var continuation: CheckedContinuation<Void, Never>?
        let model = makeModel(
            backend: backend,
            report: original,
        ) { input, previous in
            starts += 1
            request = input
            #expect(
                previous == original,
            )
            await withCheckedContinuation {
                continuation = $0
            }
            return candidate
        }
        model.onAppear()
        model.onTapRepeatScan()
        model.onTapRepeatScan()
        for _ in 0 ..< 100 where continuation == nil {
            await Task.yield()
        }
        let pending = try #require(
            continuation,
        )
        #expect(
            starts == 1 && backend.statusRequestCount == 1,
        )
        #expect(
            model.state is ReportDetailGenerationLoadingState,
        )
        #expect(
            model.report == original,
        )
        #expect(
            request?.template == ModulePreviewFactory.template.content,
        )
        model.onTapShare()
        model.onTapSettingsAI()
        model.onTapNeuralModelSelection()
        #expect(
            model.router.sheet == nil && model.router.path.isEmpty,
        )
        let operation = model.lastTask
        pending.resume()
        await operation?.value
        #expect(
            model.report == candidate,
        )
        #expect(
            model.state is ReportDetailContentState,
        )
        let received = try #require(
            model.router.sheet?.arguments as? ReportReceivedArguments,
        )
        #expect(
            !received.isReportNavigationAvailable && received.report == candidate,
        )
        model.onDisappear()
    }

    @Test
    func failureRetainsTheReportAndExplicitRetryCanComplete() async {
        let backend = SubscriptionTestBackendRepository()
        backend.isAccessAvailable = true
        let original = UltrasoundExaminationReportPreviewFactory.makeReport()
        var starts = 0
        let model = makeModel(
            backend: backend,
            report: original,
        ) { _, previous in
            starts += 1
            if starts == 1 {
                throw URLError(
                    .notConnectedToInternet,
                )
            }
            return previous
        }
        model.onAppear()
        model.onTapRepeatScan()
        await model.lastTask?.value
        #expect(
            model.state is ReportDetailErrorState && model.report == original,
        )
        #expect(
            model.router.sheet == nil,
        )
        model.onTapRepeatScan()
        await model.lastTask?.value
        #expect(
            starts == 2 && model.state is ReportDetailContentState,
        )
        #expect(
            model.router.sheet?.type == .reportReceived,
        )
        model.onDisappear()
    }

    @Test
    func cancelledGenerationDoesNotOpenItsSheetAfterReappearance() async throws {
        let backend = SubscriptionTestBackendRepository()
        backend.isAccessAvailable = true
        let original = UltrasoundExaminationReportPreviewFactory.makeReport()
        var continuation: CheckedContinuation<Void, Never>?
        let model = makeModel(
            backend: backend,
            report: original,
        ) { _, previous in
            await withCheckedContinuation {
                continuation = $0
            }
            return previous
        }
        model.coordinator.screen(
            screen: .reportDetail,
            arguments: ReportDetailArguments(
                report: original,
            ),
        )
        model.onAppear()
        model.onTapRepeatScan()
        let operation = model.lastTask
        for _ in 0 ..< 100 where continuation == nil {
            await Task.yield()
        }
        let pending = try #require(
            continuation,
        )
        model.onTapBack()
        model.onDisappear()
        model.onAppear()
        let restored = model.state
        #expect(
            restored is ReportDetailContentState,
        )
        pending.resume()
        await operation?.value
        #expect(
            model.state === restored && model.report == original,
        )
        #expect(
            model.router.sheet == nil,
        )
        model.onDisappear()
    }

    @Test
    func generatingReportReopensItsSheetWithoutStartingAnotherRequest() {
        let backend = SubscriptionTestBackendRepository()
        let original = UltrasoundExaminationReportPreviewFactory.makeReport()
        let report = original.replacingModelReport(
            model: UltrasoundExaminationModelReport(
                date: original.date,
                modelId: "test",
                description: "Partial",
                conclusion: "",
                recommendations: nil,
                generation: UltrasoundReportGeneration(
                    status: .generating,
                ),
            ),
        )
        let model = makeModel(
            backend: backend,
            report: report,
        ) { _, previous in
            Issue.record(
                "An existing generation must not restart",
            )
            return previous
        }
        model.onTapRepeatScan()
        #expect(
            backend.statusRequestCount == 0,
        )
        #expect(
            model.router.sheet?.type == .reportReceived,
        )
    }

    private func makeModel(
        backend: SubscriptionTestBackendRepository,
        report: UltrasoundExaminationReport,
        onStart: @escaping (UltrasoundExaminationRequest, UltrasoundExaminationReport) async throws -> UltrasoundExaminationReport,
    ) -> ReportDetailViewModel {
        let container = makeStateTestContainer(
            reportRepository: StateReportRepository(),
            draftRepository: StateDraftRepository(),
            subscriptionBackendRepository: backend,
        )
        return ReportDetailViewModel(
            container: container,
            messager: DMessager(),
            router: DRouter(
                initialRoute: RouteScreen(
                    type: .scan,
                ),
            ),
            initialReport: report,
            getSubscriptionStatus: {
                backend.status
            },
            observeSubscriptionStatus: { _ in
                AnyCancellable {}
            },
            onSubscriptionStatusUpdated: { _ in },
            getSettingsAI: {
                container.initialSettingsAI
            },
            onRefreshSubscriptionStatus: {},
            observeExaminationChanges: { _ in
                AnyCancellable {}
            },
            getSelectedTemplate: {
                ModulePreviewFactory.template
            },
            getNeuralModel: {
                container.ultrasoundExaminationNeuralModelDefault
            },
            onNeuralModelSelected: { _ in },
            currentReport: {
                $0
            },
            observeReports: { _ in
                AnyCancellable {}
            },
            onStartReportGeneration: onStart,
        )
    }
}
