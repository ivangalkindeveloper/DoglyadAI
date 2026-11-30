import Foundation

struct UltrasoundExaminationNeuralModelConfig: Codable {
    let temperature: Double
    let maxTokens: Int
    let maxContextTokens: Int
    let prompt: String
    let proposalPrompt: String

    init(
        temperature: Double,
        maxTokens: Int,
        maxContextTokens: Int,
        prompt: String,
        proposalPrompt: String,
    ) {
        self.temperature = temperature
        self.maxTokens = maxTokens
        self.maxContextTokens = maxContextTokens
        self.prompt = prompt
        self.proposalPrompt = proposalPrompt
    }
}

extension UltrasoundExaminationNeuralModelConfig {
    static let `default` = UltrasoundExaminationNeuralModelConfig(
        temperature: 0,
        maxTokens: 0,
        maxContextTokens: 0,
        prompt: "",
        proposalPrompt: "",
    )
}

extension UltrasoundExaminationNeuralModelConfig {
    init(
        from decoder: Decoder,
    ) throws {
        let values = try decoder.container(
            keyedBy: CodingKeys.self,
        )
        temperature = try values.decode(
            Double.self,
            forKey: .temperature,
        )
        maxTokens = try values.decode(
            Int.self,
            forKey: .maxTokens,
        )
        maxContextTokens = try values.decode(
            Int.self,
            forKey: .maxContextTokens,
        )
        prompt = try values.decode(
            String.self,
            forKey: .prompt,
        )
        proposalPrompt = try values.decodeIfPresent(
            String.self,
            forKey: .proposalPrompt,
        ) ?? ""
    }

    private enum CodingKeys: String, CodingKey {
        case temperature, maxTokens, maxContextTokens, prompt, proposalPrompt
    }
}
