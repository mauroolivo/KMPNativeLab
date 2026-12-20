import SwiftUI

struct FixtureRatesView: View {
    @State private var viewModel = FixtureRatesViewModel()

    var body: some View {
        @Bindable var viewModel = viewModel
        Form {
            Section("Fixture Request") {
                Picker("Currency pair", selection: $viewModel.reverse) {
                    Text("EUR → USD").tag(false)
                    Text("USD → EUR").tag(true)
                }
                .onChange(of: viewModel.reverse) { viewModel.selectionChanged() }

                switch viewModel.requestStatus {
                case .idle: Text("No rate requested")
                case .loading: ProgressView("Loading rate…")
                case .success(let rate): rateLabel(rate)
                case .failure(let message): Text(message).foregroundStyle(.red)
                }

                Button("Refresh", action: viewModel.refresh)
                if case .failure = viewModel.requestStatus {
                    Button("Retry", action: viewModel.refresh)
                }
            }

            Section("Fixture Stream · EUR → USD") {
                Text(viewModel.streamStatus)
                ForEach(Array(viewModel.updates.enumerated()), id: \.offset) { _, rate in
                    rateLabel(rate)
                }
                if viewModel.isStreaming {
                    Button("Stop Updates", action: viewModel.stopStream)
                } else {
                    Button("Start Updates", action: viewModel.startStream)
                }
            }
        }
        .navigationTitle("Fixture Rates")
        .onDisappear { viewModel.disappear() }
    }

    private func rateLabel(_ millionths: Int64) -> some View {
        LabeledContent("Rate (millionths)", value: millionths.formatted())
    }
}
