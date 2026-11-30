enum UltrasoundReportGenerationServerStatus: String, Decodable, Sendable {
    case queued, generating, completed, failed, cancelled
}
