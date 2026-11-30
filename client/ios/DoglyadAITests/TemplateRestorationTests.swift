import Combine
@testable import DoglyadAI
@testable import DoglyadAIUI
import Foundation
import Router
import Testing

@MainActor
struct TemplateRestorationTests {
    init() {}

    @Test
    func delayedReadKeepsTextTypedAndClearedAndRestoresUntouchedContent() async throws {
        let repository = DesignTemplateRepository(
            template: ModulePreviewFactory.template,
        )
        repository.isReadFailed = false
        var continuation: CheckedContinuation<Void, Never>?
        repository.onRead = {
            await withCheckedContinuation {
                continuation = $0
            }
        }
        let model = makeModel(
            repository: repository,
        )
        model.onAppear()
        let operation = model.lastTask
        for _ in 0 ..< 100 where continuation == nil {
            await Task.yield()
        }
        let pending = try #require(
            continuation,
        )
        model.nameTextController.setText(
            proposedValue: "Typed",
        )
        model.nameTextController.setText(
            proposedValue: "",
        )
        pending.resume()
        await operation?.value
        #expect(
            model.nameTextController.text.isEmpty,
        )
        #expect(
            model.templateTextController.text == repository.template.content,
        )
        #expect(
            model.state is TemplateEditInitialState,
        )
        model.onDisappear()
    }

    @Test
    func retryKeepsTextTypedAndClearedAfterAnInitializationFailure() async {
        let repository = DesignTemplateRepository(
            template: ModulePreviewFactory.template,
        )
        let model = makeModel(
            repository: repository,
        )
        model.onAppear()
        await model.lastTask?.value
        #expect(
            model.state is TemplateEditInitializationErrorState,
        )
        model.nameTextController.setText(
            proposedValue: "Typed after failure",
        )
        model.nameTextController.setText(
            proposedValue: "",
        )
        repository.isReadFailed = false
        model.onTapRetryInitialization()
        await model.lastTask?.value
        #expect(
            model.nameTextController.text.isEmpty,
        )
        #expect(
            model.templateTextController.text == repository.template.content,
        )
        #expect(
            model.state is TemplateEditInitialState,
        )
        model.onDisappear()
    }

    @Test
    func reappearanceRestartsCancelledReadAndRejectsTheOldCompletion() async throws {
        let repository = DesignTemplateRepository(
            template: ModulePreviewFactory.template,
        )
        repository.isReadFailed = false
        var continuations: [CheckedContinuation<Void, Never>] = []
        repository.onRead = {
            await withCheckedContinuation {
                continuations.append(
                    $0,
                )
            }
        }
        let model = makeModel(
            repository: repository,
        )
        model.onAppear()
        let oldOperation = model.lastTask
        for _ in 0 ..< 100 where continuations.count < 1 {
            await Task.yield()
        }
        #expect(
            continuations.count == 1,
        )
        model.onDisappear()
        model.onAppear()
        let freshOperation = model.lastTask
        for _ in 0 ..< 100 where continuations.count < 2 {
            await Task.yield()
        }
        guard continuations.count == 2 else {
            Issue.record(
                "Both reads must start",
            )
            return
        }
        continuations[
            0,
        ].resume()
        await oldOperation?.value
        #expect(
            model.templateTextController.text.isEmpty,
        )
        continuations[
            1,
        ].resume()
        await freshOperation?.value
        #expect(
            model.templateTextController.text == repository.template.content,
        )
        model.onDisappear()
    }

    private func makeModel(
        repository: DesignTemplateRepository,
    ) -> TemplateEditViewModel {
        let container = makeStateTestContainer(
            reportRepository: StateReportRepository(),
            draftRepository: StateDraftRepository(),
            templateRepository: repository,
        )
        return TemplateEditViewModel(
            container: container,
            router: DRouter(
                initialRoute: RouteScreen(
                    type: .scan,
                ),
            ),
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
            messager: DMessager(),
            arguments: TemplateEditArguments(
                templateId: repository.template.id,
            ),
            onSaveTemplate: { _ in },
            onDeleteTemplate: { _ in },
        )
    }
}
