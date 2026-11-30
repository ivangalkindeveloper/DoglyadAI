import Combine
@testable import DoglyadAI
import DoglyadAIUI
import Foundation
import Router
import Testing

@MainActor
struct StorageConfirmationTests {
    init() {}

    @Test
    func speechModelDeletionRequiresConfirmationAndCancellationKeepsTheModel() throws {
        let container = DependencyContainer.previewable
        let router = DRouter(
            initialRoute: RouteScreen(
                type: .storage,
            ),
        )
        let model = StorageViewModel(
            container: container,
            messager: DMessager(),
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
            onClinicalDataCleared: { _ in },
        )
        model.configurePreviewSpeechModel(
            isAvailable: true,
        )
        model.onTapDeleteSpeechModel()
        #expect(
            router.sheet?.type == .storageClearSpeechModel,
        )
        _ = try #require(
            router.sheet?.arguments as? StorageClearSpeechModelArguments,
        )
        #expect(
            model.operationTask == nil && model.isSpeechModelAvailable,
        )
        router.dismissSheet()
        #expect(
            model.operationTask == nil && model.isSpeechModelAvailable,
        )
        model.configurePreviewSpeechModel(
            isAvailable: false,
        )
        model.onTapDeleteSpeechModel()
        #expect(
            router.sheet == nil,
        )
        model.onDisappear()
    }

    @Test
    func speechModelConfirmationDismissesBeforeCallingBack() {
        let container = DependencyContainer.previewable
        let router = DRouter(
            initialRoute: RouteScreen(
                type: .storage,
            ),
        )
        var confirmations = 0
        let arguments = StorageClearSpeechModelArguments(
            onConfirm: {
                #expect(
                    router.sheet == nil,
                )
                confirmations += 1
            },
        )
        router.push(
            route: RouteSheet(
                type: .storageClearSpeechModel,
                arguments: arguments,
            ),
        )
        let model = StorageClearSpeechModelViewModel(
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
        model.onTapConfirm()
        #expect(
            confirmations == 1 && router.sheet == nil,
        )
        model.onDisappear()
    }

    @Test
    func failedDeletionDoesNotClearSharedStateAndRetryNotifiesAfterCommit() async throws {
        let repository = StateReportRepository()
        var isFailure = true
        var notifications = 0
        repository.onClear = { isAll in
            #expect(
                isAll,
            )
            if isFailure {
                throw CocoaError(
                    .fileWriteUnknown,
                )
            }
        }
        let model = makeStorage(
            repository: repository,
        ) { isAll in
            #expect(
                isAll && repository.reports.isEmpty,
            )
            notifications += 1
        }
        model.onTapClearAll()
        let confirmation = try #require(
            model.router.sheet?.arguments as? StorageClearAllArguments,
        )
        model.router.dismissSheet()
        confirmation.onConfirm()
        await model.lastTask?.value
        #expect(
            model.state is StorageErrorState && notifications == 0,
        )
        isFailure = false
        model.onTapClearAll()
        let retry = try #require(
            model.router.sheet?.arguments as? StorageClearAllArguments,
        )
        model.router.dismissSheet()
        retry.onConfirm()
        await model.lastTask?.value
        #expect(
            model.state is StorageInitialState && notifications == 1,
        )
        model.onDisappear()
    }

    @Test
    func closingStorageDuringDeletionStillCleansSharedState() async throws {
        let repository = StateReportRepository()
        var continuation: CheckedContinuation<Void, Never>?
        var notifications = 0
        repository.onClear = { _ in
            await withCheckedContinuation {
                continuation = $0
            }
        }
        let model = makeStorage(
            repository: repository,
        ) { _ in
            notifications += 1
        }
        model.onTapClearAll()
        let confirmation = try #require(
            model.router.sheet?.arguments as? StorageClearAllArguments,
        )
        model.router.dismissSheet()
        confirmation.onConfirm()
        let operation = model.lastTask
        for _ in 0 ..< 100 where continuation == nil {
            await Task.yield()
        }
        let pending = try #require(
            continuation,
        )
        model.onTapBack()
        model.onDisappear()
        pending.resume()
        await operation?.value
        #expect(
            notifications == 1,
        )
        #expect(
            model.router.path.isEmpty,
        )
    }

    @Test
    func onlyFullDeletionResetsSharedPreferences() async {
        let root = UltrasoundRootViewModel(
            container: DependencyContainer.previewable,
        )
        root.userEmail = "synthetic@example.test"
        root.isNeedPatientConsent = false
        root.isRecommendationsIncluded = false
        root.isPhotoRemarks = false
        root.isDescriptionRemarks = false
        await root.onClinicalDataCleared(
            isAll: false,
        )
        #expect(
            root.userEmail == "synthetic@example.test" && !root.isNeedPatientConsent,
        )
        await root.onClinicalDataCleared(
            isAll: true,
        )
        #expect(
            root.userEmail == nil && root.isNeedPatientConsent,
        )
        #expect(
            root.isRecommendationsIncluded && root.isPhotoRemarks && root.isDescriptionRemarks,
        )
        #expect(
            root.transcriberType == .whisperKit && root.transcriptParserType == .server,
        )
    }

    private func makeStorage(
        repository: StateReportRepository,
        onClinicalDataCleared: @escaping (Bool) async -> Void,
    ) -> StorageViewModel {
        let container = makeStateTestContainer(
            reportRepository: repository,
            draftRepository: StateDraftRepository(),
        )
        let router = DRouter(
            initialRoute: RouteScreen(
                type: .scan,
            ),
        )
        router.push(
            route: RouteScreen(
                type: .storage,
            ),
        )
        return StorageViewModel(
            container: container,
            messager: DMessager(),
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
            onClinicalDataCleared: onClinicalDataCleared,
        )
    }
}
