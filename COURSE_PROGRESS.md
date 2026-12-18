# Course progress — shared handoff

The only live course status file. Update after every exercise. Keep detailed technical evidence in docs/KMP_LAB_JOURNAL.md.

## Resume here

- Current stage/exercise: 3.1
- IDE: Android Studio
- Status: Stage 2 complete; seven Swift and seven Android converter tests passed with matching fixtures.
- Next action: Open `03_KMP_SHARED_MODULE_PROMPT.md` in Android Studio and start 3.1 (KMP targets and source sets).
- Before creating the shared module, verify a compatible KGP, Compose plugin, AGP, and Gradle combination.

## Checklist

- [x] 0.1 Toolchain
- [x] 0.2 Repository and fixture contract
- [x] 1.1 Android baseline
- [x] 1.2 Android tests
- [x] 2.1 iOS baseline
- [x] 2.2 iOS tests and parity
- [ ] 3.1 KMP module and targets
- [ ] 3.2 Shared logic and tests
- [ ] 4.1 Android integration and verification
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
| Kotlin / KMP / AGP / Gradle                           | Built-in Kotlin / KGP 2.2.10, Compose plugin 2.2.10, AGP 9.3.3, Gradle wrapper 9.5.0; Gradle daemon JDK 25. KGP 2.2.10 is outside its documented fully supported Gradle 9.5 range; align/check before KMP stage. |
| Gradle root / wrapper command                         | `KMPNativeLabAndroid/`; `cd KMPNativeLabAndroid && ./gradlew <task>`                                                                                                                                             |
| Android app module / package / emulator               | `:app`, `com.mauroolivo.kmpnativelabandroid`; AVD `Pixel_8` available                                                                                                                                            |
| iOS project / target / scheme / simulator             | `KMPNativeLabIOS/KMPNativeLabIOS.xcodeproj`; target and scheme `KMPNativeLabIOS`; iPhone 17 / iOS 27.2 |
| Shared module / framework import name / Apple targets | Pending                                                                                                                                                                                                          |
| Export mechanism / async adapter                      | Pending                                                                                                                                                                                                          |

## Contract and decisions

- Fixture specification / rounding: Integer minor units; rates in millionths; half-up ties; exact inputs, failures and overflow rules in `docs/KMP_LAB_JOURNAL.md`.
- Native baselines: Standalone Compose and SwiftUI screens use independent Kotlin and Swift converters with the fixed EUR→USD fixture.
- Shared API decision: `convert(amountText, source, destination)` returns success with integer minor units or a typed domain failure. See the 2.2 journal entry.
- Direct integration configuration: Pending.
- Known constraints and unverified items: No reverse fixture rate. Native fixture parity passed; KMP export and integration are not yet implemented.
- Journal / evidence: `docs/KMP_LAB_JOURNAL.md`, `docs/ios-stage-2.1-baseline.png`.

## Last handoff (overwrite each time)

- Completed exercise: 2.2 iOS tests and parity.
- What changed: `KMPNativeLabIOS/KMPNativeLabIOSTests/CurrencyConverterTests.swift`, `KMPNativeLabIOS/KMPNativeLabIOS.xcodeproj/project.xcproj`, journal and progress.
- Verification: Seven Swift Testing cases passed on iPhone 17 / iOS 27.2 and seven Android JVM converter tests passed offline (30 matching assertions per platform). Commands and report locations are in the journal.
- Open issue: Verify KGP/Gradle compatibility before adding KMP. No native converter has been replaced yet.
- Next exercise, IDE and prompt: 3.1 KMP module and targets, Android Studio, `03_KMP_SHARED_MODULE_PROMPT.md`.
- Git checkpoint if approved: No commit made for 2.2.

Check off an exercise only after its required checks succeed, or record the explicitly accepted limitation. Do not mark optional work as completed if skipped.
