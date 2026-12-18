enum Currency: String, CaseIterable {
    case eur = "EUR"
    case usd = "USD"
}

enum ConversionResult: Equatable {
    case success(minorUnits: Int64)
    case invalidAmount
    case missingRate
    case overflow
}

enum CurrencyConverter {
    private static let rateScale: Int64 = 1_000_000
    private static let eurToUSDRate: Int64 = 1_085_000

    static func convert(amount: String, source: Currency, destination: Currency) -> ConversionResult {
        guard let minorUnits = parseMinorUnits(amount) else { return .invalidAmount }
        if source == destination { return .success(minorUnits: minorUnits) }
        guard source == .eur, destination == .usd else { return .missingRate }

        let (product, overflow) = minorUnits.multipliedReportingOverflow(by: eurToUSDRate)
        guard !overflow else { return .overflow }

        let (whole, remainder) = product.quotientAndRemainder(dividingBy: rateScale)
        return .success(minorUnits: whole + (remainder >= rateScale / 2 ? 1 : 0))
    }

    private static func parseMinorUnits(_ amount: String) -> Int64? {
        guard amount.wholeMatch(of: #/[0-9]+(?:\.[0-9]{0,2})?/#) != nil else { return nil }
        let parts = amount.split(separator: ".", omittingEmptySubsequences: false)
        let fraction = parts.count == 2 ? parts[1] : ""
        let digits = String(parts[0]) + fraction + String(repeating: "0", count: 2 - fraction.count)
        let significantDigits = digits.drop(while: { $0 == "0" })
        return significantDigits.isEmpty ? 0 : Int64(significantDigits)
    }
}