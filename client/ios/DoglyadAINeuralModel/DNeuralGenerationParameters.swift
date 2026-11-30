import Foundation

public struct DNeuralGenerationParameters: Sendable {
    public let temperature: Double
    public let maxTokens: Int
    private let maxContextTokens: Int

    public init(
        temperature: Double,
        maxTokens: Int,
        maxContextTokens: Int,
    ) {
        self.temperature = temperature
        self.maxTokens = maxTokens
        self.maxContextTokens = maxContextTokens
    }
}
