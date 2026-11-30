import Router
import SwiftUI

final class RouterBuilder: RouterBuilderProtocol {
    init() {}

    typealias Screen = ScreenType
    typealias Sheet = SheetType
    typealias FullScreenCover = FullScreenCoverType
    typealias Content = AnyView

    func build(
        route: RouteScreen<ScreenType>,
    ) -> AnyView {
        switch route.type {
        case .newVersion:
            AnyView(
                NewVersionScreen(
                    arguments: route.arguments as? NewVersionArguments,
                ),
            )
        case .photoView:
            AnyView(
                PhotoViewScreen(
                    arguments: route.arguments as! PhotoViewArguments,
                ),
            )
        case .onBoarding:
            AnyView(
                OnBoardingScreen(
                    arguments: route.arguments as? OnBoardingArguments,
                ),
            )
        case .legalUpdate:
            AnyView(
                LegalUpdateScreen(
                    arguments: route.arguments as? LegalUpdateArguments,
                ),
            )
        case .scan:
            AnyView(
                ScanScreen(
                    arguments: route.arguments as? ScanArguments,
                ),
            )
        case .history:
            AnyView(
                HistoryScreen(
                    arguments: route.arguments as? HistoryArguments,
                ),
            )
        case .reportDetail:
            AnyView(
                ReportDetailScreen(
                    arguments: route.arguments as! ReportDetailArguments,
                ),
            )
        case .menu:
            AnyView(
                MenuScreen(
                    arguments: route.arguments as? MenuArguments,
                ),
            )
        case .settingsAI:
            AnyView(
                SettingsAIScreen(
                    arguments: route.arguments as? SettingsAIArguments,
                ),
            )
        case .templateList:
            AnyView(
                TemplateListScreen(
                    arguments: route.arguments as? TemplateListArguments,
                ),
            )
        case .readyMadeTemplateList:
            AnyView(
                ReadyMadeTemplateListScreen(
                    arguments: route.arguments as! ReadyMadeTemplateListArguments,
                ),
            )
        case .templateAdd:
            AnyView(
                TemplateAddScreen(
                    arguments: route.arguments as? TemplateAddArguments,
                ),
            )
        case .templateEdit:
            AnyView(
                TemplateEditScreen(
                    arguments: route.arguments as! TemplateEditArguments,
                ),
            )
        case .storage:
            AnyView(
                StorageScreen(
                    arguments: route.arguments as? StorageArguments,
                ),
            )
        case .workSettings:
            AnyView(
                WorkSettingsScreen(
                    arguments: route.arguments as? WorkSettingsArguments,
                ),
            )
        case .subscriptionRecovery:
            AnyView(
                SubscriptionRecoveryScreen(
                    arguments: route.arguments as? SubscriptionRecoveryArguments,
                ),
            )
        case .subscriptionManage:
            AnyView(
                SubscriptionManageScreen(
                    arguments: route.arguments as? SubscriptionManageArguments,
                ),
            )
        case .subscriptionPaywall:
            AnyView(
                SubscriptionPaywallScreen(
                    arguments: route.arguments as? SubscriptionPaywallArguments,
                ),
            )
        }
    }

