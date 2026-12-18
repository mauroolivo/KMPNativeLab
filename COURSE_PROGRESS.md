# Course progress — shared handoff

The only live course status file. Update after every exercise. Keep detailed technical evidence in docs/KMP_LAB_JOURNAL.md.

## Resume here

- Current stage/exercise: 2.1
- IDE: Xcode
- Status: Stage 1 complete; Android baseline and JVM contract tests pass.
- Next action: Open Xcode and follow `02_IOS_NATIVE_PROMPT.md` for the standalone SwiftUI baseline.
- Blockers: None for Stage 2; check KGP/Gradle compatibility before the KMP stage.

## Checklist

- [x] 0.1 Toolchain
- [x] 0.2 Repository and fixture contract
- [x] 1.1 Android baseline
- [x] 1.2 Android tests
- [ ] 2.1 iOS baseline
- [ ] 2.2 iOS tests and parity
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
| Xcode / Swift / SDK / deployment target               | Xcode 27.2 (27B52), Swift 6.4.2; simulators iOS 18.2, 26.0, 26.5 available; iOS deployment target pending project creation                                                                                       |
| Android Studio / SDK / JDK                            | Android Studio 2026.1; SDK `/Users/mauro/Library/Android/sdk` (platforms 36 and 37.0; build tools 35.0.0 and 36.0.0); bundled JBR 25.0.2, standalone Java 17.0.15                                                |
| Kotlin / KMP / AGP / Gradle                           | Built-in Kotlin / KGP 2.2.10, Compose plugin 2.2.10, AGP 9.3.3, Gradle wrapper 9.5.0; Gradle daemon JDK 25. KGP 2.2.10 is outside its documented fully supported Gradle 9.5 range; align/check before KMP stage. |
| Gradle root / wrapper command                         | `KMPNativeLabAndroid/`; `cd KMPNativeLabAndroid && ./gradlew <task>`                                                                                                                                             |
| Android app module / package / emulator               | `:app`, `com.mauroolivo.kmpnativelabandroid`; AVD `Pixel_8` available                                                                                                                                            |
| iOS project / target / scheme / simulator             | Pending                                                                                                                                                                                                          |
| Shared module / framework import name / Apple targets | Pending                                                                                                                                                                                                          |
| Export mechanism / async adapter                      | Pending                                                                                                                                                                                                          |

## Contract and decisions

- Fixture specification / rounding: Integer minor units; rates in millionths; half-up ties; exact inputs, failures and overflow rules in `docs/KMP_LAB_JOURNAL.md`.
- Native baselines: Android Compose screen uses a plain Kotlin converter and the fixed EUR→USD fixture; iOS pending.
- Direct integration configuration: Pending.
- Known constraints and unverified items: Reverse fixture rate is unavailable; iOS parity is not yet verified. KGP/Gradle compatibility needs review before Stage 3.
- Journal / evidence: `docs/KMP_LAB_JOURNAL.md`.

## Last handoff (overwrite each time)

- Completed exercise: 1.2 Android tests.
- What changed (paths): `KMPNativeLabAndroid/app/src/test/java/com/mauroolivo/kmpnativelabandroid/CurrencyConverterTest.kt`, `docs/KMP_LAB_JOURNAL.md`, `COURSE_PROGRESS.md`.
- Verification (pass/fail/unverified, exact evidence location): `./gradlew --offline :app:testDebugUnitTest :app:assembleDebug` passed; 7 converter tests and 1 generated test passed. Reports under `KMPNativeLabAndroid/app/build/reports/tests/testDebugUnitTest/`.
- Open issue: iOS parity remains unverified; check KGP/Gradle compatibility before adding KMP.
- Next exercise, IDE and prompt: 2.1 iOS baseline, Xcode, `02_IOS_NATIVE_PROMPT.md`.
- Git checkpoint if approved: Existing latest commit was `c1c1c65` at the start of 1.2; the 1.2 changes are uncommitted.

Check off an exercise only after its required checks succeed, or record the explicitly accepted limitation. Do not mark optional work as completed if skipped.
