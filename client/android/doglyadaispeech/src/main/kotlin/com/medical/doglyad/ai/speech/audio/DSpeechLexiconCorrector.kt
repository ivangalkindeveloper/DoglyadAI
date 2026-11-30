package com.medical.doglyad.ai.speech

import java.util.Locale
import kotlin.math.roundToInt

class DSpeechLexiconCorrector {
    private val termsByWordCount: Map<Int, List<DSpeechLexiconTerm>>
    private val maximumWordCount: Int
    private val localization: DSpeechLexiconLocalization
    private val medicalTermCorrections: Map<String, String>

    constructor(
        terms: List<String>,
        localization: DSpeechLexiconLocalization,
    ) {
        val vocabulary =
            terms
                .flatMap {
                    literalWords(
                        it,
                        localization,
                    )
                }
                .toSet()
        val corrections =
            localization.medicalTermCorrections.filter { (original, replacement) ->
                val words =
                    literalWords(
                        replacement,
                        localization,
                    )
                words.isNotEmpty() &&
                    words.all { it in vocabulary } &&
                    !characters(
                            original,
                        )
                        .any(
                            ::isNumber,
                        ) &&
                    !characters(
                            replacement,
                        )
                        .any(
                            ::isNumber,
                        ) &&
                    isNegated(
                        original,
                        localization,
                    ) ==
                        isNegated(
                            replacement,
                            localization,
                        ) &&
                    sides(
                        original,
                        localization,
                    ) ==
                        sides(
                            replacement,
                            localization,
                        ) &&
                    wordEndings(
                        original,
                        localization,
                    ) ==
                        wordEndings(
                            replacement,
                            localization,
                        )
            }
        val grouped = mutableMapOf<Int, MutableList<DSpeechLexiconTerm>>()
        for (text in terms) {
            val wordCount =
                text
                    .split(
                        ' ',
                    )
                    .count { it.isNotEmpty() }
            if (wordCount <= 1) continue
            val normalized =
                normalize(
                    text,
                    localization,
                )
            if (normalized.isEmpty()) continue
            grouped
                .getOrPut(
                    wordCount,
                ) {
                    mutableListOf()
                }
                .add(
                    DSpeechLexiconTerm(
                        text,
                        normalized,
                        wordEndings(
                            text,
                            localization,
                        ),
                        isNegated(
                            text,
                            localization,
                        ),
                        sides(
                            text,
                            localization,
                        ),
                    ),
                )
        }
        termsByWordCount = grouped
        maximumWordCount = grouped.keys.maxOrNull() ?: 0
        this.localization = localization
        medicalTermCorrections = corrections
    }

    fun correct(
        text: String,
        decodingSpans: List<DSpeechDecodingSpan> =
            emptyList(),
    ): String {
        val source =
            correctMedicalTerms(
                removingUnsupportedSuffix(
                    text,
                    decodingSpans,
                ),
            )
        if (maximumWordCount <= 1) return source
        val words =
            wordPattern
                .findAll(
                    source,
                )
                .toList()
        if (words.isEmpty()) return source
        val replacements =
            arrayOfNulls<Pair<String, Int>>(
                words.size,
            )
        val isConsumed =
            BooleanArray(
                words.size,
            )
        for (wordCount in maximumWordCount downTo 2) {
            val candidates = termsByWordCount[wordCount] ?: continue
            if (words.size < wordCount) continue
            for (start in 0..words.size - wordCount) {
                val range = start until start + wordCount
                if (range.any { isConsumed[it] }) continue
                if (
                    (start until start + wordCount - 1).any {
                        words[it].value.any { character -> character in ".;:!?" }
                    }
                )
                    continue
                val window =
                    source.substring(
                        words[start].range.first,
                        words[start + wordCount - 1].range.last +
                            1,
                    )
                val match =
                    bestMatch(
                        window,
                        candidates,
                    ) ?: continue
                replacements[start] =
                    render(
                        match,
                        window,
                    ) to wordCount
                for (index in range) isConsumed[index] = true
            }
        }
        val result =
            StringBuilder(
                source,
            )
        for (index in words.indices.reversed()) {
            val replacement = replacements[index] ?: continue
            result.replace(
                words[index].range.first,
                words[index + replacement.second - 1].range.last +
                    1,
                replacement.first,
            )
        }
        return result.toString()
    }

    private fun correctMedicalTerms(
        text: String,
    ): String {
        var result = text
        val keys =
            medicalTermCorrections.keys.sortedWith(
                compareByDescending<String> {
                        characters(
                                it,
                            )
                            .size
                    }
                    .thenBy { it },
            )
        for (original in keys) {
            val replacement =
                medicalTermCorrections.getValue(
                    original,
                )
            val expression =
                Regex(
                    "(?<![\\p{L}\\p{N}])" +
                        Regex.escape(
                            original,
                        ) +
                        "(?![\\p{L}\\p{N}])",
                    RegexOption.IGNORE_CASE,
                )
            val corrected =
                StringBuilder(
                    result,
                )
            for (match in
                expression
                    .findAll(
                        result,
                    )
                    .toList()
                    .asReversed()) {
                corrected.replace(
                    match.range.first,
                    match.range.last + 1,
                    render(
                        replacement,
                        match.value,
                    ),
                )
            }
            result = corrected.toString()
        }
        return result
    }

