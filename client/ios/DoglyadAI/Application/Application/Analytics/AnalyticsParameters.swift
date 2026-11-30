struct AnalyticsParameters {
    static let empty = AnalyticsParameters()
    private let values: [AnalyticsParameter: AnalyticsValue]

    init(
        values: [AnalyticsParameter: AnalyticsValue] = [:],
    ) {
        self.values = values
    }

    var firebaseParameters: [String: Any] {
        Dictionary(
            uniqueKeysWithValues: values.map { key, value in
                (key.rawValue, value.firebaseValue)
            },
        )
    }

    func merging(
        other: AnalyticsParameters,
    ) -> AnalyticsParameters {
        AnalyticsParameters(
            values: values.merging(
                other.values,
            ) { _, new in
                new
            },
        )
    }
}
