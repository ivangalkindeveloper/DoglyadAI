package com.medical.doglyad.ai.tests

import android.graphics.Bitmap
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.test.platform.app.InstrumentationRegistry
import com.medical.doglyad.ai.application.root.*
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
import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.junit.runners.Parameterized

@RunWith(
    Parameterized::class,
)
class ScanPreviewInstrumentedTest
constructor(
    private val number: Int,
) {
    @get:Rule val compose = createComposeRule()

    @Test
    fun fixedPreviewRendersAndScrollEndReachesItsActualBottom() {
        val isTextShimmerPreview = number in 146..147
        if (isTextShimmerPreview) compose.mainClock.autoAdvance = false
        val picker =
            if (number == 125)
                NativePhotoPickerFixture(
                    InstrumentationRegistry.getInstrumentation()
                        .targetContext,
                )
            else null
        picker?.prepare()
        var previewView: android.view.View? = null
        try {
            compose.setContent {
                val view = androidx.compose.ui.platform.LocalView.current
                androidx.compose.runtime.SideEffect { previewView = view }
                when (number) {
                    1 -> ScanPreview01()
                    2 -> ScanPreview02()
                    3 -> ScanPreview03()
                    4 -> ScanPreview04()
                    5 -> ScanPreview05()
                    6 -> ScanPreview06()
                    7 -> ScanPreview13()
                    8 -> ScanPreview14()
                    9 -> ScanPreview15()
                    10 -> ScanPreview16()
                    11 -> ScanPreview17()
                    12 -> ScanPreview18()
                    13 -> SelectTemplatePreview01()
                    14 -> SelectTemplatePreview02()
                    15 -> SettingsAIPreview01()
                    16 -> SettingsAIPreview02()
                    17 -> SettingsAIPreview05()
                    18 -> SettingsAIPreview06()
                    19 -> SettingsAIPreview07()
                    20 -> SettingsAIPreview08()
                    21 -> SelectNeuralModelPreview01()
                    22 -> SelectNeuralModelPreview02()
                    23 -> SelectDateOfBirthPreview01()
                    24 -> HistoryPreview01()
                    25 -> HistoryPreview02()
                    26 -> HistoryPreview03()
                    27 -> HistoryPreview04()
                    28 -> HistoryPreview05()
                    29 -> HistoryPreview06()
                    30 -> HistoryPreview07()
                    31 -> HistoryPreview08()
                    32 -> HistoryPreview09()
                    33 -> SubscriptionPaywallPreview01()
                    34 -> SubscriptionPaywallPreview02()
                    35 -> SubscriptionPaywallPreview03()
                    36 -> SubscriptionPaywallPreview04()
                    37 -> SubscriptionPaywallPreview05()
                    38 -> SubscriptionPaywallPreview06()
                    39 -> SubscriptionPaywallPreview07()
                    40 -> SubscriptionPaywallPreview08()
                    41 -> SubscriptionPaywallPreview09()
                    42 -> SubscriptionPaywallPreview10()
                    43 -> SubscriptionPaywallPreview11()
                    44 -> SubscriptionPaywallPreview12()
                    45 -> SubscriptionPaywallPreview13()
                    46 -> SubscriptionPaywallPreview14()
                    47 -> SubscriptionPaywallPreview15()
                    48 -> SubscriptionManagePreview01()
                    49 -> SubscriptionManagePreview02()
                    50 -> SubscriptionManagePreview03()
                    51 -> SubscriptionManagePreview04()
                    52 -> SubscriptionManagePreview05()
                    53 -> SubscriptionManagePreview06()
                    54 -> SubscriptionManagePreview07()
                    55 -> SubscriptionManagePreview08()
                    56 -> SubscriptionManagePreview09()
                    57 -> SubscriptionManagePreview10()
                    58 -> SubscriptionManagePreview11()
                    59 -> SubscriptionManagePreview12()
                    60 -> SubscriptionManagePreview13()
                    61 -> SubscriptionManagePreview14()
                    62 -> SubscriptionManagePreview15()
                    63 -> SubscriptionManagePreview16()
                    64 -> SubscriptionManagePreview17()
                    65 -> SubscriptionManagePreview18()
                    66 -> SubscriptionManagePreview19()
                    67 -> SubscriptionManagePreview20()
                    68 -> SubscriptionManagePreview21()
                    69 -> SubscriptionManagePreview22()
                    70 -> SubscriptionManagePreview23()
                    71 -> SubscriptionRecoveryPreview01()
                    72 -> SubscriptionRecoveryPreview02()
                    73 -> SubscriptionRecoveryPreview04()
                    74 -> SubscriptionRecoveryPreview05()
                    75 -> SubscriptionRecoveryPreview06()
                    76 -> SubscriptionRecoveryPreview07()
                    77 -> SubscriptionRecoveryPreview08()
                    78 -> SubscriptionRecoveryPreview09()
                    79 -> SubscriptionChangePreview01()
                    80 -> SubscriptionChangePreview02()
                    81 -> SubscriptionAutoRenewalDisablingPreview01()
                    82 -> SubscriptionAutoRenewalDisablingPreview02()
                    83 -> MenuPreview01()
                    84 -> MenuPreview02()
                    85 -> MenuPreview03()
                    86 -> MenuPreview04()
                    87 -> MenuPreview05()
                    88 -> MenuPreview06()
                    89 -> AboutPreview01()
                    90 -> WorkSettingsPreview01()
                    91 -> WorkSettingsPreview02()
                    92 -> WorkSettingsPreview04()
                    93 -> WorkSettingsPreview05()
                    94 -> WorkSettingsPreview06()
                    95 -> WorkSettingsPreview07()
                    96 -> SelectUltrasoundExaminationTypePreview01()
                    97 -> SelectUltrasoundExaminationTypePreview02()
                    98 -> SelectUltrasoundExaminationTypePreview03()
                    99 -> SelectUltrasoundExaminationTypePreview04()
                    100 -> LegalUpdatePreview01()
                    101 -> LegalUpdatePreview02()
                    102 -> LegalUpdatePreview03()
                    103 -> OnBoardingPreview01()
                    104 -> OnBoardingPreview02()
                    105 -> OnBoardingPreview03()
                    106 -> OnBoardingPreview04()
                    107 -> OnBoardingPreview05()
                    108 -> OnBoardingPreview06()
                    109 -> OnBoardingPreview07()
                    110 -> OnBoardingPreview08()
                    111 -> PatientConsentPreview01()
                    112 -> PatientConsentPreview02()
                    113 -> PatientConsentPreview03()
                    114 -> NewVersionPreview01()
                    115 -> ImportMediaPreview01()
                    116 -> RequestLimitExceededPreview01()
                    117 -> ApplicationSplashPreview01()
                    118 -> ApplicationSplashPreview02()
                    119 -> ApplicationSplashPreview03()
                    120 -> ApplicationSplashPreview04()
                    121 -> ApplicationSplashPreview05()
                    122 -> PermissionPreview01()
                    123 -> PermissionPreview02()
                    124 -> PermissionPreview03()
                    125 -> PhotoLibraryPickerPreview01()
                    126 -> StoragePreview01()
                    127 -> StoragePreview02()
                    128 -> StoragePreview03()
                    129 -> StoragePreview04()
                    130 -> StorageClearAllPreview01()
                    131 -> StorageClearProtocolsPreview01()
                    132 -> StorageClearSpeechModelPreview01()
                    133 -> WebDocumentPreview01()
                    134 -> WebDocumentPreview02()
                    135 -> WebDocumentPreview03()
                    136 -> WebDocumentPreview04()
                    137 -> WebDocumentPreview05()
                    138 -> WebDocumentPreview06()
                    139 -> WebDocumentPreview07()
                    140 -> PhotoViewPreview01()
                    141 -> PhotoViewPreview02()
                    142 -> PhotoViewPreview03()
                    143 -> PhotoViewPreview04()
                    144 -> PhotoViewPreview05()
                    145 -> PhotoRemarkPreview01()
                    146 -> ReportReceivedPreview01()
                    147 -> ReportReceivedPreview02()
                    148 -> ReportReceivedPreview03()
                    149 -> ReportReceivedPreview04()
                    150 -> ReportReceivedPreview05()
                    151 -> ReportReceivedPreview06()
                    152 -> ReportReceivedPreview07()
                    153 -> ReportReceivedPreview08()
                    154 -> ReportReceivedPreview09()
                    155 -> ReportReceivedPreview10()
                    156 -> ReportReceivedPreview11()
                    157 -> ReportReceivedPreview12()
                    158 -> ReportReceivedPreview13()
                    159 -> ReportReceivedPreview14()
                    160 -> ReportReceivedPreview15()
                    161 -> ReportReceivedPreview16()
                    162 -> ReportReceivedPreview17()
                    163 -> ReportReceivedPreview18()
                    164 -> ReportReceivedPreview19()
                    165 -> ReportReceivedPreview20()
                    166 -> ReportReceivedPreview21()
                    167 -> ReportReceivedPreview22()
                    168 -> ReportReceivedPreview23()
                    169 -> ReportReceivedPreview24()
                    170 -> ReportReceivedPreview25()
                    171 -> ReportReceivedPreview26()
                    172 -> ReportReceivedPreview27()
                    173 -> ReportReceivedPreview28()
                    174 -> ReportReceivedPreview29()
                    175 -> ReportReceivedPreview30()
                    176 -> ReportReceivedPreview31()
                    177 -> ReportReceivedPreview32()
                    178 -> ReportReceivedPreview33()
                    179 -> ReportReceivedPreview34()
                    180 -> ReportDetailPreview01()
                    181 -> ReportDetailPreview02()
                    182 -> ReportDetailPreview03()
                    183 -> ReportDetailPreview04()
                    184 -> ReportDetailPreview05()
                    185 -> ReportDetailPreview06()
                    186 -> SharePreview01()
                    187 -> SharePreview02()
                    188 -> SharePreview03()
                    189 -> SharePreview04()
                    190 -> SharePreview05()
                    191 -> SharePreview06()
                    192 -> TemplateAddPreview01()
                    193 -> TemplateAddPreview02()
                    194 -> TemplateAddPreview05()
                    195 -> TemplateAddPreview06()
                    196 -> TemplateEditPreview01()
                    197 -> TemplateEditPreview02()
                    198 -> TemplateEditPreview03()
                    199 -> TemplateEditPreview04()
                    200 -> TemplateEditPreview07()
                    201 -> TemplateEditPreview08()
                    202 -> TemplateListPreview01()
                    203 -> TemplateListPreview02()
                    204 -> TemplateListPreview03()
                    205 -> TemplateListPreview04()
                    206 -> TemplateListPreview05()
                    207 -> ReadyMadeTemplateListPreview01()
                    208 -> ReadyMadeTemplateListPreview02()
                    209 -> ReadyMadeTemplateListPreview03()
                    210 -> ReadyMadeTemplateListPreview04()
                    211 -> ReadyMadeTemplateListPreview05()
                    212 -> ReadyMadeTemplateListPreview06()
                    213 -> TemplateDeletePreview01()
                    214 -> SelectTranscriberPreview01()
                    215 -> SelectTranscriberPreview02()
                    216 -> SelectTranscriberPreview03()
                    217 -> SelectTranscriberPreview04()
                    218 -> SelectTranscriptParserPreview01()
                    219 -> SelectTranscriptParserPreview02()
                    220 -> SelectTranscriptParserPreview03()
                    221 -> SelectTranscriptParserPreview04()
                    222 -> ScanCameraPreview01()
                    223 -> ScanCameraPreview02()
                    224 -> ScanCameraPreview03()
                    225 -> ScanCameraPreview04()
                    226 -> ScanCameraPreview05()
                    227 -> ScanCameraPreview06()
                    228 -> ScanSpeechPreview01()
                    229 -> ScanSpeechPreview02()
                    230 -> ScanSpeechPreview03()
                    231 -> ScanSpeechPreview04()
                    232 -> ScanSpeechPreview05()
                    233 -> ScanSpeechPreview06()
                    234 -> ScanSpeechPreview07()
                    235 -> ScanSpeechPreview08()
                    236 -> ScanSpeechPreview09()
                    237 -> ScanSpeechPreview10()
                    238 -> ScanSpeechPreview11()
                    239 -> ScanSpeechPreview12()
                    240 -> ScanSpeechPreview14()
                    241 -> ScanSpeechPreview15()
                    242 -> ScanSpeechPreview16()
                    243 -> ScanSpeechPreview17()
                    244 -> ScanSpeechPreview18()
                    245 -> ScanSpeechPreview19()
                    246 -> NewVersionPreview02()
                    247 -> ScanPreview07()
                    248 -> ScanPreview08()
                    249 -> ScanPreview09()
                    250 -> ScanPreview10()
                    251 -> ScanPreview11()
                    252 -> ScanPreview12()
                    253 -> ScanSpeechPreview13()
                    254 -> SettingsAIPreview03()
                    255 -> SettingsAIPreview04()
                    256 -> WorkSettingsPreview03()
                    257 -> SubscriptionRecoveryPreview03()
                    258 -> TemplateAddPreview03()
                    259 -> TemplateAddPreview04()
                    260 -> TemplateEditPreview05()
                    261 -> TemplateEditPreview06()
                    262 -> ReadyMadeTemplateListPreview07()
                    263 -> StoragePreview05()
                    264 -> StoragePreview06()
                    265 -> SelectTranscriberPreview05()
                    266 -> SelectTranscriberPreview06()
                    267 -> SelectTranscriberPreview07()
                    268 -> SelectTranscriberPreview08()
                }
            }
            if (isTextShimmerPreview)
                compose.mainClock.advanceTimeBy(
                    1000,
                )
            compose.waitForIdle()
            if (number in 247..262)
                assertFocusedPreview(
                    requireNotNull(
                        previewView,
                    ),
                )
            if (number <= 12) {
                compose
                    .onNodeWithTag(
                        "scan.screen",
                    )
                    .assertExists()
                compose
                    .onNodeWithTag(
                        "scan.generate",
                    )
                    .assertIsDisplayed()
                    .assertIsEnabled()
                if (number % 2 == 0)
                    compose
                        .onNodeWithTag(
                            "scan.clear",
                        )
                        .assertIsDisplayed()
                if (number == 9 || number == 10)
                    compose
                        .onNodeWithTag(
                            "scan.settings",
                        )
                        .assertIsNotEnabled()
            } else if (number <= 14)
                compose
                    .onNodeWithTag(
                        "bottomSheet.close",
                    )
                    .assertIsDisplayed()
            else if (number <= 20) {
                compose
                    .onNodeWithTag(
                        "settingsAI.save",
                    )
                    .assertIsDisplayed()
                    .assertIsEnabled()
                if (number % 2 == 0)
                    compose
                        .onNodeWithTag(
                            "settingsAI.maxTokens",
                        )
                        .assertIsDisplayed()
                if (number == 17)
                    compose
                        .onNodeWithTag(
                            "settingsAI.transcriptParser",
                        )
                        .assertIsNotEnabled()
            }
            if (number in 21..23)
                compose
                    .onNodeWithTag(
                        "bottomSheet.close",
                    )
                    .assertIsDisplayed()
            if (number in 24..32) {
                compose
                    .onNodeWithTag(
                        "history.screen",
                    )
                    .assertExists()
                if (
                    number in
                        listOf(
                            24,
                            25,
                            26,
                        )
                )
                    compose
                        .onNodeWithTag(
                            "history.bottom",
                        )
                        .assertIsDisplayed()
                if (number >= 31)
                    compose
                        .onNodeWithText(
                            "Повторить",
                        )
                        .assertIsDisplayed()
            }
            if (number == 29) {
                val title =
                    compose
                        .onNodeWithText(
                            "История исследований",
                        )
                        .fetchSemanticsNode()
                        .boundsInRoot
                val day =
                    compose
                        .onNodeWithText(
                            "Сегодня",
                        )
                        .fetchSemanticsNode()
                        .boundsInRoot
                assertTrue(
                    "First section must begin below the toolbar",
                    day.top >= title.bottom,
                )
            }
            if (number in 33..47) {
                compose
                    .onNodeWithTag(
                        "paywall.screen",
                    )
                    .assertExists()
                if (number == 35)
                    compose
                        .onNodeWithTag(
                            "paywall.retry",
                        )
                        .assertIsDisplayed()
                else if (number >= 36)
                    compose
                        .onNodeWithTag(
                            "paywall.continue",
                        )
                        .assertIsDisplayed()
                        .assertIsEnabled()
                if (
                    number in
                        listOf(
                            34,
                            37,
                            39,
                            41,
                            43,
                            45,
                            47,
                        ) && number != 34
                )
                    compose
                        .onNodeWithTag(
                            "paywall.restore",
                        )
                        .assertIsDisplayed()
            }
            if (number in 48..70) {
                compose
                    .onNodeWithTag(
                        "subscriptionManage.screen",
                    )
                    .assertExists()
                if (number == 50)
                    compose
                        .onNodeWithTag(
                            "subscriptionManage.retry",
                        )
                        .assertIsDisplayed()
                else
                    compose
                        .onNodeWithTag(
                            "subscriptionManage.retry",
                        )
                        .assertDoesNotExist()
                if (
                    number in
                        listOf(
                            52,
                            54,
                            56,
                            58,
                            60,
                            62,
                            64,
                            66,
                            68,
                            70,
                        )
                )
                    compose
                        .onNodeWithTag(
                            "subscriptionManage.support",
                        )
                        .assertIsDisplayed()
            }
            if (number in 71..78) {
                compose
                    .onNodeWithTag(
                        "subscriptionRecovery.restore",
                    )
                    .assertIsDisplayed()
                    .assertIsEnabled()
                compose
                    .onNodeWithTag(
                        "subscriptionRecovery.input",
                    )
                    .assertExists()
            }
            if (number in 79..82 || number == 89)
                compose
                    .onNodeWithTag(
                        "bottomSheet.close",
                    )
                    .assertIsDisplayed()
            if (number in 83..88) {
                compose
                    .onNodeWithTag(
                        "menu.screen",
                    )
                    .assertExists()
                if (number % 2 == 0)
                    compose
                        .onNodeWithTag(
                            "menu.about",
                        )
                        .assertIsDisplayed()
            }
            if (number == 89)
                compose
                    .onNodeWithTag(
                        "about.contact",
                    )
                    .assertIsDisplayed()
            if (number in 90..95) {
                compose
                    .onNodeWithTag(
                        "workSettings.save",
                    )
                    .assertIsDisplayed()
                    .assertIsEnabled()
                if (number % 2 == 1)
                    compose
                        .onNodeWithTag(
                            "userSettings.descriptionRemarks",
                        )
                        .assertIsDisplayed()
            }
            if (number in 96..99) {
                compose
                    .onNodeWithTag(
                        "examinationType.addingDescription",
                    )
                    .assertIsDisplayed()
                if (number % 2 == 1) {
                    try {
                        compose
                            .onNodeWithTag(
                                "examinationType.end",
                            )
                            .assertIsDisplayed()
                    } catch (
                    error: AssertionError,
                    ) {
                        throw AssertionError(
                            compose
                                .onNodeWithTag(
                                    "examinationType.list",
                                )
                                .printToString(),
                            error,
                        )
                    }
                }
            }
            if (number in 100..102) {
                compose
                    .onNodeWithTag(
                        "legalUpdate.acceptLegal",
                    )
                    .assertIsDisplayed()
                compose
                    .onNodeWithTag(
                        "legalUpdate.links",
                    )
                    .assertIsDisplayed()
                if (number == 100)
                    compose
                        .onNodeWithTag(
                            "legalUpdate.accept",
                        )
                        .assertIsNotEnabled()
                else
                    compose
                        .onNodeWithTag(
                            "legalUpdate.accept",
                        )
                        .assertIsEnabled()
            }
            if (number in 103..110) {
                compose
                    .onNodeWithTag(
                        "onboarding.screen",
                    )
                    .assertExists()
                val primary =
                    compose
                        .onNodeWithTag(
                            "onboarding.primary",
                        )
                        .assertIsDisplayed()
                if (number == 105) primary.assertIsNotEnabled() else primary.assertIsEnabled()
                if (number == 103)
                    compose
                        .onNodeWithTag(
                            "onboarding.back",
                        )
                        .assertDoesNotExist()
                else
                    compose
                        .onNodeWithTag(
                            "onboarding.back",
                        )
                        .assertIsDisplayed()
                        .assertIsEnabled()
                if (number in 105..106)
                    compose
                        .onNodeWithTag(
                            "onboarding.links",
                        )
                        .assertIsDisplayed()
            }
            if (number in 111..113) {
                compose
                    .onNodeWithTag(
                        "patientConsent.confirm",
                    )
                    .assertIsDisplayed()
                    .assertIsEnabled()
                val selected = if (number == 111) "unselected" else "selected"
                compose
                    .onNodeWithTag(
                        "patientConsent.doNotAsk.$selected",
                    )
                    .assertIsDisplayed()
                    .assertIsEnabled()
                if (number == 113)
                    compose
                        .onNodeWithTag(
                            "message.error",
                            useUnmergedTree = true,
                        )
                        .assertIsDisplayed()
            }
            if (number == 114) {
                compose
                    .onNodeWithTag(
                        "newVersion.update",
                    )
                    .assertIsDisplayed()
                    .assertIsEnabled()
                compose
                    .onNodeWithTag(
                        "newVersion.update.ruStore",
                    )
                    .assertDoesNotExist()
                compose
                    .onNodeWithTag(
                        "newVersion.update.googlePlay",
                    )
                    .assertDoesNotExist()
            }
            if (number == 246) {
                compose
                    .onNodeWithTag(
                        "newVersion.update",
                    )
                    .assertDoesNotExist()
                compose
                    .onNodeWithTag(
                        "newVersion.update.ruStore",
                    )
                    .assertIsDisplayed()
                    .assertIsEnabled()
                compose
                    .onNodeWithTag(
                        "newVersion.update.googlePlay",
                    )
                    .assertIsDisplayed()
                    .assertIsEnabled()
            }
            if (number == 114 || number == 246) {
                compose
                    .onNodeWithText(
                        "Новая версия",
                    )
                    .assertIsDisplayed()
                compose
                    .onNodeWithTag(
                        "navigation.back",
                    )
                    .assertDoesNotExist()
            }
            if (number == 115) {
                compose
                    .onNodeWithTag(
                        "importMedia.camera",
                    )
                    .assertIsDisplayed()
                    .assertIsEnabled()
                compose
                    .onNodeWithTag(
                        "importMedia.gallery",
                    )
                    .assertIsDisplayed()
                    .assertIsEnabled()
            }
            if (number == 116)
                compose
                    .onNodeWithTag(
                        "requestLimitExceeded.upgrade",
                    )
                    .assertIsDisplayed()
                    .assertIsEnabled()
            if (number == 117)
                compose
                    .onNodeWithTag(
                        "application.splash",
                    )
                    .assertIsDisplayed()
            if (number in 118..121) {
                compose
                    .onNodeWithTag(
                        "initialization.error",
                    )
                    .assertIsDisplayed()
                if (number == 120) {
                    compose
                        .onNodeWithTag(
                            "initialization.retry",
                        )
                        .assertDoesNotExist()
                    compose
                        .onNodeWithText(
                            "support@doglyad.ru",
                        )
                        .assertIsDisplayed()
                } else
                    compose
                        .onNodeWithTag(
                            "initialization.retry",
                        )
                        .assertIsDisplayed()
                        .assertIsEnabled()
            }
            if (number in 122..124)
                compose
                    .onNodeWithTag(
                        "permission.openSettings",
                    )
                    .assertIsDisplayed()
                    .assertIsEnabled()
            if (number in 126..129 || number in 263..264) {
                compose
                    .onNodeWithTag(
                        "storage.clearProtocols",
                    )
                    .assertIsDisplayed()
                    .assertIsEnabled()
                compose
                    .onNodeWithTag(
                        "storage.clearAll",
                    )
                    .assertIsDisplayed()
                    .assertIsEnabled()
            }
            if (number in 126..127 || number in 263..264)
                compose
                    .onNodeWithTag(
                        "storage.deleteSpeechModel",
                    )
                    .assertIsDisplayed()
                    .assertIsEnabled()
            if (number in 128..129)
                compose
                    .onNodeWithTag(
                        "storage.deleteSpeechModel",
                    )
                    .assertDoesNotExist()
            if (number in 214..217)
                compose
                    .onNodeWithTag(
                        "selectTranscriber.whisperKit",
                    )
                    .assertIsDisplayed()
                    .assertIsEnabled()
            if (number in 265..268)
                compose
                    .onNodeWithTag(
                        "selectTranscriber.whisperKit",
                    )
                    .assertDoesNotExist()
            if (number == 130)
                compose
                    .onNodeWithTag(
                        "storageClearAll.confirm",
                    )
                    .assertIsDisplayed()
                    .assertIsEnabled()
            if (number == 131)
                compose
                    .onNodeWithTag(
                        "storageClearProtocols.confirm",
                    )
                    .assertIsDisplayed()
                    .assertIsEnabled()
            if (number == 132)
                compose
                    .onNodeWithTag(
                        "storageClearSpeechModel.confirm",
                    )
                    .assertIsDisplayed()
                    .assertIsEnabled()
            if (number in 222..245)
                compose
                    .onNodeWithTag(
                        "bottomSheet.close",
                    )
                    .assertIsDisplayed()
                    .assertIsEnabled()
            if (number in 222..227) {
                compose.waitUntil(
                    5000,
                ) {
                    compose
                        .onNodeWithTag(
                            "bottomSheet.close",
                        )
                        .isDisplayed()
                }
                compose
                    .onNodeWithTag(
                        "bottomSheet.close",
                    )
                    .assertIsDisplayed()
                compose
                    .onNodeWithTag(
                        "scanCamera.photoCount.${if (number == 226) 3 else if (number == 227) 6 else 1}",
                    )
                    .assertExists()
                if (
                    number in
                        listOf(
                            223,
                            224,
                            226,
                            227,
                        )
                )
                    compose
                        .onNodeWithTag(
                            "scanCamera.capture",
                        )
                        .assertIsDisplayed()
                        .assertIsEnabled()
                else
                    compose
                        .onNodeWithTag(
                            "scanCamera.capture",
                        )
                        .assertDoesNotExist()
            }
            if (number in 238..241)
                compose
                    .onNodeWithTag(
                        "scanSpeech.continue",
                    )
                    .assertIsDisplayed()
                    .assertIsEnabled()
            if (number in 242..243)
                compose
                    .onNodeWithTag(
                        "scanSpeech.apply",
                    )
                    .assertIsDisplayed()
                    .assertIsEnabled()
            if (number in 244..245)
                compose
                    .onNodeWithTag(
                        "scanSpeech.apply",
                    )
                    .assertDoesNotExist()
            val instrumentation = InstrumentationRegistry.getInstrumentation()
            if (number in 133..138) {
                compose.waitUntil(
                    10000,
                ) {
                    compose
                        .onAllNodesWithTag(
                            if (number <= 134) "webDocument.loading"
                            else "webDocument.loaded",
                        )
                        .fetchSemanticsNodes()
                        .isNotEmpty()
                }
                compose
                    .onNodeWithTag(
                        "webDocument.retry",
                    )
                    .assertDoesNotExist()
            }
            if (number in 135..138)
                WebDocumentCaptureAssertions.assertReady(
                    compose,
                    number % 2 == 0,
                )
            if (number == 110 || number == 139) {
                compose
                    .onNodeWithTag(
                        "message.error",
                        useUnmergedTree = true,
                    )
                    .assertIsDisplayed()
            }
            if (number == 139) {
                compose
                    .onNodeWithTag(
                        "webDocument.failed",
                    )
                    .assertExists()
                compose
                    .onNodeWithTag(
                        "webDocument.retry",
                    )
                    .assertIsDisplayed()
                    .assertIsEnabled()
            }
            if (number in 140..144) {
                compose
                    .onNodeWithText(
                        "1 из 1",
                    )
                    .assertIsDisplayed()
                if (number == 142)
                    compose
                        .onNodeWithTag(
                            "photoView.delete",
                        )
                        .assertDoesNotExist()
                else
                    compose
                        .onNodeWithTag(
                            "photoView.delete",
                        )
                        .assertIsDisplayed()
                if (number == 141 || number == 142)
                    compose
                        .onNodeWithTag(
                            "photoView.remarksVisible",
                        )
                        .assertIsDisplayed()
            }
            if (number == 145)
                compose
                    .onNodeWithTag(
                        "photoRemark.back",
                    )
                    .assertIsDisplayed()
                    .assertIsEnabled()
            if (number in 214..217 || number in 265..268) {
                compose
                    .onNodeWithTag(
                        "selectTranscriber.tOne",
                    )
                    .assertIsDisplayed()
                    .assertIsEnabled()
                if (number <= 215 || number in 265..266)
                    compose
                        .onNodeWithTag(
                            "selectTranscriber.speechRecognizer",
                        )
                        .assertIsDisplayed()
                        .assertIsEnabled()
                else
                    compose
                        .onNodeWithTag(
                            "selectTranscriber.speechRecognizer",
                        )
                        .assertDoesNotExist()
            }
            if (number in 218..221) {
                compose
                    .onNodeWithTag(
                        "selectTranscriptParser.server",
                    )
                    .assertIsDisplayed()
                    .assertIsEnabled()
                if (number <= 219)
                    compose
                        .onNodeWithTag(
                            "selectTranscriptParser.geminiNano",
                        )
                        .assertIsDisplayed()
                        .assertIsEnabled()
                else
                    compose
                        .onNodeWithTag(
                            "selectTranscriptParser.geminiNano",
                        )
                        .assertIsNotEnabled()
            }
            if (number in 192..201) {
                compose
                    .onNodeWithTag(
                        "template.save",
                    )
                    .assertIsDisplayed()
                    .assertIsEnabled()
                if (number in 196..197)
                    compose
                        .onNodeWithTag(
                            "template.delete",
                        )
                        .assertIsNotEnabled()
            }
            if (number in 202..206)
                compose
                    .onNodeWithTag(
                        "templateList.action",
                    )
                    .assertIsDisplayed()
                    .assertIsEnabled()
            if (number in 207..212) {
                if (number == 209)
                    compose
                        .onNodeWithTag(
                            "readyMade.retry",
                        )
                        .assertIsDisplayed()
                        .assertIsEnabled()
                else
                    compose
                        .onNodeWithTag(
                            "readyMade.retry",
                        )
                        .assertDoesNotExist()
                if (number >= 210)
                    compose
                        .onNodeWithTag(
                            "readyMade.search",
                        )
                        .assertIsDisplayed()
                else
                    compose
                        .onNodeWithTag(
                            "readyMade.search",
                        )
                        .assertDoesNotExist()
            }
            if (number == 213)
                compose
                    .onNodeWithTag(
                        "templateDelete.confirm",
                    )
                    .assertIsDisplayed()
                    .assertIsEnabled()
            if (number in 186..191) {
                compose
                    .onNodeWithTag(
                        "share.sheet",
                    )
                    .assertExists()
                compose
                    .onNodeWithTag(
                        "bottomSheet.close",
                    )
                    .assertIsDisplayed()
                if (number == 189 || number == 191)
                    compose
                        .onNodeWithTag(
                            "share.workEmail",
                        )
                        .assertDoesNotExist()
                else
                    compose
                        .onNodeWithTag(
                            "share.workEmail",
                        )
                        .assertIsDisplayed()
                        .assertIsEnabled()
                if (number == 191)
                    compose
                        .onNodeWithTag(
                            "share.email",
                        )
                        .assertDoesNotExist()
                else if (number == 187)
                    compose
                        .onNodeWithTag(
                            "share.email",
                        )
                        .assertIsNotEnabled()
                else
                    compose
                        .onNodeWithTag(
                            "share.email",
                        )
                        .assertIsDisplayed()
                        .assertIsEnabled()
                if (number == 187)
                    compose
                        .onNodeWithTag(
                            "share.copy",
                        )
                        .assertIsNotEnabled()
                else
                    compose
                        .onNodeWithTag(
                            "share.copy",
                        )
                        .assertIsDisplayed()
                        .assertIsEnabled()
            }
            if (number in 180..185) {
                compose
                    .onNodeWithTag(
                        "reportDetail.screen",
                    )
                    .assertExists()
                if (number % 2 == 1)
                    compose
                        .onNodeWithTag(
                            "reportDetail.repeatScan",
                        )
                        .assertIsDisplayed()
                        .assertIsEnabled()
                if (number in 182..183)
                    compose
                        .onNodeWithTag(
                            "reportDetail.share",
                        )
                        .assertIsNotEnabled()
                else
                    compose
                        .onNodeWithTag(
                            "reportDetail.share",
                        )
                        .assertIsEnabled()
            }
            if (number in 146..179) {
                compose
                    .onNodeWithTag(
                        "reportReceived.screen",
                    )
                    .assertExists()
                compose
                    .onNodeWithTag(
                        "bottomSheet.close",
                    )
                    .assertIsDisplayed()
                val preview = number - 145
                if (preview <= 8) {
                    compose
                        .onNodeWithTag(
                            "reportReceived.copy",
                        )
                        .assertDoesNotExist()
                    compose
                        .onNodeWithTag(
                            "reportReceived.sendEmail",
                        )
                        .assertDoesNotExist()
                    compose
                        .onNodeWithTag(
                            "reportReceived.retryGeneration",
                        )
                        .assertDoesNotExist()
                    if (preview <= 2)
                        compose
                            .onNodeWithTag(
                                "reportReceived.generating",
                            )
                            .assertIsDisplayed()
                } else if (preview >= 25) {
                    compose
                        .onNodeWithTag(
                            "reportReceived.retryGeneration",
                        )
                        .assertIsDisplayed()
                        .assertIsEnabled()
                    compose
                        .onNodeWithTag(
                            "reportReceived.generationFailure",
                        )
                        .assertIsDisplayed()
                    compose
                        .onNodeWithTag(
                            "reportReceived.copy",
                        )
                        .assertDoesNotExist()
                } else {
                    val copy =
                        compose
                            .onNodeWithTag(
                                "reportReceived.copy",
                            )
                            .assertIsDisplayed()
                    if (preview in 21..22) copy.assertIsNotEnabled() else copy.assertIsEnabled()
                    if (preview in 13..14)
                        compose
                            .onNodeWithTag(
                                "reportReceived.openReport",
                            )
                            .assertDoesNotExist()
                    else
                        compose
                            .onNodeWithTag(
                                "reportReceived.openReport",
                            )
                            .assertIsDisplayed()
                    if (preview in 15..16 || preview in 19..20)
                        compose
                            .onNodeWithTag(
                                "reportReceived.sendEmail",
                            )
                            .assertDoesNotExist()
                    else
                        compose
                            .onNodeWithTag(
                                "reportReceived.sendEmail",
                            )
                            .assertIsDisplayed()
                            .assertIsEnabled()
                }
            }
            if (picker != null)
                compose.waitUntil(
                    10000,
                ) {
                    instrumentation.uiAutomation.rootInActiveWindow?.packageName?.toString() in
                        picker.packageNames
                }

            val initialTextBrightness =
                if (isTextShimmerPreview) {
                    val initial = RegressionCapture.screenshot()
                    try {
                        maximumReportTextBrightness(
                            initial,
                        )
                    } finally {
                        initial.recycle()
                    }
                } else null
            compose.mainClock.autoAdvance = false
            val shimmerCycleMillis = 3900L
            val shimmerCaptureMillis = 3000L
            val timeToCapture =
                (shimmerCaptureMillis - compose.mainClock.currentTime % shimmerCycleMillis +
                    shimmerCycleMillis) % shimmerCycleMillis
            compose.mainClock.advanceTimeBy(
                timeToCapture,
            )
            compose.waitForIdle()
            instrumentation.waitForIdleSync()
            instrumentation.uiAutomation.waitForIdle(
                100,
                5000,
            )
            var screenshot = RegressionCapture.screenshot()
            try {
                val contentDeadline = android.os.SystemClock.uptimeMillis() + 5000
                while (
                    !hasPreviewContent(
                        screenshot,
                    ) && android.os.SystemClock.uptimeMillis() < contentDeadline
                ) {
                    screenshot.recycle()
                    compose.mainClock.advanceTimeBy(
                        16,
                    )
                    compose.waitForIdle()
                    instrumentation.waitForIdleSync()
                    screenshot = RegressionCapture.screenshot()
                }
                assertTrue(
                    "The capture must contain rendered application content, not an empty window",
                    hasPreviewContent(
                        screenshot,
                    ),
                )
                if (number in 222..227) {
                    val deadline = android.os.SystemClock.uptimeMillis() + 5000
                    while (
                        !hasCameraPanels(
                            screenshot,
                        ) && android.os.SystemClock.uptimeMillis() < deadline
                    ) {
                        screenshot.recycle()
                        compose.mainClock.advanceTimeBy(
                            16,
                        )
                        compose.waitForIdle()
                        instrumentation.waitForIdleSync()
                        screenshot = RegressionCapture.screenshot()
                    }
                    assertTrue(
                        "The camera preview must show its rendered toolbar and photo panel",
                        hasCameraPanels(
                            screenshot,
                        ),
                    )
                }
                if (number == 222) {
                    val center =
                        screenshot.getPixel(
                            screenshot.width / 2,
                            screenshot.height / 2,
                        )
                    assertTrue(
                        "Camera preparation must show the light shimmer background without the camera feed",
                        android.graphics.Color.red(
                            center,
                        ) > 220 &&
                            android.graphics.Color.green(
                                center,
                            ) > 220 &&
                            android.graphics.Color.blue(
                                center,
                            ) > 220,
                    )
                }
                if (initialTextBrightness != null) {
                    val highlightDeadline = compose.mainClock.currentTime + shimmerCycleMillis
                    while (
                        maximumReportTextBrightness(
                            screenshot,
                        ) <= initialTextBrightness + 32 &&
                            compose.mainClock.currentTime < highlightDeadline
                    ) {
                        screenshot.recycle()
                        compose.mainClock.advanceTimeBy(
                            100,
                        )
                        compose.waitForIdle()
                        instrumentation.waitForIdleSync()
                        screenshot = RegressionCapture.screenshot()
                    }
                    assertTrue(
                        "The captured report text must contain the animated shimmer highlight",
                        maximumReportTextBrightness(
                            screenshot,
                        ) > initialTextBrightness + 32,
                    )
                }
                assertTrue(
                    screenshot.width > 0 &&
                        screenshot.height > 0,
                )
                val directory =
                    java.io.File(
                        RegressionCapture.directory(),
                        "preview-check",
                    )
                check(
                    directory.isDirectory ||
                        directory.mkdirs(),
                )
                java.io
                    .File(
                        directory,
                        "scan-select-$number.png",
                    )
                    .outputStream()
                    .use {
                        assertTrue(
                            screenshot.compress(
                                Bitmap.CompressFormat.PNG,
                                100,
                                it,
                            ),
                        )
                    }
            } catch (
            failure: Throwable,
            ) {
                val directory =
                    java.io.File(
                        RegressionCapture.directory(),
                        "failed-previews",
                    )
                check(
                    directory.isDirectory ||
                        directory.mkdirs(),
                )
                java.io
                    .File(
                        directory,
                        "scan-select-$number.png",
                    )
                    .outputStream()
                    .use {
                        check(
                            screenshot.compress(
                                Bitmap.CompressFormat.PNG,
                                100,
                                it,
                            ),
                        )
                    }
                throw failure
            } finally {
                screenshot.recycle()
            }
        } finally {
            if (picker != null) {
                val instrumentation = InstrumentationRegistry.getInstrumentation()
                try {
                    if (
                        instrumentation.uiAutomation.rootInActiveWindow?.packageName?.toString() in
                            picker.packageNames
                    )
                        assertTrue(
                            instrumentation.uiAutomation
                                .performGlobalAction(
                                    android.accessibilityservice.AccessibilityService
                                        .GLOBAL_ACTION_BACK,
                                ),
                        )

                    compose.waitUntil(
                        10000,
                    ) {
                        instrumentation.uiAutomation.rootInActiveWindow?.packageName?.toString() ==
                            instrumentation.targetContext.packageName
                    }
                    compose.waitForIdle()
                    instrumentation.waitForIdleSync()
                } finally {
                    picker.close()
                }
            }
        }
    }

    private fun hasPreviewContent(
        image: Bitmap,
    ): Boolean {
        val colors = mutableMapOf<Int, Int>()
        for (y in image.height / 20 until image.height * 19 / 20 step 8) {
            for (x in image.width / 10 until image.width * 9 / 10 step 8) {
                val pixel =
                    image.getPixel(
                        x,
                        y,
                    )
                colors[pixel] = (colors[pixel] ?: 0) + 1
            }
        }
        val background = colors.maxBy { it.value }.key
        val contentPixels =
            colors.entries.sumOf { (color, count) ->
                val contrast =
                    maxOf(
                        kotlin.math.abs(
                            android.graphics.Color.red(
                                color,
                            ) -
                                android.graphics.Color.red(
                                    background,
                                ),
                        ),
                        kotlin.math.abs(
                            android.graphics.Color.green(
                                color,
                            ) -
                                android.graphics.Color.green(
                                    background,
                                ),
                        ),
                        kotlin.math.abs(
                            android.graphics.Color.blue(
                                color,
                            ) -
                                android.graphics.Color.blue(
                                    background,
                                ),
                        ),
                    )
                if (contrast >= 16) count else 0
            }
        return contentPixels > 40
    }

    private fun hasCameraPanels(
        image: Bitmap,
    ): Boolean {
        var darkPixels = 0
        for (y in image.height / 10 until image.height * 9 / 10 step 16) {
            for (x in image.width / 10 until image.width * 9 / 10 step 16) {
                val pixel =
                    image.getPixel(
                        x,
                        y,
                    )
                if (
                    android.graphics.Color.red(
                        pixel,
                    ) < 160 &&
                        android.graphics.Color.green(
                            pixel,
                        ) < 160 &&
                        android.graphics.Color.blue(
                            pixel,
                        ) < 160
                )
                    darkPixels++
            }
        }
        return darkPixels > 200
    }

    private fun maximumReportTextBrightness(
        image: Bitmap,
    ): Int {
        val bounds =
            compose
                .onNodeWithTag(
                    "reportReceived.generating",
                )
                .fetchSemanticsNode()
                .boundsInRoot
        var maximum = 0
        for (y in
            bounds.top
                .toInt()
                .coerceAtLeast(
                    0,
                ) until
                bounds.bottom
                    .toInt()
                    .coerceAtMost(
                        image.height,
                    )) {
            for (x in
                bounds.left
                    .toInt()
                    .coerceAtLeast(
                        0,
                    ) until
                    bounds.right
                        .toInt()
                        .coerceAtMost(
                            image.width,
                        )) {
                maximum =
                    maxOf(
                        maximum,
                        android.graphics.Color.red(
                            image.getPixel(
                                x,
                                y,
                            ),
                        ),
                    )
            }
        }
        return maximum
    }

    private fun assertFocusedPreview(
        view: android.view.View,
    ) {
        val (field, isPrevious, isNext) =
            when (number) {
                247 ->
                    Triple(
                        "scan.examinationNumber",
                        false,
                        true,
                    )
                248 ->
                    Triple(
                        "scan.patientName",
                        true,
                        true,
                    )
                249 ->
                    Triple(
                        "scan.patientHeightCM",
                        true,
                        true,
                    )
                250 ->
                    Triple(
                        "scan.patientWeightKG",
                        true,
                        true,
                    )
                251 ->
                    Triple(
                        "scan.patientComplaints",
                        true,
                        true,
                    )
                252 ->
                    Triple(
                        "scan.examinationDescription",
                        true,
                        false,
                    )
                253 ->
                    Triple(
                        "scanSpeech.transcript",
                        false,
                        false,
                    )
                254 ->
                    Triple(
                        "settingsAI.temperature",
                        false,
                        true,
                    )
                255 ->
                    Triple(
                        "settingsAI.maxTokens",
                        true,
                        false,
                    )
                256 ->
                    Triple(
                        "workSettings.email",
                        false,
                        false,
                    )
                257 ->
                    Triple(
                        "subscriptionRecovery.input",
                        false,
                        false,
                    )
                258 ->
                    Triple(
                        "template.name",
                        false,
                        true,
                    )
                259 ->
                    Triple(
                        "template.content",
                        true,
                        false,
                    )
                260 ->
                    Triple(
                        "template.name",
                        false,
                        true,
                    )
                261 ->
                    Triple(
                        "template.content",
                        true,
                        false,
                    )
                262 ->
                    Triple(
                        "readyMade.search",
                        false,
                        false,
                    )
                else ->
                    error(
                        "No focused Preview registered for $number",
                    )
            }
        compose.waitUntil(
            15000,
        ) {
            androidx.core.view.ViewCompat
                .getRootWindowInsets(
                    view,
                )
                ?.isVisible(
                    androidx.core.view.WindowInsetsCompat.Type
                        .ime(),
                ) == true
        }
        compose
            .onNodeWithTag(
                field,
            )
            .assertIsFocused()
            .assertIsDisplayed()
            .assertIsEnabled()
        compose
            .onNodeWithTag(
                "keyboard.done",
            )
            .assertIsDisplayed()
            .assertIsEnabled()
        if (isPrevious)
            compose
                .onNodeWithTag(
                    "keyboard.previous",
                )
                .assertIsDisplayed()
                .assertIsEnabled()
        else
            compose
                .onNodeWithTag(
                    "keyboard.previous",
                )
                .assertDoesNotExist()
        if (isNext)
            compose
                .onNodeWithTag(
                    "keyboard.next",
                )
                .assertIsDisplayed()
                .assertIsEnabled()
        else
            compose
                .onNodeWithTag(
                    "keyboard.next",
                )
                .assertDoesNotExist()
    }

    companion object {
        @JvmStatic
        @Parameterized.Parameters(
            name = "case {0}",
        )
        fun cases(): List<Array<Int>> {
            val selected =
                InstrumentationRegistry.getArguments()
                    .getString(
                        "previewCases",
                    )
                    ?.split(
                        ",",
                    )
                    ?.map { it.toInt() }
                    ?.toSet()
            require(
                selected == null ||
                    selected.isNotEmpty() &&
                        selected.all { it in 1..268 },
            )
            return (1..268)
                .filter { selected == null || it in selected }
                .map {
                    arrayOf(
                        it,
                    )
                }
        }
    }
}
