package com.medical.doglyad.ai.application.analytics

enum class AnalyticsAction(
    val rawValue: String,
) {
    voiceDictationReviewed(
        "voice_dictation_reviewed",
    ),
    voiceTranscriptEdited(
        "voice_transcript_edited",
    ),
    voiceProposalsGenerated(
        "voice_proposals_generated",
    ),
    voiceProposalApplied(
        "voice_proposal_applied",
    ),
    voiceFlowCancelled(
        "voice_flow_cancelled",
    ),
    subscriptionManageRestoreCompleted(
        "subscription_manage_restore_completed",
    ),
    subscriptionPurchaseCompleted(
        "subscription_purchase_completed",
    ),
    subscriptionRestoreCompleted(
        "subscription_restore_completed",
    ),
}
