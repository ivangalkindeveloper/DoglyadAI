import DoglyadAINeuralModel

struct UltrasoundAudioParseResponse: Decodable {
    let transcript: String
    let result: DNeuralUltrasoundVoiceFormParseResponseDTO

    init(
        transcript: String,
        result: DNeuralUltrasoundVoiceFormParseResponseDTO,
    ) {
        self.transcript = transcript
        self.result = result
    }
}
