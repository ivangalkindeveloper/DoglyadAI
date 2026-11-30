import Combine
@testable import DoglyadAI
import Foundation
import Router
import Testing

@MainActor
struct RepositoryOperationTests {
    init() {}

    @Test
    func failedSelectionKeepsSheetOpenAndRetryDismissesOnlyAfterSaving() async {
        let container = DependencyContainer.previewable
        let router = DRouter(
            initialRoute: RouteScreen(
                type: .scan,
            ),
        )
        let template = UltrasoundExaminationTemplate(
            ultrasoundExaminationType: container.ultrasoundExaminationTypeDefault,
            name: "Template",
            content: "Content",
        )
        var isStorageAvailable = false
        var selectedTemplate: UltrasoundExaminationTemplate?
        let arguments = SelectTemplateArguments(
            templates: [template],
            onSelected: { value in
                await Task.yield()
                guard isStorageAvailable else {
                    throw CocoaError(
                        .fileWriteUnknown,
                    )
                }
                selectedTemplate = value
            },
        )
        let model = SelectTemplateViewModel(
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
            arguments: arguments,
        )
        model.emit(
            newState: SelectTemplateContentState(
                templates: [template],
            ),
        )
        model.coordinator.sheet(
            sheet: .selectTemplate,
            arguments: arguments,
        )
        model.onTemplateTap(
            template: template,
        )
        await model.lastTask?.value
        #expect(
            selectedTemplate == nil,
        )
        #expect(
            router.sheet != nil,
        )

        isStorageAvailable = true
        model.onTemplateTap(
            template: template,
        )
        #expect(
            router.sheet != nil,
        )
        await model.lastTask?.value
        #expect(
            selectedTemplate == template,
        )
        #expect(
            router.sheet == nil,
        )
    }
}
