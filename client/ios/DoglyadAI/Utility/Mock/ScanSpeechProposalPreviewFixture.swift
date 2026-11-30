#if DEBUG
    import DoglyadAINeuralModel
    import DoglyadAIUI
    import Foundation

    @MainActor
    struct ScanSpeechProposalPreviewFixture {
        let state: ScanSpeechReviewProposalState
        private let automaticFieldIds: Set<DNeuralUltrasoundVoiceFieldId>

        init(
            scenario: Scenario,
            isSelected: Bool = false,
        ) {
            let patientName = DNeuralUltrasoundVoiceFieldProposal(
                id: .patientName,
                value: .text(
                    "Иванов Иван Иванович",
                ),
                sourceQuote: "Пациент Иванов Иван Иванович.",
                accuracy: .questionable,
            )
            let measurement = DNeuralUltrasoundVoiceFieldProposal(
                id: .patientHeightCM,
                value: .number(
                    175,
                ),
                sourceQuote: "Рост метр семьдесят пять, то есть сто семьдесят пять сантиметров.",
                warnings: [.numberMismatch, .unitMismatch],
            )
            let clinicalText = DNeuralUltrasoundVoiceFieldProposal(
                id: .examinationDescription,
                value: .text(
                    "Правая почка обычных размеров, контуры ровные, чёткие. В нижней чашечке определяется гиперэхогенное включение до 4 мм с акустической тенью. Чашечно-лоханочная система не расширена.",
                ),
                sourceQuote: "Левая почка обычных размеров, контуры ровные, чёткие. Конкрементов и расширения чашечно-лоханочной системы нет. Правую почку пока не оценивали.",
                warnings: [.sideMismatch, .negationMismatch, .textChanged],
            )
            let reviewProposals: [DNeuralUltrasoundVoiceFieldProposal] = switch scenario {
            case .patientNotPrepared:
                [DNeuralUltrasoundVoiceFieldProposal(
                    id: .isPatientPreparedForExamination,
                    value: .boolean(
                        false,
                    ),
                    sourceQuote: "Пациент не подготовлен к исследованию.",
                )]
            case .patientName: [patientName]
            case .measurement: [measurement]
            case .clinicalText: [clinicalText]
            case .multipleFields: [patientName, measurement, clinicalText]
            case .partialResult: [measurement]
            case .empty: []
            }
            let automaticProposals: [DNeuralUltrasoundVoiceFieldProposal] = switch scenario {
            case .multipleFields, .partialResult:
                [
                    DNeuralUltrasoundVoiceFieldProposal(
                        id: .examinationNumber,
                        value: .text(
                            "00123",
                        ),
                        sourceQuote: "Номер исследования ноль ноль сто двадцать три.",
                    ),
                    DNeuralUltrasoundVoiceFieldProposal(
                        id: .patientGender,
                        value: .gender(
                            .male,
                        ),
                        sourceQuote: "Пол мужской.",
                    ),
                ]
            case .patientNotPrepared, .patientName, .measurement, .clinicalText, .empty: []
            }
            let selectedFieldIds: Set<DNeuralUltrasoundVoiceFieldId> = switch scenario {
            case .multipleFields: [.patientName]
            case .patientNotPrepared, .patientName, .measurement, .clinicalText, .partialResult, .empty: []
            }
            state = ScanSpeechReviewProposalState(
                proposal: DNeuralUltrasoundDictationProposal(
                    source: .serverModel,
                    proposals: automaticProposals + reviewProposals,
                ),
                reviewProposals: reviewProposals,
                selectedFieldIds: isSelected ? Set(
                    reviewProposals.map(
                        \.id,
                    ),
                ) : selectedFieldIds,
            )

            automaticFieldIds = Set(
                automaticProposals.map(
                    \.id,
                ),
            )
        }

        enum Scenario: Hashable {
            case patientNotPrepared
            case patientName
            case measurement
            case clinicalText
            case multipleFields
            case partialResult
            case empty
        }

        func makeViewModel(
            container: DependencyContainer,
            messager: DMessager,
            router: DRouter,
        ) -> ScanSpeechViewModel {
            let model = ScanSpeechPreviewFactory.makeViewModel(
                container: container,
                messager: messager,
                router: router,
            )
            model.automaticFieldIds = automaticFieldIds
            model.emit(
                newState: state,
                animation: nil,
            )
            return model
        }
    }
#endif
