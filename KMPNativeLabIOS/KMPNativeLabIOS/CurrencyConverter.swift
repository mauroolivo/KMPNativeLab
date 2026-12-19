import KMPNativeLabShared

enum Currency: String, CaseIterable {
    case eur = "EUR"
    case usd = "USD"
}

enum ConversionResult: Equatable {
    case success(minorUnits: Int64)
    case invalidAmount
    case missingRate
    case overflow
    case unsupportedResult
}

enum CurrencyConverter {
    static func convert(amount: String, source: Currency, destination: Currency) -> ConversionResult {
        let result = KMPNativeLabShared.CurrencyConverter.shared.convert(
            amountText: amount, source: sharedCurrency(source), destination: sharedCurrency(destination)
        )

        switch result {
        case let success as ConversionResultSuccess:
            return .success(minorUnits: success.minorUnits)
        case is ConversionResultInvalidAmount:
            return .invalidAmount
        case is ConversionResultMissingRate:
            return .missingRate
        case is ConversionResultOverflow:
            return .overflow
        default:
            // Objective-C export presents the sealed interface as an open protocol in Swift.
            return .unsupportedResult
        }
    }

    private static func sharedCurrency(_ currency: Currency) -> KMPNativeLabShared.Currency {
        switch currency {
        case .eur: return .eur
        case .usd: return .usd
        }
    }
}
