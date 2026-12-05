import Foundation

enum InitializationError: Error, Equatable {
    case noInternetConnection
    case serviceUnavailable(email: String)
    case serviceUnavailableFromCountry(email: String)
    case serviceUnavailableFromUnknownCountry(email: String)
    case newVersion(update: UpdateConfig)
    case ultrasoundExaminationTypesEmpty
    case ultrasoundExaminationNeuralModelsEmpty
    case common
}
