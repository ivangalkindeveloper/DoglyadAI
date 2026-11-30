import Combine
@testable import DoglyadAI
import DoglyadAIUI
import Foundation
import Router
import Testing

@MainActor
struct HistoryLifecycleTests {
    init() {}

    @Test
    func reportObservationStopsAndRestartsWithoutDuplicateSubscriptions() async {
        let fixture = Fixture()
        fixture.model.onAppear()
        await fixture.model.lastTask?.value
        #expect(
            fixture.activeObservations == 1,
        )
        fixture.model.onAppear()
        #expect(
            fixture.activeObservations == 1,
        )
        fixture.model.onDisappear()
        #expect(
            fixture.activeObservations == 0,
        )
        fixture.model.onAppear()
        #expect(
            fixture.activeObservations == 1,
        )
        fixture.subject.send(
            ModulePreviewFactory.report,
        )
        #expect(
            fixture.model.sections.flatMap(
                \.reports,
            ).count == 1,
        )
        fixture.model.onDisappear()
        #expect(
            fixture.activeObservations == 0,
        )
    }

    @Test(
        arguments: [UltrasoundReportGenerationStatus.interrupted, .failed, .cancelled, .completed],
    )
    func inactiveGenerationOpensDetailsWithoutResuming(
        status: UltrasoundReportGenerationStatus,
    ) async {
        let fixture = Fixture()
        var response = ModulePreviewFactory.report.actualModelReport
        response.generation.status = status
        response.generation.sequence = 1
        let report = ModulePreviewFactory.report.replacingModelReport(
            model: response,
        )
        fixture.model.onTapReport(
            value: report,
        )
        #expect(
            fixture.router.path.count == 1,
        )
        #expect(
            fixture.router.sheet == nil,
        )
        #expect(
            fixture.repository.generationCount == 0,
        )
    }

    @MainActor
    private final class Fixture {
        let repository: StateReportRepository
        let subject: PassthroughSubject<UltrasoundExaminationReport, Never>
        let router: DRouter
        private(set) var activeObservations = 0
        private(set) var model: HistoryViewModel!

        init() {
            let repository = StateReportRepository()
            let subject = PassthroughSubject<UltrasoundExaminationReport, Never>()
            let router = DRouter(
                initialRoute: RouteScreen(
                    type: .scan,
                ),
            )
            let container = makeStateTestContainer(
                reportRepository: repository,
                draftRepository: StateDraftRepository(),
            )
            self.repository = repository
            self.subject = subject
            self.router = router
            model = HistoryViewModel(
                messager: DMessager(),
                container: container,
                router: router,
                getSubscriptionStatus: {
                    nil
                },
                observeSubscriptionStatus: { _ in
                    AnyCancellable {}
                },
                onSubscriptionStatusUpdated: { _ in },
                getSettingsAI: {
                    container.initialSettingsAI
                },
                onRefreshSubscriptionStatus: {},
                currentReport: {
                    $0
                },
                observeReports: { [weak self] observer in
                    self?.activeObservations += 1
                    let subscription = subject.sink(
                        receiveValue: observer,
                    )
                    return AnyCancellable { [weak self] in
                        subscription.cancel()
                        self?.activeObservations -= 1
                    }
                },
            )
        }
    }
}
