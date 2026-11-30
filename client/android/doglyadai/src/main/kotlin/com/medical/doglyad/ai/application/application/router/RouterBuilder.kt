package com.medical.doglyad.ai.application.router

import androidx.compose.runtime.*
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.medical.doglyad.ai.application.l10n.*
import com.medical.doglyad.ai.application.router.*
import com.medical.doglyad.ai.application.viewmodel.*
import com.medical.doglyad.ai.domain.*
import com.medical.doglyad.ai.module.about.*
import com.medical.doglyad.ai.module.history.*
import com.medical.doglyad.ai.module.importmedia.*
import com.medical.doglyad.ai.module.legalupdate.*
import com.medical.doglyad.ai.module.menu.*
import com.medical.doglyad.ai.module.newversion.*
import com.medical.doglyad.ai.module.onboarding.*
import com.medical.doglyad.ai.module.patientconsent.*
import com.medical.doglyad.ai.module.permission.*
import com.medical.doglyad.ai.module.photolibrarypicker.*
import com.medical.doglyad.ai.module.photoremark.*
import com.medical.doglyad.ai.module.photoview.*
import com.medical.doglyad.ai.module.readymadetemplatelist.*
import com.medical.doglyad.ai.module.reportdetail.*
import com.medical.doglyad.ai.module.reportreceived.*
import com.medical.doglyad.ai.module.requestlimitexceeded.*
import com.medical.doglyad.ai.module.scan.*
import com.medical.doglyad.ai.module.scancamera.*
import com.medical.doglyad.ai.module.scanspeech.*
import com.medical.doglyad.ai.module.selectdateofbirth.*
import com.medical.doglyad.ai.module.selectneuralmodel.*
import com.medical.doglyad.ai.module.selecttemplate.*
import com.medical.doglyad.ai.module.selecttranscriber.*
import com.medical.doglyad.ai.module.selecttranscriptparser.*
import com.medical.doglyad.ai.module.selectultrasoundexaminationtype.*
import com.medical.doglyad.ai.module.settingsai.*
import com.medical.doglyad.ai.module.share.*
import com.medical.doglyad.ai.module.storage.*
import com.medical.doglyad.ai.module.storageclearall.*
import com.medical.doglyad.ai.module.storageclearprotocols.*
import com.medical.doglyad.ai.module.storageclearspeechmodel.*
import com.medical.doglyad.ai.module.subscriptionautorenewaldisabling.*
import com.medical.doglyad.ai.module.subscriptionchange.*
import com.medical.doglyad.ai.module.subscriptionmanage.*
import com.medical.doglyad.ai.module.subscriptionpaywall.*
import com.medical.doglyad.ai.module.subscriptionrecovery.*
import com.medical.doglyad.ai.module.templateadd.*
import com.medical.doglyad.ai.module.templatedelete.*
import com.medical.doglyad.ai.module.templateedit.*
import com.medical.doglyad.ai.module.templatelist.*
import com.medical.doglyad.ai.module.webdocument.*
import com.medical.doglyad.ai.module.worksettings.*
import com.medical.doglyad.ai.ui.*
import io.ivangalkindeveloper.router.*
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.*

