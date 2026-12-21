# KMP Lab Capture Plan

## Evidence inventory

| Evidence                       | Status   | File or location                            | Use                                      |
| ------------------------------ | -------- | ------------------------------------------- | ---------------------------------------- |
| Android Stage 1 baseline       | Captured | `docs/android-stage-1.1-baseline.png`       | Independent Compose baseline             |
| Android Stage 4 baseline       | Captured | `docs/android-stage-4.1-baseline.png`       | Android native UI using shared converter |
| Android Stage 4 temporary rate | Captured | `docs/android-stage-4.1-temporary-rate.png` | Temporary rate UI during integration     |
| Android async loading          | Captured | `docs/android-stage-6.2-loading.png`        | Loading state                            |
| Android async fixture          | Captured | `docs/android-stage-6.2-async.png`          | Async/result state                       |
| Android Stage 6.4 fixture      | Captured | `docs/android-stage-6.4-fixture.png`        | Cross-platform fixture state             |
| iOS Stage 2 baseline           | Captured | `docs/ios-stage-2.1-baseline.png`           | Independent SwiftUI baseline             |
| iOS Stage 5 shared converter   | Captured | `docs/ios-stage-5.2-shared.png`             | SwiftUI consuming shared converter       |
| iOS Stage 6.4 converter        | Captured | `docs/ios-stage-6.4-converter.png`          | Cross-platform converter state           |

## Existing Android captures

### Android 1.1 baseline

- File: `docs/android-stage-1.1-baseline.png`
- Caption: Independent Jetpack Compose currency converter showing `100.00 EUR` and `108.50 USD`.
- Reproduce: Build and launch `:app`; keep default EUR→USD input, then capture Pixel_8.
- Source: `KMPNativeLabAndroid/app/src/main/java/com/mauroolivo/kmpnativelabandroid/MainActivity.kt`

### Android 4.1 shared converter

- File: `docs/android-stage-4.1-baseline.png`
- Caption: Android native UI after it is switched to the shared converter API.
- Reproduce: Run the Android app with the shared module integrated; verify EUR→USD output.
- Source: Android app UI and `:shared` module.

### Android 6.2 loading and async

- Files: `docs/android-stage-6.2-loading.png`, `docs/android-stage-6.2-async.png`
- Caption: Native Compose loading and loaded fixture-rate states.
- Reproduce: Open the Fixture Rates screen, start a request or stream, and capture loading, success and stream completion states.
- Source: Stage 6 Android ViewModel and Compose screen files recorded in the journal.

### Android 6.4 fixture

- File: `docs/android-stage-6.4-fixture.png`
- Caption: Cross-platform fixture with default conversion and loaded rate.
- Reproduce: Run `Pixel_8`; open the Fixture Rates screen; verify `108.50 USD` and loaded rate `1,085,000` millionths.
- Source: Android app and shared repository/bridge evidence.

## Existing iOS captures

### iOS 2.1 baseline

- File: `docs/ios-stage-2.1-baseline.png`
- Caption: Independent SwiftUI converter showing `100.00` and `108.50 USD`.
- Reproduce: Run `KMPNativeLabIOS` on iPhone 17/iOS 27.2 or compatible simulator with the default EUR→USD state.
- Source: `KMPNativeLabIOS/KMPNativeLabIOS/ContentView.swift` and native converter.

### iOS 5.2 shared converter

- File: `docs/ios-stage-5.2-shared.png`
- Caption: SwiftUI converter using the shared `CurrencyConverter` framework API.
- Reproduce: Run the simulator target after the shared framework build script and verify the expected conversion.
- Source: `KMPNativeLabIOS/KMPNativeLabIOS/CurrencyConverter.swift`, generated shared framework import.

### iOS 6.4 converter

- File: `docs/ios-stage-6.4-converter.png`
- Caption: iOS cross-platform converter state showing `108.50 USD`.
- Reproduce: Run iPhone 17/iOS 27.3; open the Fixture Rates/converter flow and capture the successful conversion.
- Source: iOS app and Swift bridge/client/view-model files.

