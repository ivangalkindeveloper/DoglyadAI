package com.medical.doglyad.ai.database

import android.content.Context
import kotlinx.serialization.json.Json

class DDatabase
constructor(
    private val storage: DKeyValueStoreInterface,
) : DDatabaseInterface {
    override val examinationReports =
        DExaminationReportsStore(
            storage,
        )
    override val examinationTemplates =
        DExaminationTemplatesStore(
            storage,
        )
    override val examinationDraft =
        DExaminationDraftStore(
            storage,
        )

    constructor(
        context: Context,
    ) : this(
        DEncryptedStore(
            context,
        ),
    )

    override suspend fun clearAll() = examinationDraft.clearAll()

    override suspend fun getAcceptedLegalDocumentDate(): String? =
        storage.read(
            DKeyValueKey.acceptedLegalDocumentDate.name,
        )

    override suspend fun getLegalAcceptedAt(): String? =
        storage.read(
            DKeyValueKey.legalAcceptedAt.name,
        )

    override suspend fun setAcceptedLegal(
        documentDate: String,
        acceptedAt: String,
    ) =
        storage.transaction { values ->
            values[DKeyValueKey.acceptedLegalDocumentDate.name] = documentDate
            values[DKeyValueKey.legalAcceptedAt.name] = acceptedAt
        }

    override suspend fun getSettingsAIData(): String? =
        storage.read(
            DKeyValueKey.settingsAI.name,
        )

    override suspend fun setSettingsAIData(
        value: String,
    ) =
        storage.write(
            DKeyValueKey.settingsAI.name,
            value,
        )

    override suspend fun getOnBoardingCompleted(): Boolean =
        getBool(
            DKeyValueKey.isOnBoardingCompleted,
            false,
        )

    override suspend fun setOnBoardingCompleted(
        isCompleted: Boolean,
    ) =
        setBool(
            DKeyValueKey.isOnBoardingCompleted,
            isCompleted,
        )

    override suspend fun getSelectedUltrasoundExaminationTemplateId(): String? =
        storage.read(
            DKeyValueKey.selectedUltrasoundExaminationTemplateId
                .name,
        )

    override suspend fun setSelectedUltrasoundExaminationTemplateId(
        value: String,
    ) =
        storage.write(
            DKeyValueKey.selectedUltrasoundExaminationTemplateId
                .name,
            value,
        )

    override suspend fun removeSelectedUltrasoundExaminationTemplateId() =
        storage.remove(
            DKeyValueKey.selectedUltrasoundExaminationTemplateId
                .name,
        )

    override suspend fun getSelectedUltrasoundExaminationTypeId(): String? =
        storage.read(
            DKeyValueKey.selectedUltrasoundExaminationTypeId
                .name,
        )

    override suspend fun setSelectedUltrasoundExaminationTypeId(
        value: String,
    ) =
        storage.write(
            DKeyValueKey.selectedUltrasoundExaminationTypeId
                .name,
            value,
        )

    override suspend fun getRecentUltrasoundExaminationTypeIds(): List<String> =
        storage
            .read(
                DKeyValueKey.recentUltrasoundExaminationTypeIds
                    .name,
            )
            ?.let {
                Json.decodeFromString(
                    it,
                )
            } ?: emptyList()

    override suspend fun setRecentUltrasoundExaminationTypeIds(
        values: List<String>,
    ) =
        storage.write(
            DKeyValueKey.recentUltrasoundExaminationTypeIds
                .name,
            Json.encodeToString(
                values,
            ),
        )

    override suspend fun getIsPhotoRemarks(): Boolean =
        getBool(
            DKeyValueKey.isPhotoRemarks,
            true,
        )

    override suspend fun setIsPhotoRemarks(
        isEnabled: Boolean,
    ) =
        setBool(
            DKeyValueKey.isPhotoRemarks,
            isEnabled,
        )

    override suspend fun getIsDescriptionRemarks(): Boolean =
        getBool(
            DKeyValueKey.isDescriptionRemarks,
            true,
        )

    override suspend fun setIsDescriptionRemarks(
        isEnabled: Boolean,
    ) =
        setBool(
            DKeyValueKey.isDescriptionRemarks,
            isEnabled,
        )

    override suspend fun getIsRemarksVisible(): Boolean =
        getBool(
            DKeyValueKey.isRemarksVisible,
            true,
        )

    override suspend fun setIsRemarksVisible(
        isVisible: Boolean,
    ) =
        setBool(
            DKeyValueKey.isRemarksVisible,
            isVisible,
        )

    override suspend fun getUserEmail(): String? =
        storage.read(
            DKeyValueKey.userEmail.name,
        )

    override suspend fun setUserEmail(
        value: String?,
    ) {
        if (value == null)
            storage.remove(
                DKeyValueKey.userEmail.name,
            )
        else
            storage.write(
                DKeyValueKey.userEmail.name,
                value,
            )
    }

    override suspend fun getIsNeedPatientConsent(): Boolean =
        getBool(
            DKeyValueKey.isNeedPatientConsent,
            true,
        )

    override suspend fun setIsNeedPatientConsent(
        isNeedPatientConsent: Boolean,
    ) =
        setBool(
            DKeyValueKey.isNeedPatientConsent,
            isNeedPatientConsent,
        )

    override suspend fun getIsRecommendationsIncluded(): Boolean =
        getBool(
            DKeyValueKey.isRecommendationsIncluded,
            true,
        )

    override suspend fun setIsRecommendationsIncluded(
        isIncluded: Boolean,
    ) =
        setBool(
            DKeyValueKey.isRecommendationsIncluded,
            isIncluded,
        )

    private suspend fun getBool(
        key: DKeyValueKey,
        default: Boolean,
    ): Boolean =
        storage
            .read(
                key.name,
            )
            ?.toBooleanStrict() ?: default

    private suspend fun setBool(
        key: DKeyValueKey,
        value: Boolean,
    ) =
        storage.write(
            key.name,
            value.toString(),
        )
}
