//

import Observation
import SwiftUI

@Observable
private final class ConverterState {
    var amount = "100.00"
    var source: Currency = .eur
    var destination: Currency = .usd

    var result: ConversionResult {
        CurrencyConverter.convert(amount: amount, source: source, destination: destination)
    }
}

struct ContentView: View {
    @State private var state = ConverterState()

    var body: some View {
        @Bindable var state = state

        NavigationStack {
            Form {
                Section {
                    TextField("Amount", text: $state.amount)
                        .keyboardType(.numbersAndPunctuation)
                    Picker("From", selection: $state.source) {
                        currencyOptions
                    }
                    Picker("To", selection: $state.destination) {
                        currencyOptions
                    }
                } footer: {
                    Text("Use a decimal point and up to two fractional digits.")
                }

                Section("Result") {
                    resultView
                }

                Section {
                    NavigationLink("Fixture Rates") { FixtureRatesView() }
                }
            }
            .navigationTitle("Currency Converter")
        }
    }

    private var currencyOptions: some View {
        ForEach(Currency.allCases, id: \.self) { currency in
            Text(currency.rawValue).tag(currency)
        }
    }

    @ViewBuilder
    private var resultView: some View {
        switch state.result {
        case .success(let minorUnits):
            let cents = minorUnits % 100
            let fraction = cents < 10 ? "0\(cents)" : "\(cents)"
            let amount = "\(minorUnits / 100).\(fraction)"
            Text("\(amount) \(state.destination.rawValue)")
                .monospacedDigit()
        case .invalidAmount:
            Text("Enter a valid nonnegative amount.").foregroundStyle(.red)
        case .missingRate:
            Text("No fixture rate for this currency pair.").foregroundStyle(.red)
        case .overflow:
            Text("This amount is too large to convert.").foregroundStyle(.red)
        case .unsupportedResult:
            Text("Conversion result unavailable.").foregroundStyle(.red)
        }
    }
}

#Preview {
    ContentView()
}