    private fun removingUnsupportedSuffix(
        text: String,
        spans: List<DSpeechDecodingSpan>,
    ): String {
        val match =
            Regex(
                    localization.nonClinicalSuffixPattern,
                    RegexOption.IGNORE_CASE,
                )
                .find(
                    text,
                ) ?: return text
        if (match.range.last + 1 != text.length) return text
        val covered = mutableSetOf<Int>()
        for (span in spans) {
            if (
                span.utf16Start < 0 ||
                    span.utf16Length <= 0 ||
                    span.utf16Start > text.length ||
                    span.utf16Length > text.length - span.utf16Start
            )
                return text
            val start =
                maxOf(
                    match.range.first,
                    span.utf16Start,
                )
            val end =
                minOf(
                    match.range.last + 1,
                    span.utf16Start + span.utf16Length,
                )
            if (start < end) {
                if (span.isSpeechDetected != false) return text
                covered.addAll(
                    start until end,
                )
            }
        }
        for (index in match.range) {
            if (text[index].isLetterOrDigit() && index !in covered) return text
        }
        if (covered.isEmpty()) return text
        return text
            .substring(
                0,
                match.range.first,
            )
            .trim()
    }

    private fun bestMatch(
        window: String,
        candidates: List<DSpeechLexiconTerm>,
    ): String? {
        if (
            characters(
                    window,
                )
                .any(
                    ::isNumber,
                )
        )
            return null
        val normalized =
            normalize(
                window,
                localization,
            )
        if (normalized.isEmpty()) return null
        val limit = (normalized.size * maximumDistanceRatio).roundToInt()
        if (limit <= 0) return null
        val isNegated =
            isNegated(
                window,
                localization,
            )
        val sides =
            sides(
                window,
                localization,
            )
        val endings =
            wordEndings(
                window,
                localization,
            )
        var best: DSpeechLexiconTerm? = null
        var bestDistance = Int.MAX_VALUE
        var runnerUpDistance = Int.MAX_VALUE
        for (term in candidates) {
            if (
                term.isNegated != isNegated ||
                    term.sides != sides ||
                    term.wordEndings != endings ||
                    kotlin.math.abs(
                        term.normalized.size -
                            normalized.size,
                    ) > limit
            )
                continue
            val distance =
                distance(
                    normalized,
                    term.normalized,
                    limit,
                )
            if (distance > limit) continue
            if (distance < bestDistance) {
                runnerUpDistance = bestDistance
                bestDistance = distance
                best = term
            } else if (distance < runnerUpDistance) runnerUpDistance = distance
        }
        val term = best ?: return null
        if (runnerUpDistance - bestDistance < minimumMargin) return null
        if (
            literalWords(
                term.text,
                localization,
            ) ==
                literalWords(
                    window,
                    localization,
                )
        )
            return null
        return term.text
    }

    private data class DSpeechLexiconTerm
    constructor(
        val text: String,
        val normalized: List<String>,
        val wordEndings: List<String>,
        val isNegated: Boolean,
        val sides: Set<DSpeechLexiconSide>,
    )

    private enum class DSpeechLexiconSide {
        left,
        right,
    }

