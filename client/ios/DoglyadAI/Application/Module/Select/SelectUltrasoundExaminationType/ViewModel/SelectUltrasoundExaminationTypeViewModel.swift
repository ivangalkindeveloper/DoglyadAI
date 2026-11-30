import Combine
import DoglyadAIUI
import Foundation

@MainActor
final class SelectUltrasoundExaminationTypeViewModel: DModuleViewModel<any SelectUltrasoundExaminationTypeStateProtocol> {
    private let typesById: [String: UltrasoundExaminationType]
    private let groups: [UltrasoundExaminationTypeGroup]
    private let messager: DMessager?
    private let arguments: SelectUltrasoundExaminationTypeArguments?
    private(set) var recentTypesReadTask: Task<Void, Never>?
    private(set) var recentTypeRecordTask: Task<Void, Never>?

    init(
        container: DependencyContainer,
        messager: DMessager? = nil,
        router: DRouter,
        getSubscriptionStatus: @escaping () -> SubscriptionStatus?,
        observeSubscriptionStatus: @escaping (@escaping (SubscriptionStatus?) -> Void) -> AnyCancellable,
        onSubscriptionStatusUpdated: @escaping (SubscriptionStatus?) -> Void,
        getSettingsAI: @escaping () -> SettingsAI,
        onRefreshSubscriptionStatus: @escaping () async -> Void,
        arguments: SelectUltrasoundExaminationTypeArguments?,
    ) {
        typesById = container.ultrasoundExaminationTypesById
        groups = container.ultrasoundExaminationTypeGroups

        self.messager = messager
        self.arguments = arguments

        super.init(
            state: SelectUltrasoundExaminationTypeContentState(
                currentValue: arguments?.currentValue,
            ),
            container: container,
            router: router,
            getSubscriptionStatus: getSubscriptionStatus,
            observeSubscriptionStatus: observeSubscriptionStatus,
            getSettingsAI: getSettingsAI,
            onRefreshSubscriptionStatus: onRefreshSubscriptionStatus,
            onSubscriptionStatusUpdated: onSubscriptionStatusUpdated,
            analyticsDestination: .bottomSheet(
                .selectUltrasoundExaminationType,
            ),
            analyticsParameters: AnalyticsParameters(
                values: [
                    .hasCurrentValue: .bool(
                        arguments?.currentValue != nil,
                    ),
                ],
            ),
        )
    }

    var sections: [SelectUltrasoundExaminationTypeSection] {
        let recentTypes = state.recentTypeIds.compactMap {
            typesById[
                $0,
            ]
        }
        let recentSections: [SelectUltrasoundExaminationTypeSection] = if recentTypes.isEmpty {
            []
        } else {
            [
                SelectUltrasoundExaminationTypeSection(
                    id: "recent",
                    title: l10n[
                        .ultrasoundExaminationTypeRecentGroupTitle,
                    ],
                    types: recentTypes,
                ),
            ]
        }

        let configuredSections = groups.map { group in
            SelectUltrasoundExaminationTypeSection(
                id: group.id,
                title: group.localizedTitle,
                types: group.examinationTypes,
            )
        }
        return recentSections + configuredSections
    }

    func isSelected(
        type: UltrasoundExaminationType,
    ) -> Bool {
        state.currentValue == type
    }

    override func onInit() {
        recentTypesReadTask = Task { [weak self] in
            guard let self else {
                return
            }
            do {
                let ids = try await container.ultrasoundReportRepository.getRecentExaminationTypeIds()
                guard !Task.isCancelled else {
                    return
                }
                emit(
                    newState: state.copyWith(
                        recentTypeIds: ids,
                        currentValue: nil,
                    ),
                )
            } catch {}
        }
    }

    override func onDisappear() {
        super.onDisappear()
        recentTypesReadTask?.cancel()
        recentTypesReadTask = nil
    }

    func onTypeTap(
        type: UltrasoundExaminationType,
    ) {
        analytics.buttonTapped(
            button: .selectUltrasoundExaminationType,
        )
        performLocalOperation {
            try await self.arguments?.onSelected(
                type,
            )
        } onSuccess: { _ in
            self.recentTypesReadTask?.cancel()

            self.recentTypeRecordTask = Task { [weak self] in
                guard let self else {
                    return
                }
                do {
                    try Task.checkCancellation()
                    try await container.ultrasoundReportRepository.recordRecentExaminationTypeId(
                        id: type.id,
                    )
                } catch {}
            }
            self.emit(
                newState: self.state.copyWith(
                    recentTypeIds: nil,
                    currentValue: .some(
                        type,
                    ),
                ),
            )
            self.coordinator.dismissSheet()
        } onFailure: { _ in
            self.messager?.showUnknownError(
                l10n: self.container.l10n,
            )
        }
    }
}
