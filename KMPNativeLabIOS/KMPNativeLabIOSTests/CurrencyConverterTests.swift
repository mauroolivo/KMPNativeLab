import Testing
@testable import KMPNativeLabIOS

@MainActor
struct CurrencyConverterTests {
    @Test func convertsEurToUsdUsingFixtureRate() {
        #expect(CurrencyConverter.convert(amount: "100.00", source: .eur, destination: .usd)
            == .success(minorUnits: 10_850))
    }

    @Test func acceptsZeroAndCanonicalAmountFormats() {
        let amounts: [(String, Int64)] = [("0", 0), ("0.00", 0), ("1", 100), ("1.", 100), ("1.2", 120), ("001.23", 123)]
        for (input, expected) in amounts {
            #expect(CurrencyConverter.convert(amount: input, source: .eur, destination: .eur)
                == .success(minorUnits: expected), "Input: \(input.debugDescription)")
        }
        #expect(CurrencyConverter.convert(amount: "0", source: .eur, destination: .usd)
            == .success(minorUnits: 0))
    }

    @Test func sameCurrencyDoesNotRequireRateAndAcceptsMaximumAmount() {
        #expect(CurrencyConverter.convert(amount: "92233720368547758.07", source: .usd, destination: .usd)
            == .success(minorUnits: Int64.max))
    }

    @Test func missingReverseRateIsAnErrorEvenForZero() {
        for amount in ["0", "100.00"] {
            #expect(CurrencyConverter.convert(amount: amount, source: .usd, destination: .eur)
                == .missingRate, "Input: \(amount.debugDescription)")
        }
    }

    @Test func roundsBelowAtAndAboveHalfCentUp() {
        let amounts: [(String, Int64)] = [("0.99", 107), ("1.00", 109), ("1.01", 110)]
        for (input, expected) in amounts {
            #expect(CurrencyConverter.convert(amount: input, source: .eur, destination: .usd)
                == .success(minorUnits: expected), "Input: \(input.debugDescription)")
        }
    }

    @Test func rejectsInvalidOrOutOfRangeAmounts() {
        let invalidAmounts = [
            "", " ", ".5", "-1", "-0", "+1", "1,000", "1,23", "1.234",
            "1e2", "NaN", "Infinity", "-Infinity", "92233720368547758.08"
        ]
        for input in invalidAmounts {
            #expect(CurrencyConverter.convert(amount: input, source: .eur, destination: .eur)
                == .invalidAmount, "Input: \(input.debugDescription)")
        }
    }

    @Test func rejectsMultiplicationOverflowWithoutWrapping() {
        #expect(CurrencyConverter.convert(amount: "85008037206.03", source: .eur, destination: .usd)
            == .success(minorUnits: 9_223_372_036_854))
        #expect(CurrencyConverter.convert(amount: "85008037206.04", source: .eur, destination: .usd)
            == .overflow)
    }

    @Test func sharedBoundaryPreservesExactInt64AndTypedFailure() {
        let amount = "90071992547409.93"
        #expect(CurrencyConverter.convert(amount: amount, source: .usd, destination: .usd)
            == .success(minorUnits: 9_007_199_254_740_993))
        #expect(CurrencyConverter.convert(amount: amount, source: .usd, destination: .eur)
            == .missingRate)
    }
}
