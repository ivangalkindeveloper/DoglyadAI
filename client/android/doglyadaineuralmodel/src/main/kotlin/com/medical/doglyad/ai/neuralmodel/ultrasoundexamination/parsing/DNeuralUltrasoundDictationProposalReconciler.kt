package com.medical.doglyad.ai.neuralmodel

object DNeuralUltrasoundDictationProposalReconciler {
    fun reconcile(
        request: DNeuralUltrasoundDictationParseRequest,
        labeled: DNeuralUltrasoundDictationProposal?,
        explicit: List<DNeuralUltrasoundVoiceFieldProposal>,
        generated: DNeuralUltrasoundDictationProposal?,
    ): DNeuralUltrasoundDictationProposal {
        val localization = request.localization
        val byId =
            mutableMapOf<DNeuralUltrasoundVoiceFieldId, DNeuralUltrasoundVoiceFieldProposal>()
        val sources = mutableMapOf<DNeuralUltrasoundVoiceFieldId, DNeuralDictationProposalSource>()
        fun insert(
            candidate: DNeuralUltrasoundVoiceFieldProposal,
            source: DNeuralDictationProposalSource,
        ) {
            if (candidate.id !in request.allowedFields) return
            val current = byId[candidate.id]
            if (current == null) {
                byId[candidate.id] = candidate
                sources[candidate.id] = source
                return
            }
            val isGenerated =
                when (source) {
                    DNeuralDictationProposalSource.localModel,
                    DNeuralDictationProposalSource.serverModel -> true
                    DNeuralDictationProposalSource.labeledDictation,
                    DNeuralDictationProposalSource.explicitFacts -> false
                }
            val isClinical =
                when (candidate.id) {
                    DNeuralUltrasoundVoiceFieldId.patientComplaints,
                    DNeuralUltrasoundVoiceFieldId.examinationDescription -> true
                    DNeuralUltrasoundVoiceFieldId.examinationNumber,
                    DNeuralUltrasoundVoiceFieldId.patientName,
                    DNeuralUltrasoundVoiceFieldId.patientGender,
                    DNeuralUltrasoundVoiceFieldId.patientDateOfBirth,
                    DNeuralUltrasoundVoiceFieldId.patientHeightCM,
                    DNeuralUltrasoundVoiceFieldId.patientWeightKG,
                    DNeuralUltrasoundVoiceFieldId.isPatientPreparedForExamination -> false
                }
            if (isGenerated && isClinical) {
                val isEquivalent =
                    equivalent(
                        current.value,
                        candidate.value,
                        candidate.id,
                        request,
                    )
                val warnings = candidate.warnings.toMutableList()
                if (!isEquivalent && DNeuralVoiceProposalWarning.textChanged !in warnings)
                    warnings.add(
                        DNeuralVoiceProposalWarning
                            .textChanged,
                    )
                if (!isEquivalent && DNeuralVoiceProposalWarning.ambiguousDictation !in warnings)
                    warnings.add(
                        DNeuralVoiceProposalWarning
                            .ambiguousDictation,
                    )
                byId[candidate.id] =
                    DNeuralUltrasoundVoiceFieldProposal(
                        candidate.id,
                        candidate.value,
                        candidate.sourceQuote,
                        candidate.accuracy,
                        warnings,
                    )
                sources[candidate.id] = source
                return
            }
            if (
                equivalent(
                    current.value,
                    candidate.value,
                    candidate.id,
                    request,
                )
            ) {
                val formatted = (candidate.value as? DNeuralVoiceFieldValue.Text)?.value
                val original = (current.value as? DNeuralVoiceFieldValue.Text)?.value
                if (
                    isClinical &&
                        candidate.warnings.isEmpty() &&
                        formatted != null &&
                        original != null &&
                        formatted.count { it in ".,;:!?" } >= original.count { it in ".,;:!?" }
                ) {
                    byId[candidate.id] =
                        DNeuralUltrasoundVoiceFieldProposal(
                            current.id,
                            candidate.value,
                            current.sourceQuote,
                            current.accuracy,
                            current.warnings,
                        )
                }
                return
            }
            var warnings = current.warnings.toMutableList()
            if (DNeuralVoiceProposalWarning.ambiguousDictation !in warnings)
                warnings.add(
                    DNeuralVoiceProposalWarning
                        .ambiguousDictation,
                )
            val isExplicit = source == DNeuralDictationProposalSource.explicitFacts
            var selected = current
            if (isClinical) {
                val isComplaintBounded =
                    candidate.id == DNeuralUltrasoundVoiceFieldId.patientComplaints &&
                        DNeuralUltrasoundDictationTextFacts(
                                current.sourceQuote,
                                request.locale,
                                localization,
                            )
                            .units
                            .isNotEmpty() &&
                        DNeuralUltrasoundDictationTextFacts(
                                candidate.sourceQuote,
                                request.locale,
                                localization,
                            )
                            .units
                            .isEmpty() &&
                        precedesFinding(
                            candidate.sourceQuote,
                            generated,
                            request.text,
                        ) &&
                        candidate.warnings.all {
                            it == DNeuralVoiceProposalWarning.ambiguousDictation
                        }
                if (
                    current.warnings.isNotEmpty() &&
                        ((isExplicit && candidate.warnings.isEmpty()) || isComplaintBounded) &&
                        current.sourceQuote.contains(
                            candidate.sourceQuote,
                        )
                ) {
                    selected = candidate
                    sources[candidate.id] = source
                    warnings =
                        (candidate.warnings + DNeuralVoiceProposalWarning.ambiguousDictation)
                            .toMutableList()
                }
            }
            byId[candidate.id] =
                DNeuralUltrasoundVoiceFieldProposal(
                    selected.id,
                    selected.value,
                    selected.sourceQuote,
                    DNeuralVoiceFieldAccuracy.questionable,
                    warnings,
                )
        }
        labeled?.proposals?.forEach {
            insert(
                it,
                DNeuralDictationProposalSource
                    .labeledDictation,
            )
        }
        explicit.forEach {
            insert(
                it,
                DNeuralDictationProposalSource.explicitFacts,
            )
        }
        generated?.proposals?.forEach {
            insert(
                it,
                generated.source,
            )
        }
        val source =
            generated?.source
                ?: if (labeled?.proposals?.isNotEmpty() == true)
                    DNeuralDictationProposalSource.labeledDictation
                else DNeuralDictationProposalSource.explicitFacts
        val proposals =
            request.allowedFields.mapNotNull { id ->
                val field = byId[id] ?: return@mapNotNull null
                val name = (field.value as? DNeuralVoiceFieldValue.Text)?.value
                if (id == DNeuralUltrasoundVoiceFieldId.patientName && name != null)
                    DNeuralUltrasoundVoiceFieldProposal(
                        id,
                        DNeuralVoiceFieldValue.Text(
                            DNeuralVoiceFieldValue
                                .normalizedPatientName(
                                    name,
                                    request.locale,
                                ),
                        ),
                        field.sourceQuote,
                        field.accuracy,
                        field.warnings,
                    )
                else field
            }
        return DNeuralUltrasoundDictationProposal(
            source,
            proposals,
            sources.toMap(),
        )
    }

