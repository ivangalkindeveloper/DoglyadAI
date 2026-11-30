#if DEBUG
    struct DevelopmentPreviewData: Decodable {
        let application: ApplicationConfig
        let localization: Localization
        let examinationTypes: [UltrasoundExaminationTypeGroup]
        let neuralModels: [UltrasoundExaminationNeuralModel]
        let readyMadeTemplates: [UltrasoundExaminationReadyMadeTemplate]
        let products: BillingProductsResponse

        init(
            application: ApplicationConfig,
            localization: Localization,
            examinationTypes: [UltrasoundExaminationTypeGroup],
            neuralModels: [UltrasoundExaminationNeuralModel],
            readyMadeTemplates: [UltrasoundExaminationReadyMadeTemplate],
            products: BillingProductsResponse,
        ) {
            self.application = application
            self.localization = localization
            self.examinationTypes = examinationTypes
            self.neuralModels = neuralModels
            self.readyMadeTemplates = readyMadeTemplates
            self.products = products
        }
    }
#endif
