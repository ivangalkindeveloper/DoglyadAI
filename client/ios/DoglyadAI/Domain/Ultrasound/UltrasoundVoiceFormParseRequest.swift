struct UltrasoundVoiceFormParseRequest: Encodable, Sendable {
    private let selectedNeuralModelId: String
    private let ultrasoundExaminationTypeId: String
    private let transcript: String

    init(
        selectedNeuralModelId: String,
        ultrasoundExaminationTypeId: String,
        transcript: String,
    ) {
        self.selectedNeuralModelId = selectedNeuralModelId
        self.ultrasoundExaminationTypeId = ultrasoundExaminationTypeId
        self.transcript = transcript
    }
}
