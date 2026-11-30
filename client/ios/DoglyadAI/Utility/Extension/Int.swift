import Foundation

extension Int {
    func formattedCurrencyFromMinorUnits(
        code: String,
        locale: Locale = .autoupdatingCurrent,
    ) -> String {
        (Decimal(
            self,
        ) / 100).formatted(
            Decimal.FormatStyle.Currency(
                code: code,
                locale: locale,
            ),
        )
    }
}
