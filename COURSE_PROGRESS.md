# Course progress — shared handoff

The only live course status file. Update after every exercise. Keep detailed technical evidence in docs/KMP_LAB_JOURNAL.md.

## Resume here

- Current stage/exercise: 5.1
- IDE: Xcode
- Status: Stage 4.1 complete; Android uses the shared converter and emulator checks passed.
- Next action: Open `05_IOS_INTEGRATION_PROMPT.md` in Xcode and start direct framework integration.
- Limitations: The earlier iOS simulator test link emitted Kotlin/Native cache warnings; Xcode 27.2 app integration remains unverified.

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
- [ ] 5.1 Xcode direct integration
- [ ] 5.2 Swift adapter and regression checks
- [ ] 6.1 Shared async repository (Android Studio)
- [ ] 6.2 Android async UI (Android Studio)
- [ ] 6.3 Swift interoperability and async UI (Xcode)
- [ ] 6.4 Cross-platform checks (Xcode / Android Studio)
- [ ] 7.1 Distribution and integration audit
- [ ] 7.2 Setup guide, article and evidence

## Environment (fill in; never guess)

| Item                                                  | Actual value / evidence                                                                                                                                                                                          |
| ----------------------------------------------------- | ---------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- |
| macOS / host architecture                             | macOS 26.6.2 / arm64                                                                                                                                                                                             |
| Xcode / Swift / SDK / deployment target               | Xcode 27.2 (27B52), Swift 6.4.2 (project language mode Swift 5), simulator SDK and deployment target iOS 27.2 |
| Android Studio / SDK / JDK                            | Android Studio 2026.1; SDK `/Users/mauro/Library/Android/sdk` (platforms 36 and 37.0; build tools 35.0.0 and 36.0.0); bundled JBR 25.0.2, standalone Java 17.0.15                                                |
| Kotlin / KMP / AGP / Gradle                           | KMP and Compose plugins 2.5.0, AGP 9.3.3, Gradle wrapper 9.5.0; Gradle daemon JDK 25. Android and shared target builds passed; Xcode 27.2 is newer than Kotlin's listed 27.0. |
| Gradle root / wrapper command                         | `KMPNativeLabAndroid/`; `cd KMPNativeLabAndroid && ./gradlew <task>`                                                                                                                                             |
| Android app module / package / emulator               | `:app`, `com.mauroolivo.kmpnativelabandroid`; AVD `Pixel_8` available                                                                                                                                            |
| iOS project / target / scheme / simulator             | `KMPNativeLabIOS/KMPNativeLabIOS.xcodeproj`; target and scheme `KMPNativeLabIOS`; iPhone 17 / iOS 27.2 |
| Shared module / framework import name / Apple targets | `KMPNativeLabAndroid/shared` (`:shared`); framework/module `KMPNativeLabShared`; `iosArm64`, `iosSimulatorArm64`; Xcode import not yet verified. |
| Export mechanism / async adapter                      | Pending                                                                                                                                                                                                          |

## Contract and decisions

- Fixture specification / rounding: Integer minor units; rates in millionths; half-up ties; exact inputs, failures and overflow rules in `docs/KMP_LAB_JOURNAL.md`.
- Native baselines: Compose now uses the shared Kotlin converter; SwiftUI still uses its independent Swift converter. Both retain native UI.
- Shared API: `CurrencyConverter.convert(amountText, source, destination)` returns success with integer minor units or a typed domain failure. Shared fixture tests pass on Android and iOS simulator.
- Direct integration configuration: Pending.
- Known constraints and unverified items: No reverse fixture rate. iOS still uses its baseline converter. The iOS test linker emitted cache warnings, and Xcode 27.2 is newer than Kotlin's listed 27.0.
- Journal / evidence: `docs/KMP_LAB_JOURNAL.md`, `docs/ios-stage-2.1-baseline.png`.

## Last handoff (overwrite each time)

- Completed exercise: 4.1 Android integration and verification.
- What changed: Android app Gradle dependency, Compose imports, converter removal, Android integration tests, Stage 4 screenshots, journal and progress.
- Verification: Android Studio Gradle sync confirmed by the user; shared Android tests, app tests and emulator integration tests passed; the fixture and reversible propagation check passed. Details and screenshots are in the journal.
- Open issue: iOS app integration remains pending. Investigate earlier Kotlin/Native test-link cache warnings if they recur or affect integration.
- Next exercise, IDE and prompt: 5.1 direct framework integration, Xcode, `05_IOS_INTEGRATION_PROMPT.md`.
- Git checkpoint if approved: Stage 4 changes are uncommitted; existing last commit was `2a5a46d`.

Check off an exercise only after its required checks succeed, or record the explicitly accepted limitation. Do not mark optional work as completed if skipped.
