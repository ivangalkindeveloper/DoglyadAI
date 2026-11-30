
@MainActor
protocol DNeuralUltrasoundFoundationModelProviderProtocol {
    var isAvailable: Bool {
        get
    }

    func makeModel() throws -> any DNeuralUltrasoundModelProtocol
}
