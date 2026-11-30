package com.medical.doglyad.ai.utility.mock

import android.content.Context
import com.medical.doglyad.ai.module.scanspeech.*
import com.medical.doglyad.ai.speech.*

class ScanSpeechTranscriptPreviewFixture constructor() {
    private val text =
        "Номер исследования: 00123. Пациент: Иванов Иван Иванович. Пол: мужской. Дата рождения: 15 марта 1978 года. Рост: 175 сантиметров. Вес: 82 килограмма. Жалобы: периодическая боль в правом подреберье. Описание исследования: печень не увеличена, контуры ровные, структура однородная."

    fun makeViewModel(
        context: Context,
        factory: ModulePreviewFactory,
        state: ScanSpeechStateInterface,
    ): ScanSpeechViewModel =
        ScanSpeechViewModel(
                arguments =
                    ScanSpeechArguments(
                        factory.examinationType,
                        { true },
                    ),
                context = context,
                speechController =
                    ScanSpeechTranscriptPreviewController(),
                container = factory.container,
                router = factory.router,
                messager = factory.messager,
                getSettingsAI = factory.getSettingsAI,
                getSubscriptionStatus =
                    factory.getSubscriptionStatus,
                observeSubscriptionStatus =
                    factory.observeSubscriptionStatus,
                onSubscriptionStatusUpdated =
                    factory.onSubscriptionStatusUpdated,
                onRefreshSubscriptionStatus =
                    factory.onRefreshSubscriptionStatus,
            )
            .apply {
                configureTranscriptPreview(
                    DSpeechTranscript(
                        text,
                        text,
                        factory.l10n.locale,
                        DSpeechEngine.speechRecognizer,
                        DSpeechCompletion.finished,
                    ),
                    state,
                )
            }
}