## Missing captures

### iOS completed fixture stream

- Status: Missing
- Required state: Stream status `Completed`, at least the two expected fixture updates, and native SwiftUI layout.
- Reproduce: Start stream, wait for completion, capture iPhone 17 simulator.
- Add: `docs/ios-stage-7.2-stream-completed.png`

### iOS USD→EUR retry failure

- Status: Missing dedicated capture
- Required state: Missing-rate failure and visible Retry control.
- Reproduce: Select USD→EUR; refresh/retry; capture before changing selection.
- Add: `docs/ios-stage-7.2-missing-rate-retry.png`

### iOS loading and cancellation

- Status: Missing dedicated capture
- Required state: Loading indicator/status while request is active, then Back/Stop behavior.
- Reproduce: Navigate to Fixture Rates and start a request or stream, capture loading, then Stop or Back.
- Add: `docs/ios-stage-7.2-loading-stop.png`

### Android/iOS side-by-side comparison

- Status: Missing
- Required state: Both native apps showing the default `100.00 EUR` and `108.50 USD` conversion at comparable scale.
- Reproduce: Run Pixel_8 and iPhone 17 simultaneously or assemble a labeled comparison image from captures.
- Add: `docs/kmp-native-parity-comparison.png`

### Architecture diagram

- Status: Missing bitmap/source
- Required state: Native presentation, native state, thin adapter, KMP shared domain/repository, and Apple framework boundary.
- Reproduce: Create a simple editable diagram in the article source or a vector tool.
- Add: `docs/kmp-native-ui-shared-logic-architecture.png`

### Xcode build-phase evidence

- Status: Missing screenshot
- Required state: `Build KMP Framework` Run Script and `-framework KMPNativeLabShared` linker setting visible.
- Reproduce: Open the Xcode target Build Phases and Build Settings pages; capture full relevant sections.
- Add: `docs/ios-stage-7.2-xcode-build-integration.png`

### Gradle source tree and framework output

- Status: Missing publication capture
- Required state: `:shared` source sets and framework output path visible.
- Reproduce: Show `shared/src/commonMain`, `commonTest`, Android/iOS source sets and `build/xcode-frameworks/Debug/iphonesimulator27.3/`.
- Add: `docs/kmp-gradle-framework-output.png`

### Test output summaries

- Status: Text evidence exists; screenshots optional
- Required state: Swift 13/13 result and Android test summary.
- Reproduce: Use result-bundle/Gradle XML and include concise summary in article, not raw machine-local paths only.
- Add only if the editorial layout requires visible output: `docs/kmp-test-results-summary.png`

## Test evidence

Verified text/output evidence:

- Swift 13 tests passed on iPhone 17 / iOS 27.3 in the clean-clone audit.
- Shared tests and Android native tests passed across recorded stages.
- Android debug assembly passed in the disposable clone.
- Direct static framework inspection confirmed arm64 simulator architecture and an exported header.

Machine-local result bundles are not source-controlled evidence. Report counts and commands, and save only appropriate stable output or screenshots in `docs/`.

## Open captures not to label as evidence

Do not present these as completed unless they are actually captured:

- iOS physical-device run
- iOS Release/archive build
- signed app export
- live-network fixture screen
- XCFramework consumption in another project
- SwiftPM/CocoaPods package consumption
- CI clean-cache build

## Publication captions

Use concise factual captions:

- “Independent Android baseline: EUR 100.00 converts to USD 108.50.”
- “Independent iOS baseline: SwiftUI shows the same fixture conversion.”
- “Shared implementation integrated in Android Compose.”
- “Swift adapter uses the Objective-C export of `KMPNativeLabShared`."
- “iOS simulator test suite result: 13 passed.”
- “Cross-platform lab: native UI remains platform-owned; only domain and fixture repository logic are shared.”