    func build(
        route: RouteSheet<SheetType>,
    ) -> AnyView {
        switch route.type {
        case .importMedia:
            AnyView(
                ImportMediaBottomSheet(
                    arguments: route.arguments as! ImportMediaArguments,
                ),
            )
        case .photoRemark:
            AnyView(
                PhotoRemarkBottomSheet(
                    arguments: route.arguments as! PhotoRemarkArguments,
                ),
            )
        case .scanCamera:
            AnyView(
                ScanCameraBottomSheet(
                    arguments: route.arguments as! ScanCameraArguments,
                ),
            )
        case .selectUltrasoundExaminationType:
            AnyView(
                SelectUltrasoundExaminationTypeBottomSheet(
                    arguments: route.arguments as? SelectUltrasoundExaminationTypeArguments,
                ),
            )
        case .selectTranscriber:
            AnyView(
                SelectTranscriberBottomSheet(
                    arguments: route.arguments as! SelectTranscriberArguments,
                ),
            )
        case .selectTranscriptParser:
            AnyView(
                SelectTranscriptParserBottomSheet(
                    arguments: route.arguments as! SelectTranscriptParserArguments,
                ),
            )
        case .selectNeuralModel:
            AnyView(
                SelectNeuralModelBottomSheet(
                    arguments: route.arguments as? SelectNeuralModelArguments,
                ),
            )
        case .selectTemplate:
            AnyView(
                SelectTemplateBottomSheet(
                    arguments: route.arguments as! SelectTemplateArguments,
                ),
            )
        case .selectDateOfBirth:
            AnyView(
                SelectDateOfBirthBottomSheet(
                    arguments: route.arguments as? SelectDateOfBirthArguments,
                ),
            )
        case .scanSpeech:
            AnyView(
                ScanSpeechBottomSheet(
                    arguments: route.arguments as! ScanSpeechArguments,
                ),
            )
        case .permissionCamera:
            AnyView(
                PermissionBottomSheet(
                    arguments: PermissionArguments(
                        kind: .camera,
                    ),
                ),
            )
        case .permissionSpeech:
            AnyView(
                PermissionBottomSheet(
                    arguments: PermissionArguments(
                        kind: .speech,
                    ),
                ),
            )
        case .permissionPhotoLibrary:
            AnyView(
                PermissionBottomSheet(
                    arguments: PermissionArguments(
                        kind: .photoLibrary,
                    ),
                ),
            )
        case .photoLibraryPicker:
            AnyView(
                PhotoLibraryPickerBottomSheet(
                    arguments: route.arguments as! PhotoLibraryPickerArguments,
                ),
            )
        case .patientConsent:
            AnyView(
                PatientConsentBottomSheet(
                    arguments: route.arguments as! PatientConsentArguments,
                ),
            )
        case .reportReceived:
            AnyView(
                ReportReceivedBottomSheet(
                    arguments: route.arguments as! ReportReceivedArguments,
                ),
            )
        case .webDocument:
            AnyView(
                WebDocumentBottomSheet(
                    arguments: route.arguments as! WebDocumentArguments,
                ),
            )
        case .subscriptionAutoRenewalDisabling:
            AnyView(
                SubscriptionAutoRenewalDisablingBottomSheet(
                    arguments: route.arguments as? SubscriptionAutoRenewalDisablingArguments,
                ),
            )
        case .subscriptionChange:
            AnyView(
                SubscriptionChangeBottomSheet(
                    arguments: route.arguments as! SubscriptionChangeArguments,
                ),
            )
        case .storageClearProtocols:
            AnyView(
                StorageClearProtocolsBottomSheet(
                    arguments: route.arguments as? StorageClearProtocolsArguments,
                ),
            )
        case .storageClearSpeechModel:
            AnyView(
                StorageClearSpeechModelBottomSheet(
                    arguments: route.arguments as! StorageClearSpeechModelArguments,
                ),
            )
        case .storageClearAll:
            AnyView(
                StorageClearAllBottomSheet(
                    arguments: route.arguments as? StorageClearAllArguments,
                ),
            )
        case .templateDelete:
            AnyView(
                TemplateDeleteBottomSheet(
                    arguments: route.arguments as? TemplateDeleteArguments,
                ),
            )
        case .about:
            AnyView(
                AboutBottomSheet(
                    arguments: AboutArguments(),
                ),
            )
        case .share:
            AnyView(
                ShareBottomSheet(
                    arguments: route.arguments as! ShareArguments,
                ),
            )
        case .requestLimitExceeded:
            AnyView(
                RequestLimitExceededBottomSheet(
                    arguments: route.arguments as? RequestLimitExceededArguments,
                ),
            )
        }
    }

    func build(
        route: RouteFullScreenCover<FullScreenCoverType>,
    ) -> AnyView {
        switch route.type {}
    }
}
