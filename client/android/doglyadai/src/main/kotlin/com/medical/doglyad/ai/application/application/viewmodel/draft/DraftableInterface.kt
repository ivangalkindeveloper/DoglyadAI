package com.medical.doglyad.ai.application.viewmodel

interface DraftableInterface<Draft, DraftSnapshot> {
    val draftAutosaver: DraftAutosaver<DraftSnapshot>

    suspend fun loadDraft(): Draft?

    fun applyDraft(
        draft: Draft,
    )

    suspend fun clearDraft()

    fun makeDraftSnapshot(): DraftSnapshot

    suspend fun saveDraftSnapshot(
        draft: DraftSnapshot,
    )

    fun onDraftSaveFailed(
        error: Throwable,
    )

    fun draftChangePublishers(): List<((() -> Unit) -> AutoCloseable)>

    suspend fun restoreDraft(): Boolean {
        val draft = loadDraft() ?: return false
        applyDraft(
            draft,
        )
        return true
    }

    fun startDraftAutosave() {
        draftAutosaver.start(
            draftChangePublishers(),
            ::makeDraftSnapshot,
            ::saveDraftSnapshot,
            ::onDraftSaveFailed,
        )
    }

    fun stopDraftAutosave() = draftAutosaver.stop()

    fun flushPendingDraftSave() = draftAutosaver.flush()

    suspend fun waitForPendingDraftSave() = draftAutosaver.waitForPendingSave()
}
