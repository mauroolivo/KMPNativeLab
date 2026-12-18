# KMP Lab Journal

## Stage 0 — Setup

### 0.1 Toolchain inventory

Inspected on 2026-12-18. No software was installed and no global configuration was changed.

| Tool                        | Verified value                                                                                                                                                                                                                       |
| --------------------------- | ------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------ |
| macOS / architecture        | macOS 26.6.2, arm64; `uname -m` returned `arm64`                                                                                                                                                                                     |
| Xcode                       | 27.2, build 27B52; selected developer directory `/Applications/Xcode.app/Contents/Developer`                                                                                                                                         |
| Swift                       | 6.4.2 (`swift-driver` 1.168.6), target `arm64-apple-macosx26.0`                                                                                                                                                                      |
| iOS simulators              | Available runtimes iOS 18.2, 26.0, 26.5; iPhone 17 on iOS 26.0 and iPhone 12 mini on iOS 26.0 were booted; iPhone 17 on iOS 26.5 was booted; iPhone SE (3rd generation) on iOS 26.5 was shut down. iOS 27 runtimes were unavailable. |
| Android Studio              | Installed at `/Applications/Android Studio.app`, version 2026.1                                                                                                                                                                      |
| Android Studio bundled JDK  | JBR / OpenJDK 25.0.2, runtime build `25.0.2+-15348964-b329.117`                                                                                                                                                                      |
| Standalone Java             | Homebrew OpenJDK 17.0.15 at `/opt/homebrew/Cellar/openjdk@17/17.0.15/libexec/openjdk.jdk/Contents/Home`; `JAVA_HOME` is unset                                                                                                        |
| Android SDK                 | `ANDROID_HOME=/Users/mauro/Library/Android/sdk`; `ANDROID_SDK_ROOT` is unset. `adb` 37.0.1-15733141 is present. Installed platforms: android-36 and android-37.0. Build tools: 35.0.0 and 36.0.0. AVD: `Pixel_8`.                    |
| Git                         | Apple Git 2.54.0; repository initialized for this lab, no commit created                                                                                                                                                             |
| Kotlin / KMP / AGP / Gradle | Not generated yet; choose together after Android Studio creates the native project and wrapper.                                                                                                                                      |

Kotlin/JVM produces bytecode for the Java Virtual Machine and is used by Android builds. Kotlin/Native compiles Kotlin to native machine code for Apple targets and is used for the iOS framework. Building/signing Apple targets requires Apple's Xcode toolchain and SDKs, which are available only on macOS.

Compatibility was checked against official documentation on 2026-12-18:

- Kotlin Gradle configuration and compatibility table: https://kotlinlang.org/docs/gradle-configure-project.html. The current table lists Kotlin Gradle plugin 2.5.0 with fully supported Gradle 8.14–9.8.1 and AGP 8.8.2–9.4.1. Do not pair that Kotlin version with AGP 9.5.
- Android Gradle Plugin release compatibility: https://developer.android.com/build/releases/gradle-plugin. Current AGP 9.5 guidance lists Gradle 9.6 and JDK 17 as its minimum/default requirements, and SDK Build Tools 36.0.0.
- Android Studio Gradle JDK selection: https://developer.android.com/build/jdks. Android Studio's bundled runtime (JBR 25 here) runs the IDE; the project's Gradle JDK is a separate setting and must be checked in the generated project. The installed Java 17 is available if the selected Gradle/AGP combination requires it.

Do not install standalone Gradle or Kotlin. Use the generated Gradle wrapper. Confirm the selected Gradle JDK, Kotlin, Gradle and AGP versions after project generation against the compatibility table; avoid accepting a generated combination that falls outside the documented matrix.

### 0.2 Repository and fixture contract

The starting directory contained only the ten course Markdown documents and `.DS_Store`; no existing native project or Git repository was present. Initialized one repository and added `.gitignore`. No files were staged and no commit was made.

Shared fixture contract for this learning lab:

- Amounts at the shared conversion boundary are nonnegative signed 64-bit integer minor units (cents for EUR and USD). Native text input is parsed as a canonical decimal with a dot, digits before the dot, and zero to two fractional digits. Reject blank/malformed values, signs below zero, grouping separators, exponent notation, more than two fractional digits, `NaN`, infinities, and values outside the signed 64-bit minor-unit range. Zero is valid.
- Supported fixture currencies are uppercase `EUR` and `USD`. A same-currency conversion returns the input minor units unchanged and does not require a rate.
- Rates are positive integers in millionths: `EUR -> USD = 1_085_000`, exactly representing 1.085. No network/API data or implicit reverse rate is used. A missing directed rate is an error, including for a zero amount.
- For differing currencies, multiply integer minor units by rate millionths, divide by 1,000,000, and round to the nearest minor unit using half-up ties (for example, 1 cent at rate 1.5 becomes 2 cents). Reject if the multiplication or resulting value exceeds the signed 64-bit range; never allow integer wraparound.
- Required example: `100.00 EUR -> 108.50 USD` (`10_000 -> 10_850` minor units). Same-currency, zero, malformed/negative/non-finite/out-of-range input, absent-rate, and half-cent rounding behavior should be covered by shared and native parity tests as applicable.
- This fixed fixture is for learning only, not financial settlement or production-grade exchange-rate precision.

### Evidence and limitations

Evidence: local command output from `sw_vers`, `uname -m`, `xcodebuild -version`, `xcode-select -p`, `swift --version`, `xcrun simctl list devices available`, `java -version`, `/usr/libexec/java_home -V`, Android Studio bundle metadata/JBR, SDK directory inspection, `adb version`, and Git status. At Stage 0 there was no application or Gradle project, so no build applied. The generated project's active Gradle JDK and compatibility were checked in the Stage 1 note below.