    companion object {
        private val wordPattern =
            Regex(
                """\P{IsWhite_Space}+""",
            )

        private const val maximumDistanceRatio = 0.16
        private const val minimumMargin = 2

        private fun characters(
            text: String,
        ): List<String> =
            Regex(
                    "\\X",
                )
                .findAll(
                    text,
                )
                .map { it.value }
                .toList()

        private fun isLetter(
            character: String,
        ): Boolean =
            Character.isLetter(
                character.codePointAt(
                    0,
                ),
            )

        private fun isNumber(
            character: String,
        ): Boolean =
            Character.getType(
                character.codePointAt(
                    0,
                ),
            ) in
                setOf(
                    Character.DECIMAL_DIGIT_NUMBER.toInt(),
                    Character.LETTER_NUMBER.toInt(),
                    Character.OTHER_NUMBER.toInt(),
                )

        private fun words(
            text: String,
        ): List<String> {
            val result = mutableListOf<String>()
            val word = StringBuilder()
            for (character in
                characters(
                    text,
                )) {
                if (
                    isLetter(
                        character,
                    )
                )
                    word.append(
                        character,
                    )
                else if (word.isNotEmpty()) {
                    result.add(
                        word.toString(),
                    )
                    word.clear()
                }
            }
            if (word.isNotEmpty())
                result.add(
                    word.toString(),
                )
            return result
        }

        private fun wordEndings(
            text: String,
            localization: DSpeechLexiconLocalization,
        ): List<String> =
            literalWords(
                    text,
                    localization,
                )
                .map {
                    characters(
                            it,
                        )
                        .takeLast(
                            2,
                        )
                        .joinToString(
                            "",
                        )
                }

        private fun literalWords(
            text: String,
            localization: DSpeechLexiconLocalization,
        ): List<String> {
            var normalized =
                text.lowercase(
                    Locale.ROOT,
                )
            for ((source, target) in localization.literalCharacterReplacements) normalized =
                normalized.replace(
                    source,
                    target,
                )
            return words(
                normalized,
            )
        }

        private fun normalize(
            text: String,
            localization: DSpeechLexiconLocalization,
        ): List<String> {
            val result = mutableListOf<String>()
            for (character in
                characters(
                    text.lowercase(
                        Locale.ROOT,
                    ),
                )) {
                if (
                    !isLetter(
                        character,
                    ) &&
                        !isNumber(
                            character,
                        )
                )
                    continue
                if (character in localization.ignoredPhoneticCharacters) continue
                val mapped = localization.phoneticCharacterReplacements[character] ?: character
                if (result.lastOrNull() != mapped)
                    result.add(
                        mapped,
                    )
            }
            return result
        }

        private fun isNegated(
            text: String,
            localization: DSpeechLexiconLocalization,
        ): Boolean =
            words(
                    text.lowercase(
                        Locale.ROOT,
                    ),
                )
                .any {
                    Regex(
                            localization.negationPattern,
                            RegexOption.IGNORE_CASE,
                        )
                        .containsMatchIn(
                            it,
                        )
                }

        private fun sides(
            text: String,
            localization: DSpeechLexiconLocalization,
        ): Set<DSpeechLexiconSide> = buildSet {
            for (token in
                words(
                    text.lowercase(
                        Locale.ROOT,
                    ),
                )) {
                if (
                    Regex(
                            localization.leftSidePattern,
                            RegexOption.IGNORE_CASE,
                        )
                        .containsMatchIn(
                            token,
                        )
                )
                    add(
                        DSpeechLexiconSide.left,
                    )
                if (
                    Regex(
                            localization.rightSidePattern,
                            RegexOption.IGNORE_CASE,
                        )
                        .containsMatchIn(
                            token,
                        )
                )
                    add(
                        DSpeechLexiconSide.right,
                    )
            }
        }

        private fun distance(
            lhs: List<String>,
            rhs: List<String>,
            limit: Int,
        ): Int {
            if (lhs.isEmpty()) return rhs.size
            if (rhs.isEmpty()) return lhs.size
            var previous =
                IntArray(
                    rhs.size + 1,
                ) {
                    it
                }
            var current =
                IntArray(
                    rhs.size + 1,
                )
            for (lhsIndex in 1..lhs.size) {
                current[0] = lhsIndex
                var rowMinimum = current[0]
                for (rhsIndex in 1..rhs.size) {
                    val cost = if (lhs[lhsIndex - 1] == rhs[rhsIndex - 1]) 0 else 1
                    current[rhsIndex] =
                        minOf(
                            previous[rhsIndex] + 1,
                            current[rhsIndex - 1] + 1,
                            previous[rhsIndex - 1] + cost,
                        )
                    rowMinimum =
                        minOf(
                            rowMinimum,
                            current[rhsIndex],
                        )
                }
                if (rowMinimum > limit) return limit + 1
                val temporary = previous
                previous = current
                current = temporary
            }
            return previous[rhs.size]
        }

        private fun matchingCase(
            window: String,
            replacement: String,
        ): String =
            if (window.firstOrNull()?.isUpperCase() == true)
                replacement.replaceFirstChar { it.uppercase() }
            else replacement

        private fun render(
            replacement: String,
            window: String,
        ): String {
            val canonical =
                matchingCase(
                        window,
                        replacement,
                    )
                    .split(
                        ' ',
                    )
                    .filter { it.isNotEmpty() }
            val original =
                wordPattern
                    .findAll(
                        window,
                    )
                    .toList()
            if (canonical.size != original.size) return replacement
            val result =
                StringBuilder(
                    window,
                )
            for (index in original.indices.reversed()) {
                val source =
                    characters(
                        original[index].value,
                    )
                val leading =
                    source
                        .takeWhile {
                            !isLetter(
                                it,
                            ) &&
                                !isNumber(
                                    it,
                                )
                        }
                        .joinToString(
                            "",
                        )
                val trailing =
                    source
                        .takeLastWhile {
                            !isLetter(
                                it,
                            ) &&
                                !isNumber(
                                    it,
                                )
                        }
                        .joinToString(
                            "",
                        )
                result.replace(
                    original[index].range.first,
                    original[index].range.last + 1,
                    leading + canonical[index] + trailing,
                )
            }
            return result.toString()
        }
    }
}
