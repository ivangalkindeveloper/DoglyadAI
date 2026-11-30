@testable import DoglyadAINeuralModel
import Foundation
import NaturalLanguage

enum DNeuralUltrasoundDictationNaturalLanguageParser {
    static func parse(
        request: DNeuralUltrasoundDictationParseRequest,
    ) -> DNeuralUltrasoundDictationProposal {
        let labeled = DNeuralUltrasoundDictationLabeledFormParser.parse(
            request: request,
        )
        let explicit = DNeuralUltrasoundDictationExplicitFactsExtractor.extract(
            request: request,
        )
        let baseline = DNeuralUltrasoundDictationProposalReconciler.reconcile(
            request: request,
            labeled: labeled,
            explicit: explicit,
            generated: nil,
        )
        guard !baseline.proposals.contains(
            where: {
                $0.id == .patientName
            },
        ),
            request.allowedFields.contains(
                .patientName,
            ),
            let name = patientName(
                in: request,
            )
        else {
            return baseline
        }

        let naturalLanguage = DNeuralUltrasoundDictationProposal(
            source: .explicitFacts,
            proposals: [name],
        )
        return DNeuralUltrasoundDictationProposalReconciler.reconcile(
            request: request,
            labeled: labeled,
            explicit: explicit,
            generated: naturalLanguage,
        )
    }

    private static func patientName(
        in request: DNeuralUltrasoundDictationParseRequest,
    ) -> DNeuralUltrasoundVoiceFieldProposal? {
        let localization = request.localization
        let text = request.text
        let tagger = NLTagger(
            tagSchemes: [.nameType],
        )
        tagger.string = text
        tagger.setLanguage(
            NLLanguage(
                rawValue: request.locale.language.languageCode?.identifier ?? "",
            ),
            range: text.startIndex ..< text.endIndex,
        )
        var matches: [String] = []
        tagger.enumerateTags(
            in: text.startIndex ..< text.endIndex,
            unit: .word,
            scheme: .nameType,
            options: [.omitPunctuation, .omitWhitespace, .joinNames],
        ) { tag, range in
            guard tag == .personalName else {
                return true
            }
            let name = String(
                text[
                    range,
                ],
            ).trimmingCharacters(
                in: .whitespacesAndNewlines,
            )
            guard name.split(
                whereSeparator: \.isWhitespace,
            ).count >= 2 else {
                return true
            }
            let prefix = String(
                text[
                    ..<range.lowerBound,
                ].suffix(
                    48,
                ),
            )
            guard prefix.range(
                of: localization.pattern(
                    key: .naturalLanguagePatientCue,
                ),
                options: .regularExpression,
            ) != nil else {
                return true
            }
            matches.append(
                name,
            )
            return true
        }
        guard matches.count == 1, let name = matches.first,
              text.range(
                  of: name,
              ) != nil
        else {
            return nil
        }
        let value = DNeuralVoiceFieldValue.text(
            name,
        )
        return DNeuralUltrasoundVoiceFieldProposal(
            id: .patientName,
            value: value,
            sourceQuote: name,
            warnings: DNeuralUltrasoundDictationProposalValidator.warnings(
                fieldId: .patientName,
                value: value,
                sourceQuote: name,
                request: request,
            ),
        )
    }
}