## Stage 1 — Android project generated (1.1 still in progress)

Android Studio generated the project in `KMPNativeLabAndroid/`; the Gradle root and wrapper are inside that subdirectory, with app module `:app` and package `com.mauroolivo.kmpnativelabandroid`. The wrapper is Gradle 9.5.0, AGP is 9.3.3, and the Kotlin Compose plugin is 2.2.10. AGP 9 built-in Kotlin is enabled by default; its built-in KGP 2.2.10 matches the Compose plugin pin. The generated Gradle daemon criteria select Java 25, which resolved to Android Studio's installed JBR 25.0.2. Compile/target SDK are 37; SDK platform 37.0 and Build Tools 36.0.0 are installed. The generated project includes `:app` JVM and instrumentation test scaffolds and the `Pixel_8` AVD is present.

Compatibility note: Kotlin's current official Gradle compatibility table lists KGP 2.2.10 as fully supported through Gradle 8.14, not Gradle 9.5. AGP 9.3.3's built-in Kotlin integration supplies KGP 2.2.10 and the initial configuration proceeded, but this does not verify that Kotlin Multiplatform plugin 2.2.10 will work with this wrapper. Before Stage 3, align KGP/Compose/KMP with the chosen Gradle and AGP versions; KGP 2.5.0's published range includes Gradle 9.5 and AGP 9.3.3.

Verification attempted from the generated project root with the wrapper and JDK 25:

- `./gradlew --offline --version` succeeded and reported Gradle 9.5.0, launcher/daemon Java 25.0.2.
- `./gradlew --offline testDebugUnitTest assembleDebug` and `./gradlew --offline testDebugUnitTest` both stopped before tests/build because `com.android.tools.build:aapt2:9.3.3-15703166` is not cached for offline mode. No online resolution was attempted. Android source remains the generated Greeting screen and sample arithmetic unit test; no converter baseline or emulator run is verified.
- Android Studio-generated files were already staged in Git when inspected; their staging was left untouched.

### 1.1 Android baseline completed — 2026-12-18

Replaced the generated greeting in `KMPNativeLabAndroid/app/src/main/java/com/mauroolivo/kmpnativelabandroid/MainActivity.kt` with a native Compose screen: editable amount, EUR/USD source and destination selectors, and live result or error. `rememberSaveable` holds presentation state; like SwiftUI state, changing it causes the displayed content to update. UI text is in `app/src/main/res/values/strings.xml`.

The independent `CurrencyConverter.kt` implements the Stage 0 contract with signed `Long` minor units, the fixed 1,085,000-millionths EUR→USD rate, checked multiplication and half-up rounding. Same-currency conversions need no rate; USD→EUR returns a missing-rate error rather than inferring an inverse. Input accepts ASCII digits and an optional dot with up to two fractional digits, including a trailing dot, and rejects negative, malformed and out-of-range values. A Kotlin `object` is a singleton, while the sealed result variants make success and each error explicit. No network service, KMP module, or additional dependency was added. The amount field uses the contract's dot separator even if a device keyboard uses a different locale.

Verification from `KMPNativeLabAndroid/`:

- `./gradlew --offline :app:assembleDebug` **passed**. AAPT2 is now available in the local cache; unlike the earlier attempt, no online resolution was required. No dependency or version changes were made.
- Started `Pixel_8` and installed `app/build/outputs/apk/debug/app-debug.apk` with `adb install -r`, then launched `.MainActivity` with `adb shell am start`. On Android 17 / API 37 (`emulator-5554`), the displayed default was `100.00` EUR → `Result: 108.50 USD`. Captured `docs/android-stage-1.1-baseline.png` with `adb exec-out screencap -p`.
- Using emulator input and `uiautomator dump`, verified the selectors change the result: 100.00 USD→USD displays 100.00 USD; USD→EUR displays the missing-rate message. An input with more than two fractional digits displayed the invalid-amount message.
- Stage 1.2's unit tests and comprehensive contract/rounding/overflow coverage have **not** been run or added. The previously documented KGP/Gradle compatibility concern remains for Stage 3.

Existing staged generated files were preserved; the new edits are unstaged. No commit was made.

### 1.2 Android logic tests completed — 2026-12-18

Added `KMPNativeLabAndroid/app/src/test/java/com/mauroolivo/kmpnativelabandroid/CurrencyConverterTest.kt` with seven JVM tests: the 100.00 EUR→108.50 USD fixture; canonical input and zero; same-currency including `Long.MAX_VALUE`; absent USD→EUR rate including zero; values below, at and above a half-cent tie; malformed, negative, non-finite and out-of-range input; and the exact checked-multiplication boundary. At the fixture rate, 1.00 EUR produces 108.5 cents and rounds half-up to 109 cents. The largest amount whose intermediate multiplication fits is 85,008,037,206.03 EUR; the next cent returns `Overflow`.

From `KMPNativeLabAndroid/`, `./gradlew --offline :app:testDebugUnitTest :app:assembleDebug` **passed**: seven converter tests and the generated arithmetic test, with no failures or skips. XML results are in `app/build/test-results/testDebugUnitTest/` and the HTML report is `app/build/reports/tests/testDebugUnitTest/index.html`. No emulator, network resolution, dependency changes or new commit were needed.

Kotlin's `data class` supplies value-based equality, allowing the tests to compare `Success` results directly. The parser's nullable `Long?` represents an invalid parse internally; the public sealed `ConversionResult` translates that into explicit success or error variants. The prior compatibility warning remains for Stage 3; iOS behavior and parity remain unverified until Stage 2.
