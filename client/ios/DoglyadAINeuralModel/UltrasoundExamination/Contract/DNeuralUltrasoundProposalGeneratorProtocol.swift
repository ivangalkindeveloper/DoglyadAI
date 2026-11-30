
protocol DNeuralUltrasoundProposalGeneratorProtocol: DNeuralModelProtocol {
    func generateProposals(
        request: DNeuralUltrasoundDictationParseRequest,
    ) async throws -> DNeuralUltrasoundProposalGenerationResponse
}
