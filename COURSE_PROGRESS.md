# Course progress — shared handoff

The only live course status file. Update after every exercise. Keep detailed technical evidence in docs/KMP_LAB_JOURNAL.md.

## Resume here

- Current stage/exercise: Complete
- IDE: VS Code
- Status: Stages 7.1 and 7.2 complete. Integration audit and publication materials have been documented from verified lab evidence.
- Next action: Mauro review, optional publication approval and follow-up production verification.
- Limitations: The repository deliberately uses Ktor MockEngine fixtures; no real service or platform networking engine is configured.

## Checklist

- [x] 0.1 Toolchain
- [x] 0.2 Repository and fixture contract
- [x] 1.1 Android baseline
- [x] 1.2 Android tests
- [x] 2.1 iOS baseline
- [x] 2.2 iOS tests and parity
- [x] 3.1 KMP module and targets
- [x] 3.2 Shared logic and tests
- [x] 4.1 Android integration and verification
- [x] 5.1 Xcode direct integration
- [x] 5.2 Swift adapter and regression checks
- [x] 6.1 Shared async repository (Android Studio)
- [x] 6.2 Android async UI (Android Studio)
- [x] 6.3 Swift interoperability and async UI (Xcode)
- [x] 6.4 Cross-platform checks (Xcode / Android Studio)
- [x] 7.1 Distribution and integration audit
- [x] 7.2 Setup guide, article and evidence

## Environment (fill in; never guess)

| Item                                                  | Actual value / evidence                                                                                                                                                                                                    |
| ----------------------------------------------------- | -------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- |
| macOS / host architecture                             | macOS 26.6.2 / arm64                                                                                                                                                                                                       |
| Xcode / Swift / SDK / deployment target               | Xcode 27.2 (27B52), Swift 6.4.2 (project language mode Swift 5), simulator SDK and deployment target iOS 27.2                                                                                                              |
| Android Studio / SDK / JDK                            | Android Studio 2026.1; SDK `/Users/mauro/Library/Android/sdk` (platforms 36 and 37.0; build tools 35.0.0 and 36.0.0); bundled JBR 25.0.2, standalone Java 17.0.15                                                          |
| Kotlin / KMP / AGP / Gradle                           | KMP and Compose plugins 2.5.0, AGP 9.3.3, Gradle wrapper 9.5.0; Gradle daemon JDK 25. Android and shared target builds passed; Xcode 27.2 is newer than Kotlin's listed 27.0.                                              |
| Gradle root / wrapper command                         | `KMPNativeLabAndroid/`; `cd KMPNativeLabAndroid && ./gradlew <task>`                                                                                                                                                       |
| Android app module / package / emulator               | `:app`, `com.mauroolivo.kmpnativelabandroid`; AVD `Pixel_8` available                                                                                                                                                      |
| iOS project / target / scheme / simulator             | `KMPNativeLabIOS/KMPNativeLabIOS.xcodeproj`; target and scheme `KMPNativeLabIOS`; iPhone 17 / iOS 27.2                                                                                                                     |
| Shared module / framework import name / Apple targets | `KMPNativeLabAndroid/shared` (`:shared`); framework/module `KMPNativeLabShared`; `iosArm64`, `iosSimulatorArm64`; Debug and Release Xcode simulator builds passed.                                                         |
| Export mechanism / async adapter                      | Objective-C framework export; request/Flow bridge returns `RateCancellationHandle` and terminal callback variants. Swift adapts them to async/await and AsyncThrowingStream; simulator tests observed Kotlin cancellation. |

## Contract and decisions

- Fixture specification / rounding: Integer minor units; rates in millionths; half-up ties; exact inputs, failures and overflow rules in `docs/KMP_LAB_JOURNAL.md`.
- Native apps: Compose calls the shared Kotlin converter directly; SwiftUI calls it through a thin Swift adapter. Both retain native presentation.
- Shared API: `CurrencyConverter.convert(amountText, source, destination)` returns success with integer minor units or a typed domain failure. Shared fixture tests pass on Android and iOS simulator.
- Android async UI: `RateViewModel` owns the repository and its request/Flow jobs in `viewModelScope`; refreshing cancels a superseded request, Stop cancels stream collection, and ViewModel clearing closes the repository.
- Swift cancellation bridge: `RateRepositoryBridge` returns an operation-specific `RateCancellationHandle`, reports one terminal result, and closes its repository/scope when its owner calls `close()`.
- Direct integration configuration: App-only Run Script before Compile Sources invokes `./gradlew --offline :shared:embedAndSignAppleFrameworkForXcode`; app-only script sandbox exception approved. Static link; no embedding.
- Known constraints and unverified items: No reverse fixture rate. iOS device execution is unverified. Kotlin/Native test linking emitted cached-archive warnings; Xcode 27.2 is newer than Kotlin's listed 27.0.
- Journal / evidence: `docs/KMP_LAB_JOURNAL.md`, `docs/android-stage-6.4-fixture.png`, `docs/ios-stage-6.4-converter.png`, `docs/android-stage-6.2-async.png`, `docs/android-stage-6.2-loading.png`, `docs/ios-stage-2.1-baseline.png`, `docs/ios-stage-5.2-shared.png`.

## Last handoff (overwrite each time)

- Completed exercise: 7.2 Publication materials.
- What changed: Added `docs/KMP_IOS_INTEGRATION_GUIDE.md`, `docs/KMP_SWIFT_INTEROP_CHEATSHEET.md`, `docs/ARTICLE_KMP_NATIVE_UI_SHARED_LOGIC.md`, and `docs/KMP_CAPTURE_PLAN.md`.
- Verification: Documents pass Markdown whitespace checks and are based on actual project files and recorded journal evidence. Android and iOS builds/tests, direct integration and cancellation evidence remain as documented in the journal.
- Open issue: External publication is not authorized. Physical-device, live-network, Release/archive, XCFramework/binary package, signing and CI checks remain open.
- Next exercise, IDE and prompt: Mauro review and optional revision; no automated course exercise remains.
- Git checkpoint: No commit created for 7.2.

Check off an exercise only after its required checks succeed, or record the explicitly accepted limitation. Do not mark optional work as completed if skipped.
