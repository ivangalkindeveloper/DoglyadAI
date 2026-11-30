import Foundation
import SwiftData

@Model
public final class SettingsAIDB: Codable {
    public var transcriberType: String?
    public var transcriptParserType: String?
    public var selectedNeuralModelId: String?
    public var isMarkdown: Bool
    public var temperature: Double?
    public var maxTokens: Int?

    public init(
        transcriberType: String? = nil,
        transcriptParserType: String? = nil,
        selectedNeuralModelId: String?,
        isMarkdown: Bool = false,
        temperature: Double?,
        maxTokens: Int?,
    ) {
        self.transcriberType = transcriberType
        self.transcriptParserType = transcriptParserType
        self.selectedNeuralModelId = selectedNeuralModelId
        self.isMarkdown = isMarkdown
        self.temperature = temperature
        self.maxTokens = maxTokens
    }

    public convenience init(
        from decoder: Decoder,
    ) throws {
        let values = try decoder.container(
            keyedBy: CodingKeys.self,
        )
        try self.init(
            transcriberType: values.decodeIfPresent(
                String.self,
                forKey: .transcriberType,
            ),
            transcriptParserType: values.decodeIfPresent(
                String.self,
                forKey: .transcriptParserType,
            ),
            selectedNeuralModelId: values.decodeIfPresent(
                String.self,
                forKey: .selectedNeuralModelId,
            ),
            isMarkdown: values.contains(
                .isMarkdown,
            ) ? values.decode(
                Bool.self,
                forKey: .isMarkdown,
            ) : false,
            temperature: values.decodeIfPresent(
                Double.self,
                forKey: .temperature,
            ),
            maxTokens: values.decodeIfPresent(
                Int.self,
                forKey: .maxTokens,
            ),
        )
    }

    public func encode(
        to encoder: Encoder,
    ) throws {
        var values = encoder.container(
            keyedBy: CodingKeys.self,
        )
        try values.encodeIfPresent(
            transcriberType,
            forKey: .transcriberType,
        )
        try values.encodeIfPresent(
            transcriptParserType,
            forKey: .transcriptParserType,
        )
        try values.encodeIfPresent(
            selectedNeuralModelId,
            forKey: .selectedNeuralModelId,
        )
        try values.encode(
            isMarkdown,
            forKey: .isMarkdown,
        )
        try values.encodeIfPresent(
            temperature,
            forKey: .temperature,
        )
        try values.encodeIfPresent(
            maxTokens,
            forKey: .maxTokens,
        )
    }

    private enum CodingKeys: String, CodingKey {
        case transcriberType, transcriptParserType, selectedNeuralModelId, isMarkdown, temperature, maxTokens
    }
}
