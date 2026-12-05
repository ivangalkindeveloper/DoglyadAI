import DependencyInitializer
import DoglyadAINetwork
import DoglyadAINeuralModel
import Foundation

extension InitializationProcess {
    static let stepsTier5 = StepSet(
        async: [
            AsyncInitializationStep<InitializationProcess>(
                title: "L10N",
                run: { (process: InitializationProcess) async throws in
                    let localization: Localization = try await process.httpClient!.get(
                        endPoint: "/l10n",
                    )
                    let l10n = try L10N(
                        localization: localization,
                    )
                    await MainActor.run {
                        process.l10n = l10n
                    }
                },
            ),
            AsyncInitializationStep<InitializationProcess>(
                title: "Ultrasound examination types",
                run: { (process: InitializationProcess) async throws in
                    let ultrasoundExaminationTypeGroups: [UltrasoundExaminationTypeGroup] = try await process.httpClient!.get(
                        endPoint: "/ultrasound/examination_types",
                    )
                    guard let ultrasoundExaminationTypeDefault = ultrasoundExaminationTypeGroups.lazy
                        .compactMap(
                            \.examinationTypes.first,
                        )
                        .first
                    else {
                        throw InitializationError.ultrasoundExaminationTypesEmpty
                    }
                    let ultrasoundExaminationTypesById = Dictionary(
                        uniqueKeysWithValues: ultrasoundExaminationTypeGroups
                            .flatMap(
                                \.examinationTypes,
                            )
                            .map {
                                ($0.id, $0)
                            },
                    )

                    await MainActor.run {
                        process.ultrasoundExaminationTypeGroups = ultrasoundExaminationTypeGroups
                        process.ultrasoundExaminationTypesById = ultrasoundExaminationTypesById
                        process.ultrasoundExaminationTypeDefault = ultrasoundExaminationTypeDefault
                    }
                },
            ),
            AsyncInitializationStep<InitializationProcess>(
                title: "Ultrasound examination neural models",
                run: { (process: InitializationProcess) async throws in
                    let ultrasoundExaminationNeuralModels: [UltrasoundExaminationNeuralModel] = try await process.httpClient!.get(
                        endPoint: "/ultrasound/examination_neural_models",
                    )
                    if ultrasoundExaminationNeuralModels.isEmpty {
                        throw InitializationError.ultrasoundExaminationNeuralModelsEmpty
                    }

                    await MainActor.run {
                        process.ultrasoundExaminationNeuralModels = ultrasoundExaminationNeuralModels
                        process.ultrasoundExaminationNeuralModelsById = Dictionary(
                            uniqueKeysWithValues: ultrasoundExaminationNeuralModels.map {
                                ($0.id, $0)
                            },
                        )
                        process.ultrasoundExaminationNeuralModelDefault = ultrasoundExaminationNeuralModels.first!
                    }
                },
            ),
            AsyncInitializationStep<InitializationProcess>(
                title: "Ultrasound dictation model factory",
                run: { (process: InitializationProcess) in
                    let config = await process.applicationConfig!.ultrasound.examinationNeuralModel
                    let locale = await process.language!.currentLocale
                    let repository = await process.ultrasoundReportRepository!

                    let parameters = DNeuralGenerationParameters(
                        temperature: config.temperature,
                        maxTokens: config.maxTokens,
                        maxContextTokens: config.maxContextTokens,
                    )

                    await MainActor.run {
                        process.examinationNeuralModelFactory = DNeuralUltrasoundModelFactory(
                            locale: locale,
                            proposalPrompt: config.proposalPrompt,
                            parameters: parameters,
                            parseTranscript: repository.parseTranscript,
                        )
                    }
                },
            ),
            AsyncInitializationStep<InitializationProcess>(
                title: "Subscription",
                run: { (process: InitializationProcess) async throws in
                    try await process.subscriptionBackendRepository!.configureIdentity()
                    guard await !process.applicationConfig!.subscriptionMode.isFullAccess else {
                        return
                    }
                    let configEntitlements = await process.applicationConfig!.entitlements
                    let status = try await process.subscriptionBackendRepository!.fetchStatus(
                        configEntitlements: configEntitlements,
                    )
                    await MainActor.run {
                        process.initialSubscriptionStatus = status
                    }
                },
            ),
            AsyncInitializationStep<InitializationProcess>(
                title: "Initial ultrasound conclusions",
                run: { (process: InitializationProcess) async throws in
                    #if DEBUG && DOGLYAD_REGRESSION
                        try await RegressionFixtures.prepareHistory(
                            repository: process.ultrasoundReportRepository!,
                        )
                    #endif
                    let count = try await process.ultrasoundReportRepository!.getReportsCount()
                    await MainActor.run {
                        process.initialUltrasoundReportsCount = count
                    }
                },
            ),
        ],
    )
}
