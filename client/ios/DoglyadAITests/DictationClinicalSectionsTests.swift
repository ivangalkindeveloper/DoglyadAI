@testable import DoglyadAINeuralModel
import Foundation
import Testing

struct DictationClinicalSectionsTests {
    init() {}

    @Test(
        "Identity and absence of complaints cannot supply an ultrasound description",
    )
    func rejectsNonClinicalDescription() throws {
        for (quote, value) in [("Patient: Claire Wilson.", "Patient: Claire Wilson."), ("Complaints. No complaints.", "No complaints.")] {
            let result = try DNeuralUltrasoundProposalProcessor.validate(
                generated: .init(
                    proposals: [item(
                        id: .examinationDescription,
                        value: value,
                        evidence: quote,
                    )],
                ),
                request: request(
                    text: quote,
                ),
            )
            #expect(
                result.proposals.isEmpty,
            )
            #expect(
                !result.proposals.contains {
                    $0.id == .examinationDescription
                },
            )
        }
    }

    @Test(
        "A short model complaint is preserved with a warning about the missing continuation",
    )
    func completesComplaint() throws {
        let text = "He complains of painful urination. No visible blood. Right kidney measures 110 mm. No calculi."
        let request = request(
            text: text,
        )
        let generated = DNeuralUltrasoundProposalGenerationResponse(
            proposals: [
                item(
                    id: .patientComplaints,
                    value: "painful urination",
                    evidence: "He complains of painful urination.",
                ),
                item(
                    id: .examinationDescription,
                    value: "Right kidney measures 110 mm. No calculi.",
                    evidence: "Right kidney measures 110 mm. No calculi.",
                ),
            ],
        )
        let result = try DNeuralUltrasoundProposalProcessor.validate(
            generated: generated,
            request: request,
        )
        let complaint = try #require(
            result.proposals.first {
                $0.id == .patientComplaints
            },
        )
        #expect(
            complaint.value == .text(
                "painful urination",
            ),
        )
        #expect(
            complaint.accuracy == .questionable,
        )
    }

    @Test(
        "An invented complaint without literal evidence is never completed",
    )
    func rejectsInventedComplaint() throws {
        let text = "On ultrasound no free fluid. Patient: Helen Carter."
        let result = try DNeuralUltrasoundProposalProcessor.validate(
            generated: .init(
                proposals: [
                    item(
                        id: .patientComplaints,
                        value: "No complaints.",
                        evidence: "Patient: Helen Carter.",
                    ),
                    item(
                        id: .examinationDescription,
                        value: "No free fluid.",
                        evidence: "On ultrasound no free fluid.",
                    ),
                ],
            ),
            request: request(
                text: text,
            ),
        )
        #expect(
            !result.proposals.contains {
                $0.id == .patientComplaints
            },
        )
    }

    @Test(
        "The next patient field cannot be appended to complaints",
    )
    func stopsBeforeMetadata() throws {
        let text = "Complaints: Pain at night. Patient: Helen Carter. On ultrasound no free fluid."
        let result = try DNeuralUltrasoundProposalProcessor.validate(
            generated: .init(
                proposals: [
                    item(
                        id: .patientComplaints,
                        value: "Pain at night.",
                        evidence: "Complaints: Pain at night.",
                    ),
                    item(
                        id: .examinationDescription,
                        value: "no free fluid.",
                        evidence: "On ultrasound no free fluid.",
                    ),
                ],
            ),
            request: request(
                text: text,
            ),
        )
        #expect(
            result.proposals.first {
                $0.id == .patientComplaints
            }?.value == .text(
                "Pain at night.",
            ),
        )
    }

    @Test(
        "Mixed model sections remain visible for physician review",
    )
    func separatesMixedDescription() throws {
        let text = "The patient complains of upper abdominal pain. No vomiting. Pancreatic head measures 22 mm. No free fluid."
        let result = try DNeuralUltrasoundProposalProcessor.validate(
            generated: .init(
                proposals: [
                    item(
                        id: .patientComplaints,
                        value: "upper abdominal pain",
                        evidence: text,
                    ),
                    item(
                        id: .examinationDescription,
                        value: text,
                        evidence: text,
                    ),
                ],
            ),
            request: request(
                text: text,
            ),
        )
        #expect(
            result.proposals.first {
                $0.id == .patientComplaints
            }?.value == .text(
                "upper abdominal pain",
            ),
        )
        #expect(
            result.proposals.first {
                $0.id == .examinationDescription
            }?.value == .text(
                text,
            ),
        )
        #expect(
            result.proposals.allSatisfy {
                $0.accuracy == .questionable
            },
        )
    }

    private func request(
        text: String,
    ) -> DNeuralUltrasoundDictationParseRequest {
        DNeuralUltrasoundDictationParseRequest(
            text: text,
            examinationTypeId: "abdominalCavity",
            examinationTypeTitle: "Unit-test examination",
            locale: Locale(
                identifier: "en",
            ),
            allowedFields: DNeuralUltrasoundVoiceFieldId.allCases,
            localization: VoiceLocalizationTestSupport.dictation(
                locale: Locale(
                    identifier: "en",
                ),
            ),
        )
    }

    private func item(
        id: DNeuralUltrasoundVoiceFieldId,
        value: String,
        evidence: String,
    ) -> DNeuralUltrasoundProposalGenerationItem {
        DNeuralUltrasoundProposalGenerationItem(
            fieldId: id,
            value: value,
            sourceQuote: evidence,
        )
    }
}
