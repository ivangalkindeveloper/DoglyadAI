package com.medical.doglyad.ai.core.initialization

sealed class InitializationError protected constructor() : Exception() {
    data object noInternetConnection : InitializationError()

    data class serviceUnavailable
    constructor(
        val email: String,
    ) : InitializationError()

    data class serviceUnavailableFromCountry
    constructor(
        val email: String,
    ) : InitializationError()

    data class serviceUnavailableFromUnknownCountry
    constructor(
        val email: String,
    ) : InitializationError()

    data class newVersion
    constructor(
        val update:
            com.medical.doglyad.ai.domain.UpdateConfig,
    ) : InitializationError()

    data object ultrasoundExaminationTypesEmpty : InitializationError()

    data object ultrasoundExaminationNeuralModelsEmpty : InitializationError()

    data object common : InitializationError()
}
