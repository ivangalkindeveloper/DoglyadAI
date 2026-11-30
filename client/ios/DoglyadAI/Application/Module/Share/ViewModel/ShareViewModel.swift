import Combine
import DoglyadAINetwork
import DoglyadAIUI
import Foundation
import Handler
import NestedObservableObject
import Router
import UIKit

@MainActor
final class ShareViewModel: DModuleViewModel<any ShareStateProtocol> {
    let report: UltrasoundExaminationReport
    let userEmail: String?
    private let examinationTypesById: [String: UltrasoundExaminationType]
    private let messager: DMessager

    init(
        container: DependencyContainer,
        messager: DMessager,
        router: DRouter,
        arguments: ShareArguments,
        getSubscriptionStatus: @escaping () -> SubscriptionStatus?,
        observeSubscriptionStatus: @escaping (@escaping (SubscriptionStatus?) -> Void) -> AnyCancellable,
        onSubscriptionStatusUpdated: @escaping (SubscriptionStatus?) -> Void,
        getSettingsAI: @escaping () -> SettingsAI,
        onRefreshSubscriptionStatus: @escaping () async -> Void,
        getUserEmail: @escaping () -> String?,
    ) {
        report = (arguments.report)
        userEmail = getUserEmail()

        examinationTypesById = container.ultrasoundExaminationTypesById
        self.messager = messager

        super.init(
            state: ShareInitialState(),
            container: container,
            router: router,
            getSubscriptionStatus: getSubscriptionStatus,
            observeSubscriptionStatus: observeSubscriptionStatus,
            getSettingsAI: getSettingsAI,
            onRefreshSubscriptionStatus: onRefreshSubscriptionStatus,
            onSubscriptionStatusUpdated: onSubscriptionStatusUpdated,
            analyticsDestination: .bottomSheet(
                .share,
            ),
        )
    }

    var userEmailButtonTitle: LocalizedStringResource {
        l10n.resource(
            key: .shareWorkEmailButton,
            values: [.prefix: l10n.text(
                key: .buttonSendToEmail,
            ), .email: userEmail ?? ""],
        )
    }

    private var subject: String {
        report.shareSubject(
            examinationTypesById: examinationTypesById,
            l10n: l10n,
        )
    }

    var shareMessage: String {
        report.shareMessage(
            l10n: l10n,
        )
    }

    override func onReappear() {
        switch state {
        case _ as ShareLoadingState:
            if operationTask == nil {
                emit(
                    newState: ShareInitialState(),
                )
            }
        default: break
        }
    }

    func onTapBack() {
        cancelOperationTask()
        coordinator.dismissSheet()
    }

    func onTapUserEmail() {
        guard operationTask == nil else {
            return
        }
        switch state {
        case _ as ShareLoadingState: return;
        default: break
        }
        analytics.buttonTapped(
            button: .shareUserEmail,
            parameters: AnalyticsParameters(
                values: [
                    .hasCurrentValue: .bool(
                        self.userEmail != nil,
                    ),
                ],
            ),
        )
        guard let userEmail else {
            return
        }
        coordinator.run(
            feature: .sendingReportByEmail,
            isSheetDismissedOnSubscriptionPaywall: true,
        ) {
            self.sendReportEmail(
                to: userEmail,
            )
        }
    }

    func onTapEmail() {
        switch state {
        case _ as ShareLoadingState: return;
        default: break
        }
        analytics.buttonTapped(
            button: .shareCustomEmail,
        )
        coordinator.run(
            feature: .sendingReportByEmail,
            isSheetDismissedOnSubscriptionPaywall: true,
        ) {
            self.coordinator.dismissSheet()
            UIApplication.openMail(
                subject: self.subject,
                body: self.shareMessage,
            )
        }
    }

    func onTapCopy() {
        switch state {
        case _ as ShareLoadingState: return;
        default: break
        }
        analytics.buttonTapped(
            button: .shareCopy,
        )
        coordinator.dismissSheet()
        UIApplication.pasteboard(
            string: shareMessage,
        )
        messager.show(
            type: .success,
            title: container.l10n[
                .shareExaminationCopyMessageTitle,
            ],
            description: container.l10n[
                .shareExaminationCopyMessageDescription,
            ],
        )
    }

    private func sendReportEmail(
        to userEmail: String,
    ) {
        guard operationTask == nil else {
            return
        }
        switch state {
        case _ as ShareLoadingState: return
        default: break
        }
        emit(
            newState: ShareLoadingState(),
        )
        let ultrasoundConfig = container.applicationConfig.ultrasound
        performLocalOperation {
            try await self.container.userSettingsRepository.sendEmail(
                email: self.report.makeEmail(
                    recipientEmail: userEmail,
                    examinationTypesById: self.container.ultrasoundExaminationTypesById,
                    scanPhotoEncodingOptions: ScanPhotoEncodingOptions(
                        resizeMaxDimension: ultrasoundConfig.scanPhotoResizeMaxDimension,
                        compressionQuality: ultrasoundConfig.scanPhotoCompressionQuality,
                    ),
                    l10n: self.container.l10n,
                ),
            )
        } onSuccess: { _ in
            self.emit(
                newState: ShareInitialState(),
            )
            self.coordinator.dismissSheet()
            self.messager.show(
                type: .success,
                title: self.container.l10n[
                    .shareUserEmailSuccessMessageTitle,
                ],
                description: self.container.l10n[
                    .shareUserEmailSuccessMessageDescription,
                ],
            )
        } onFailure: { error in
            self.emit(
                newState: ShareErrorState(
                    error: error,
                ),
            )
            self.messager.showUnknownError(
                l10n: self.container.l10n,
            )
        }
    }
}
