import DoglyadAINeuralModel
import Foundation

struct DNeuralUltrasoundUnavailableTestTransport {
    init() {}

    func parseTranscript(
        selectedNeuralModelId _: String,
        examinationTypeId _: String,
        transcript _: String,
    ) async throws -> DNeuralUltrasoundVoiceFormParseResponseDTO {
        throw DNeuralModelError.unavailable
    }
}
