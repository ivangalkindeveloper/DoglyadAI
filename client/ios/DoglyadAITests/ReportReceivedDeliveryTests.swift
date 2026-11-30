import Combine
@testable import DoglyadAI
@testable import DoglyadAINetwork
@testable import DoglyadAIUI
import Foundation
import Router
import Testing
import UIKit

@MainActor
struct ReportReceivedDeliveryTests {
    init() {}

    @Test
    func fixedDeliveryPreviewsRetainTheirStateAcrossAppearanceCallbacks() {
        for scenario in [ReportReceivedPreviewFactory.Scenario.sendingEmail, .deliveryFailed] {
            let model = ReportReceivedPreviewFactory.makeViewModel(
                scenario: scenario,
                container: DependencyContainer.previewable,
                messager: DMessager(),
                router: DRouter(
                    initialRoute: RouteScreen(
                        type: .scan,
                    ),
                ),
            )
            let snapshot = model.state
            model.onAppear()
            model.onAppear()
            model.onDisappear()
            model.onAppear()
            #expect(
                model.state === snapshot,
            )
            #expect(
                model.lastTask == nil,
            )
            model.onDisappear()
        }
    }

    @Test
    func deliveryRetainsObservedUpdatesAndBlocksDuplicateActions() async throws {
        let initial = UltrasoundExaminationReportPreviewFactory.makeReport()
        let changes = PassthroughSubject<UltrasoundExaminationReport, Never>()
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
            report: initial,
            changes: changes,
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
            model.state is ReportReceivedLoadingState,
        )
        let updated = initial.replacingModelReport(
            model: UltrasoundExaminationModelReport(
                date: initial.date,
                modelId: "test",
                description: "Updated during delivery",
                conclusion: "Conclusion",
                recommendations: nil,
            ),
        )
        changes.send(
            updated,
        )
        model.onTapReport()
        #expect(
            model.router.path.isEmpty,
        )
        #expect(
            model.report == updated,
        )
        let operation = model.lastTask
        pending.resume()
        await operation?.value
        #expect(
            model.state is ReportReceivedContentState,
        )
        #expect(
            model.report == updated,
        )
        #expect(
            requests[
                0,
            ].recipientEmail == "doctor@example.com",
        )
        #expect(
            !requests[
                0,
            ].body.contains(
                "Updated during delivery",
            ),
        )
        model.onDisappear()
    }

    @Test
    func typedConnectionErrorRetainsContentAndCanRetryOnlyDelivery() async {
        var sends = 0
        let repository = ReportEmailRepository(
            wrapped: DependencyContainer.previewable.userSettingsRepository,
        ) { _ in
            sends += 1
            if sends == 1 {
                throw DHttpConnectionError()
            }
        }
        let initial = UltrasoundExaminationReportPreviewFactory.makeReport()
        let model = makeModel(
            repository: repository,
            report: initial,
        )
        model.onAppear()
        model.onTapUserEmail()
        await model.lastTask?.value
        #expect(
            model.state is ReportReceivedDeliveryErrorState,
        )
        #expect(
            model.report == initial,
        )
        model.onTapUserEmail()
        await model.lastTask?.value
        #expect(
            sends == 2,
        )
        #expect(
            model.state is ReportReceivedContentState,
        )
        #expect(
            model.report == initial,
        )
        model.onDisappear()
    }

    @Test
    func cancelledDeliveryCannotOverwritePresentationAfterReappearance() async throws {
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
            report: UltrasoundExaminationReportPreviewFactory.makeReport(),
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
            restored is ReportReceivedContentState,
        )
        pending.resume()
        await operation?.value
        #expect(
            model.state === restored,
        )
        model.onDisappear()
    }

    @Test
    func cancelledRetryDoesNotClearTheReplacementOperation() async throws {
        let original = UltrasoundExaminationReportPreviewFactory.makeReport()
        let initial = original.replacingModelReport(
            model: UltrasoundExaminationModelReport(
                date: original.date,
                modelId: "test",
                description: "Partial",
                conclusion: "",
                recommendations: nil,
                generation: UltrasoundReportGeneration(
                    status: .interrupted,
                ),
            ),
        )
        var continuations: [CheckedContinuation<Void, Never>] = []
        var retries = 0
        var completions = 0
        let repository = ReportEmailRepository(
            wrapped: DependencyContainer.previewable.userSettingsRepository,
        ) { _ in }
        let model = makeModel(
            repository: repository,
            report: initial,
            retryGeneration: { report in
                let attempt = retries
                retries += 1
                await withCheckedContinuation {
                    continuations.append(
                        $0,
                    )
                }
                completions += 1
                return report.replacingModelReport(
                    model: UltrasoundExaminationModelReport(
                        date: original.date,
                        modelId: "test",
                        description: "Attempt \(attempt)",
                        conclusion: "",
                        recommendations: nil,
                        generation: UltrasoundReportGeneration(
                            status: .generating,
                        ),
                    ),
                )
            },
        )
        model.onAppear()
        model.onTapRetryGeneration()
        model.onTapRetryGeneration()
        for _ in 0 ..< 100 where continuations.count < 1 {
            await Task.yield()
        }
        #expect(
            retries == 1,
        )
        model.onDisappear()
        model.onAppear()
        model.onTapRetryGeneration()
        for _ in 0 ..< 100 where continuations.count < 2 {
            await Task.yield()
        }
        #expect(
            retries == 2,
        )
        guard continuations.count == 2 else {
            Issue.record(
                "Two retries must reach the continuation",
            )
            return
        }
        continuations[
            0,
        ].resume()
        for _ in 0 ..< 100 where completions < 1 {
            await Task.yield()
        }

        for _ in 0 ..< 10 {
            await Task.yield()
        }
        #expect(
            model.report == initial,
        )
        model.onTapRetryGeneration()
        for _ in 0 ..< 10 {
            await Task.yield()
        }
        #expect(
            retries == 2,
        )
        continuations[
            1,
        ].resume()
        for _ in 0 ..< 100 where !model.isGenerating {
            await Task.yield()
        }
        #expect(
            model.actualModelReport.description == "Attempt 1",
        )
        model.onDisappear()
    }

    private func makeModel(
        repository: ReportEmailRepository,
        report: UltrasoundExaminationReport,
        changes: PassthroughSubject<UltrasoundExaminationReport, Never> = PassthroughSubject(),
        retryGeneration: ((UltrasoundExaminationReport) async throws -> UltrasoundExaminationReport)? = nil,
    ) -> ReportReceivedViewModel {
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
        return ReportReceivedViewModel(
            container: container,
            messager: DMessager(),
            router: DRouter(
                initialRoute: RouteScreen(
                    type: .scan,
                ),
            ),
            arguments: ReportReceivedArguments(
                report: report,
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
            currentReport: {
                $0
            },
            observeReports: {
                changes.sink(
                    receiveValue: $0,
                )
            },
            retryGeneration: retryGeneration ?? { _ in
                Issue.record(
                    "Delivery must not retry generation",
                )
                return report
            },
        )
    }
}