    private fun precedesFinding(
        quote: String,
        generated: DNeuralUltrasoundDictationProposal?,
        text: String,
    ): Boolean {
        val finding =
            generated?.proposals?.firstOrNull { it.id.isExaminationDescription } ?: return false
        val complaintIndex =
            text.indexOf(
                quote,
            )
        val findingIndex =
            text.indexOf(
                finding.sourceQuote,
            )
        if (complaintIndex < 0 || findingIndex < 0 || complaintIndex + quote.length > findingIndex)
            return false
        return text
            .substring(
                complaintIndex + quote.length,
                findingIndex,
            )
            .all {
                it.isWhitespace() ||
                    Regex(
                            """\p{P}""",
                        )
                        .matches(
                            it.toString(),
                        )
            }
    }

    private fun equivalent(
        first: DNeuralVoiceFieldValue,
        second: DNeuralVoiceFieldValue,
        fieldId: DNeuralUltrasoundVoiceFieldId,
        request: DNeuralUltrasoundDictationParseRequest,
    ): Boolean {
        if (first == second) return true
        if (fieldId == DNeuralUltrasoundVoiceFieldId.examinationNumber) return false
        val firstText = (first as? DNeuralVoiceFieldValue.Text)?.value ?: return false
        val secondText = (second as? DNeuralVoiceFieldValue.Text)?.value ?: return false
        fun normalized(
            text: String,
        ): String =
            DNeuralUltrasoundDictationTextFacts.matches(
                    """[+-]?\p{Nd}+(?:[.,]\p{Nd}+)?|[\p{IsAlphabetic}\p{M}\p{Pc}\u200C\u200D&&[^_]]+|[<>≤≥±×/%]+""",
                    text.lowercase(
                        request.locale,
                    ),
                )
                .joinToString(
                    " ",
                )
        return normalized(
            firstText,
        ) ==
            normalized(
                secondText,
            )
    }
}