@Suppress(
    "ComposableNaming",
)
class RouterBuilder
constructor(
    private val router: DRouter,
    private val moduleStores:
        com.medical.doglyad.ai.application.viewmodel.DModuleStoreRegistry,
) :
    io.ivangalkindeveloper.router.compose.RouterBuilderProtocol<
        ScreenType,
        SheetType,
        FullScreenCoverType,
    > {
    @Composable
    override fun build(
        route: RouteScreen<ScreenType>,
    ) {
        val state by router.state.collectAsStateWithLifecycle()
        val entry = state.currentScreenEntry
        if (entry.route !== route) return
        val owner =
            remember(
                entry.key,
            ) {
                moduleStores.owner(
                    entry.key,
                )
            }
        CompositionLocalProvider(
            androidx.lifecycle.viewmodel.compose.LocalViewModelStoreOwner provides
                owner,
        ) {
            when (route.type) {
                ScreenType.photoView ->
                    PhotoViewScreen(
                        checkNotNull(
                            route.arguments
                                as? PhotoViewArguments,
                        ),
                    )
                ScreenType.newVersion ->
                    NewVersionScreen(
                        NewVersionArguments(),
                    )
                ScreenType.onBoarding ->
                    OnBoardingScreen(
                        OnBoardingArguments(),
                    )
                ScreenType.legalUpdate ->
                    LegalUpdateScreen(
                        LegalUpdateArguments(),
                    )
                ScreenType.scan ->
                    ScanScreen(
                        ScanArguments(),
                    )
                ScreenType.history ->
                    HistoryScreen(
                        HistoryArguments(),
                    )
                ScreenType.reportDetail ->
                    ReportDetailScreen(
                        checkNotNull(
                            route.arguments
                                as? ReportDetailArguments,
                        ),
                    )
                ScreenType.menu ->
                    MenuScreen(
                        MenuArguments(),
                    )
                ScreenType.settingsAI ->
                    SettingsAIScreen(
                        SettingsAIArguments(),
                    )
                ScreenType.templateList ->
                    TemplateListScreen(
                        TemplateListArguments(),
                    )
                ScreenType.readyMadeTemplateList ->
                    ReadyMadeTemplateListScreen(
                        checkNotNull(
                            route.arguments
                                as?
                                ReadyMadeTemplateListArguments,
                        ),
                    )
                ScreenType.templateAdd ->
                    TemplateAddScreen(
                        (route.arguments as? TemplateAddArguments)
                            ?: TemplateAddArguments(),
                    )
                ScreenType.templateEdit ->
                    TemplateEditScreen(
                        checkNotNull(
                            route.arguments
                                as? TemplateEditArguments,
                        ),
                    )
                ScreenType.storage ->
                    StorageScreen(
                        StorageArguments(),
                    )
                ScreenType.workSettings ->
                    WorkSettingsScreen(
                        WorkSettingsArguments(),
                    )
                ScreenType.subscriptionRecovery ->
                    SubscriptionRecoveryScreen(
                        (route.arguments as? SubscriptionRecoveryArguments)
                            ?: SubscriptionRecoveryArguments(),
                    )
                ScreenType.subscriptionManage ->
                    SubscriptionManageScreen(
                        SubscriptionManageArguments(),
                    )
                ScreenType.subscriptionPaywall ->
                    SubscriptionPaywallScreen(
                        SubscriptionPaywallArguments(),
                    )
            }
        }
    }

    @Composable
    override fun build(
        route: RouteSheet<SheetType>,
    ) {
        val state by router.state.collectAsStateWithLifecycle()
        val entry = state.sheetEntry ?: return
        if (entry.route !== route) return
        val owner =
            remember(
                entry.key,
            ) {
                moduleStores.owner(
                    entry.key,
                )
            }
        CompositionLocalProvider(
            androidx.lifecycle.viewmodel.compose.LocalViewModelStoreOwner provides
                owner,
        ) {
            when (route.type) {
                SheetType.photoRemark ->
                    PhotoRemarkBottomSheet(
                        checkNotNull(
                            route.arguments
                                as? PhotoRemarkArguments,
                        ),
                    )
                SheetType.selectUltrasoundExaminationType ->
                    SelectUltrasoundExaminationTypeBottomSheet(
                        checkNotNull(
                            route.arguments
                                as?
                                SelectUltrasoundExaminationTypeArguments,
                        ),
                    )
                SheetType.selectTranscriber ->
                    SelectTranscriberBottomSheet(
                        checkNotNull(
                            route.arguments
                                as?
                                SelectTranscriberArguments,
                        ),
                    )
                SheetType.selectTranscriptParser ->
                    SelectTranscriptParserBottomSheet(
                        checkNotNull(
                            route.arguments
                                as?
                                SelectTranscriptParserArguments,
                        ),
                    )
                SheetType.selectNeuralModel ->
                    SelectNeuralModelBottomSheet(
                        checkNotNull(
                            route.arguments
                                as?
                                SelectNeuralModelArguments,
                        ),
                    )
                SheetType.selectTemplate ->
                    SelectTemplateBottomSheet(
                        checkNotNull(
                            route.arguments
                                as? SelectTemplateArguments,
                        ),
                    )
                SheetType.selectDateOfBirth ->
                    SelectDateOfBirthBottomSheet(
                        checkNotNull(
                            route.arguments
                                as?
                                SelectDateOfBirthArguments,
                        ),
                    )
                SheetType.scanSpeech ->
                    ScanSpeechBottomSheet(
                        checkNotNull(
                            route.arguments
                                as? ScanSpeechArguments,
                        ),
                    )
                SheetType.requestLimitExceeded ->
                    RequestLimitExceededBottomSheet(
                        RequestLimitExceededArguments(),
                    )
                SheetType.patientConsent ->
                    PatientConsentBottomSheet(
                        checkNotNull(
                            route.arguments
                                as? PatientConsentArguments,
                        ),
                    )
                SheetType.reportReceived ->
                    ReportReceivedBottomSheet(
                        checkNotNull(
                            route.arguments
                                as? ReportReceivedArguments,
                        ),
                    )
                SheetType.webDocument ->
                    WebDocumentBottomSheet(
                        checkNotNull(
                            route.arguments
                                as? WebDocumentArguments,
                        ),
                    )
                SheetType.subscriptionAutoRenewalDisabling ->
                    SubscriptionAutoRenewalDisablingBottomSheet(
                        (route.arguments as? SubscriptionAutoRenewalDisablingArguments)
                            ?: SubscriptionAutoRenewalDisablingArguments(),
                    )
                SheetType.subscriptionChange ->
                    SubscriptionChangeBottomSheet(
                        checkNotNull(
                            route.arguments
                                as?
                                SubscriptionChangeArguments,
                        ),
                    )
                SheetType.storageClearProtocols ->
                    StorageClearProtocolsBottomSheet(
                        (route.arguments as? StorageClearProtocolsArguments)
                            ?: StorageClearProtocolsArguments(),
                    )
                SheetType.storageClearAll ->
                    StorageClearAllBottomSheet(
                        (route.arguments as? StorageClearAllArguments)
                            ?: StorageClearAllArguments(),
                    )
                SheetType.templateDelete ->
                    TemplateDeleteBottomSheet(
                        checkNotNull(
                            route.arguments
                                as? TemplateDeleteArguments,
                        ),
                    )
                SheetType.about ->
                    AboutBottomSheet(
                        AboutArguments(),
                    )
                SheetType.share ->
                    ShareBottomSheet(
                        checkNotNull(
                            route.arguments
                                as? ShareArguments,
                        ),
                    )
                SheetType.importMedia ->
                    ImportMediaBottomSheet(
                        checkNotNull(
                            route.arguments
                                as? ImportMediaArguments,
                        ),
                    )
                SheetType.scanCamera ->
                    ScanCameraBottomSheet(
                        checkNotNull(
                            route.arguments
                                as? ScanCameraArguments,
                        ),
                    )
                SheetType.photoLibraryPicker ->
                    PhotoLibraryPickerBottomSheet(
                        checkNotNull(
                            route.arguments
                                as?
                                PhotoLibraryPickerArguments,
                        ),
                    )
                SheetType.permissionCamera ->
                    PermissionBottomSheet(
                        PermissionArguments(
                            PermissionArguments.Kind.camera,
                        ),
                    )
                SheetType.permissionPhotoLibrary ->
                    PermissionBottomSheet(
                        PermissionArguments(
                            PermissionArguments.Kind
                                .photoLibrary,
                        ),
                    )
                SheetType.permissionSpeech ->
                    PermissionBottomSheet(
                        PermissionArguments(
                            PermissionArguments.Kind.speech,
                        ),
                    )
                SheetType.storageClearSpeechModel ->
                    StorageClearSpeechModelBottomSheet(
                        (route.arguments as? StorageClearSpeechModelArguments)
                            ?: StorageClearSpeechModelArguments(),
                    )
            }
        }
    }

    @Composable
    override fun build(
        route: RouteFullScreenCover<FullScreenCoverType>,
    ) {}
}
