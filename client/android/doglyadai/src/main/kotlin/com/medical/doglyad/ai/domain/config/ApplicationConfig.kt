package com.medical.doglyad.ai.domain

import kotlinx.serialization.*
import kotlinx.serialization.descriptors.SerialDescriptor
import kotlinx.serialization.encoding.Decoder
import kotlinx.serialization.encoding.Encoder
import kotlinx.serialization.json.*

@OptIn(ExperimentalSerializationApi::class)
@KeepGeneratedSerializer
@Serializable(with = ApplicationConfig.Serializer::class)
data class ApplicationConfig
constructor(
    val isServiceAvailable: Boolean,
    val serviceAvailability: ServiceAvailability,
    val subscriptionMode: SubscriptionMode,
    val contactEmail: String,
    val locale: LocaleConfig,
    val actualVersion: Version,
    val update: UpdateConfig,
    val legal: LegalConfig,
    val network: NetworkConfig,
    val entitlements: Map<SubscriptionType, SubscriptionEntitlement>,
    val ultrasound: UltrasoundConfig,
    val history: HistoryConfig,
    val scan: ScanConfig,
    val scanSpeech: ScanSpeechConfig,
    val templateAdd: TemplateAddConfig,
    val templateEdit: TemplateEditConfig,
    val readyMadeTemplateList: ReadyMadeTemplateListConfig,
    val workSettings: WorkSettingsConfig,
    val settingsAI: SettingsAIConfig,
) {
    object Serializer : KSerializer<ApplicationConfig> {
        private val delegate = generatedSerializer()

        override val descriptor: SerialDescriptor get() = delegate.descriptor

        override fun serialize(encoder: Encoder, value: ApplicationConfig) {
            delegate.serialize(encoder, value)
        }

        override fun deserialize(decoder: Decoder): ApplicationConfig {
            val input = decoder as? JsonDecoder ?: throw SerializationException("Application config requires JSON")
            val values = input.decodeJsonElement().jsonObject.toMutableMap()
            val defaults = mapOf(
                "isServiceAvailable" to JsonPrimitive(false),
                "actualVersion" to input.json.encodeToJsonElement(Version.default),
                "network" to input.json.encodeToJsonElement(NetworkConfig.default),
                "ultrasound" to input.json.encodeToJsonElement(UltrasoundConfig.default),
                "history" to input.json.encodeToJsonElement(HistoryConfig.default),
            )
            for ((key, value) in defaults) {
                if (values[key] == null || values[key] == JsonNull) values[key] = value
            }
            val rawEntitlements = values["entitlements"] ?: throw SerializationException("Missing entitlements")
            val entitlements = input.json.decodeFromJsonElement<Map<String, SubscriptionEntitlement>>(rawEntitlements)
            values["entitlements"] = input.json.encodeToJsonElement(entitlements.filterKeys { key ->
                SubscriptionType.entries.any { it.name == key }
            })
            val config = input.json.decodeFromJsonElement(delegate, JsonObject(values))
            if (!listOf(
                config.scan.examinationNumberMaxLength,
                config.scan.patientNameMaxLength,
                config.scan.patientHeightCMMaxLength,
                config.scan.patientWeightKGMaxLength,
                config.scan.patientComplaintsMaxLength,
                config.scan.examinationDescriptionMaxLength,
                config.scanSpeech.transcriptMaxLength,
                config.templateAdd.nameMaxLength,
                config.templateAdd.contentMaxLength,
                config.templateEdit.nameMaxLength,
                config.templateEdit.contentMaxLength,
                config.readyMadeTemplateList.searchMaxLength,
                config.workSettings.emailMaxLength,
                config.settingsAI.temperatureMaxLength,
                config.settingsAI.maxTokensMaxLength,
            ).all { it > 0 }) {
                throw SerializationException("Module input limits must be positive")
            }
            return config
        }
    }
}
