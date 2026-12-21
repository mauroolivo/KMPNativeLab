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

## Stage 2 — Standalone native iOS

### 2.1 iOS baseline completed — 2026-12-18

Reused `KMPNativeLabIOS/KMPNativeLabIOS.xcodeproj` (target and scheme `KMPNativeLabIOS`, deployment target iOS 27.2). `ContentView.swift` uses `@State` to own an `@Observable` model, and `@Bindable` supplies SwiftUI control bindings. Observation availability was checked in the installed iOS 27.2 SDK's `Observation.swiftinterface`. The UI uses a dot and two-digit output to match the Android fixtures.

`CurrencyConverter.swift` implements the fixture independently of SwiftUI, Kotlin and Gradle. It uses `Int64` cents, a directed EUR→USD rate in millionths, checked multiplication and half-up rounding. A Swift enum distinguishes success, invalid input, missing rate and overflow. No external dependencies or nested repository were added.

From the repository root, with `SIM=E954B6A1-A2B2-4C0D-9AFB-29D57B8709A1` (iPhone 17, iOS 27.2) and `BUILD_DIR` a temporary derived-data directory:

- `xcodebuild -project KMPNativeLabIOS/KMPNativeLabIOS.xcodeproj -scheme KMPNativeLabIOS -configuration Debug -destination "platform=iOS Simulator,id=$SIM" -derivedDataPath "$BUILD_DIR" CODE_SIGNING_ALLOWED=NO build` returned **BUILD SUCCEEDED** with Xcode 27.2 (27B52) and Swift 6.4.2 (project language mode Swift 5). App Intents metadata was skipped because the app has no App Intents dependency.
- `xcrun simctl boot "$SIM"`, `xcrun simctl bootstatus "$SIM" -b`, `xcrun simctl install "$SIM" "$BUILD_DIR/Build/Products/Debug-iphonesimulator/KMPNativeLabIOS.app"`, and `xcrun simctl launch "$SIM" com.mauroolivo.KMPNativeLabIOS` succeeded. Captured the screen using `xcrun simctl io "$SIM" screenshot`; Vision text recognition confirmed `100.00` and `108.50 USD`. Evidence: `docs/ios-stage-2.1-baseline.png`.
- Only the default screen was verified. Swift unit tests, full Android fixture parity, and the shared-domain API decision are deferred to 2.2. No commit was made.

### 2.2 iOS tests and parity completed — 2026-12-18

Added `KMPNativeLabIOSTests`, an app-hosted unit-test target under the `KMPNativeLabIOS` scheme. The target uses Xcode's bundled Swift Testing (`@Test`, `#expect`) and `@testable import KMPNativeLabIOS`, so the tests exercise the converter built into the app. The suite runs on the main actor to match the app target's default isolation. Checked the target setup against the installed Xcode 27.2 `Unit Testing Bundle.xctemplate`; the `.xcproj` target wiring was confirmed with Xcode's `-convert-project` in a temporary project copy. No app behavior, deployment settings, or Android source changed.

The seven Swift cases mirror the seven Android converter cases, including all 30 assertions: default EUR→USD, canonical text and zero, same-currency at the signed 64-bit limit, missing reverse rate at zero and nonzero amounts, below/at/above the half-cent tie, invalid text, and the multiplication overflow boundary. In both implementations, `1.00 EUR` rounds to `1.09 USD`; `85008037206.03 EUR` still converts, while `85008037206.04 EUR` returns overflow. This verifies the scripted domain fixtures, not exhaustive parity or UI interactions.

Verification:

- From the root (Xcode 27.2 / Swift 6.4.2, iPhone 17 / iOS 27.2), with `RUN_DIR=$(mktemp -d)` and `SIM=E954B6A1-A2B2-4C0D-9AFB-29D57B8709A1`: `xcodebuild -project KMPNativeLabIOS/KMPNativeLabIOS.xcodeproj -scheme KMPNativeLabIOS -configuration Debug -destination "platform=iOS Simulator,id=$SIM" -derivedDataPath "$RUN_DIR/DerivedData" -resultBundlePath "$RUN_DIR/Parity.xcresult" -parallel-testing-enabled NO CODE_SIGNING_ALLOWED=NO test` returned **TEST SUCCEEDED**. `xcrun xcresulttool get test-results summary --path "$RUN_DIR/Parity.xcresult"` confirmed 7 passed, 0 failed, 0 skipped. The machine-local result bundle was `kmp-ios-parity.lm2j74/Parity.xcresult` under `$TMPDIR`.
- From `KMPNativeLabAndroid/`: `./gradlew --offline :app:testDebugUnitTest --tests 'com.mauroolivo.kmpnativelabandroid.CurrencyConverterTest'` returned **BUILD SUCCESSFUL**. `app/build/test-results/testDebugUnitTest/TEST-com.mauroolivo.kmpnativelabandroid.CurrencyConverterTest.xml` confirmed 7 passed, 0 failed, 0 errors, 0 skipped.

**Shared domain API for Stage 3.** Start with `convert(amountText: String, source: Currency, destination: Currency): ConversionResult` and a two-value currency enum (`EUR`, `USD`). Shared code validates canonical ASCII decimal input and returns either success with signed 64-bit minor units or a typed `InvalidAmount`, `MissingRate`, or `Overflow` result, not a localized message or thrown exception. It owns the fixture lookup and checked integer arithmetic: cents, rate millionths, and half-up ties; an out-of-range input is `InvalidAmount`, while an out-of-range multiplication is `Overflow`. Same currency requires no rate; the missing reverse rate remains an error even at zero. This is a domain contract, not a claim about the generated Swift interface.

The two native converters currently duplicate parsing, rate lookup, rounding and failure mapping; keep both baselines intact until their integration exercises. SwiftUI and Compose continue to own presentation state, input controls, lifecycle, localization, result formatting and error copy. If localized numeric input is introduced later, the native UI adapter can normalize it to canonical text before calling the shared converter. No KMP module was added and no commit was made. Next: Android Studio, `03_KMP_SHARED_MODULE_PROMPT.md`, exercise 3.1.

## Stage 3 — Shared KMP module

### 3.1 Targets and source sets completed — 2026-12-18

Updated the version catalog's Kotlin version from 2.2.10 to 2.5.0 for both the Compose compiler and new KMP plugin, retaining AGP 9.3.3, Gradle 9.5.0 and Java 25. Added `:shared` to the existing `KMPNativeLabAndroid/` Gradle root using `org.jetbrains.kotlin.multiplatform` and `com.android.kotlin.multiplatform.library`; the Android app remains a separate module. The shared Android target uses namespace `com.mauroolivo.kmpnativelab.shared`, compile SDK 37 and minimum SDK 24. Added `iosArm64` and `iosSimulatorArm64` targets; Intel simulator support was not required for this Apple Silicon host.

The Kotlin Multiplatform plugin supplies the shared source-set/target model and Kotlin/Native build tasks; the Android KMP library plugin integrates the module's Android target with AGP. The root build declares both aliases with `apply false`, making them available without applying them to the root; `shared/build.gradle.kts` applies them to `:shared`. The Kotlin catalog version aligns the KMP and Compose **compiler** plugins; it does not change the separate Compose UI BOM.

`commonMain` is for code compiled across targets; `commonTest` is for shared tests. `androidMain` is for Android-specific implementation and `iosMain` can hold Apple-specific implementation shared by the device and simulator targets through KMP's default hierarchy. These source-set directories need not exist until they contain code. For this exercise, `commonMain` contains only a temporary exported `SharedModule` marker to prove framework compilation and export; the converter and tests remain in the native projects until 3.2. Android host tests for the Android-KMP plugin are disabled by default and must be explicitly enabled when needed.

Configured `KMPNativeLabShared` as a **static** framework for each Apple target. Its code is linked into the consuming application; a dynamic framework would instead be a separately loaded binary that must be embedded and signed. Static linkage is the simpler starting point here; actual Xcode integration is deferred to Stage 5.

Compatibility sources consulted on 2026-12-18:

- Kotlin's [KMP compatibility guide](https://kotlinlang.org/docs/multiplatform/multiplatform-compatibility-guide.html) lists Kotlin 2.5.0 with Gradle 8.14–9.8.1 and AGP 8.8.2–9.4.1, and lists Xcode 27.0 rather than this machine's 27.2. [Compose compiler guidance](https://kotlinlang.org/docs/compose-compiler-migration-guide.html) aligns the Compose compiler version with Kotlin.
- Android's [AGP 9.3 notes](https://developer.android.com/build/releases/agp-9-3-0-release-notes) specify Gradle 9.5.0 minimum, JDK 17 minimum, and API 37 maximum. [Built-in Kotlin guidance](https://developer.android.com/build/migrate-to-built-in-kotlin#kgp-version) explains that a declared newer Kotlin plugin aligns the AGP runtime KGP dependency. The [Android-KMP plugin guide](https://developer.android.com/kotlin/multiplatform/plugin) documents the plugin arrangement and test opt-ins.
- [Gradle 9.5's compatibility table](https://docs.gradle.org/9.5.0/userguide/compatibility.html) supports running on Java 25 but states it was tested with Kotlin through 2.3.20. Kotlin's newer matrix lists 2.5.0 with Gradle 9.5; the successful local builds below are evidence, not a guarantee of all combinations or Xcode integration.

Verification from `KMPNativeLabAndroid/`:

- `./gradlew --offline :app:testDebugUnitTest :app:assembleDebug` initially failed because the Kotlin 2.5.0 Compose plugin was not cached. With permission, `./gradlew :app:testDebugUnitTest :app:assembleDebug` downloaded dependencies and passed.
- `./gradlew :shared:tasks --all` passed and listed `assembleAndroidMain`, `linkDebugFrameworkIosArm64`, `linkDebugFrameworkIosSimulatorArm64`, and `iosSimulatorArm64Test`.
- `./gradlew :app:testDebugUnitTest :app:assembleDebug :shared:assembleAndroidMain :shared:linkDebugFrameworkIosArm64 :shared:linkDebugFrameworkIosSimulatorArm64` passed. Android reports show 7 converter tests and 1 generated test, no failures or skips. AGP warned that `libandroidx.graphics.path.so` could not be stripped and packaged it unchanged.
- Frameworks were produced at `shared/build/bin/iosArm64/debugFramework/KMPNativeLabShared.framework` and `shared/build/bin/iosSimulatorArm64/debugFramework/KMPNativeLabShared.framework`. `file` identified each binary as a static archive, `xcrun lipo -archs` reported `arm64` for both, and the simulator framework header exported `SharedModule`. Generation used Xcode 27.2; importing or running the framework in Xcode was not tested.
- Gradle downloaded the Kotlin/Native distribution and LLVM dependencies with permission; it reported that files in the existing Kotlin 2.5.0 native bundle directory would be overwritten. No native app converter was changed and no commit was made.

### 3.2 Shared logic and tests completed — 2026-12-18

Replaced the temporary marker with `KMPNativeLabAndroid/shared/src/commonMain/kotlin/com/mauroolivo/kmpnativelab/shared/CurrencyConverter.kt`. It contains the same pure Kotlin currencies, typed result variants, canonical amount validation, directed fixture, checked multiplication and half-up rounding as the Android baseline. The shared API takes `amountText`, `source` and `destination`; presentation formatting remains native. No `expect`/`actual` declarations or platform-specific dependencies were needed.

Copied the existing contract tests to `shared/src/commonTest/kotlin/com/mauroolivo/kmpnativelab/shared/CurrencyConverterTest.kt` using `kotlin.test`; the original Android converter and tests remain intact for 4.1, and the independent iOS implementation remains intact for Stage 5. Added `kotlin("test")` to `commonTest` and opted into the Android-KMP plugin's host tests with `withHostTestBuilder {}.configure {}`. The seven cases mirror the native fixtures, including zero, missing reverse rate, invalid inputs, half-up ties and multiplication boundaries.

Verification from `KMPNativeLabAndroid/`:

- `./gradlew --offline :shared:tasks --all` identified `testAndroidHostTest` and `iosSimulatorArm64Test`. The first offline attempt at the combined build failed because `org.jetbrains.kotlin:kotlin-test:2.5.0` was not cached; Gradle could not store its configuration cache because of that unresolved dependency. The user approved downloading the missing test dependencies.
- `./gradlew :shared:testAndroidHostTest :shared:iosSimulatorArm64Test :shared:linkDebugFrameworkIosArm64 :shared:linkDebugFrameworkIosSimulatorArm64 :app:testDebugUnitTest :app:assembleDebug` returned **BUILD SUCCESSFUL**. XML reports under `shared/build/test-results/testAndroidHostTest/` and `shared/build/test-results/iosSimulatorArm64Test/` each recorded 7 tests, 0 failures, 0 errors and 0 skipped. The app baseline tests and debug build also passed.
- `:shared:linkDebugTestIosSimulatorArm64` emitted 304 `could not open` warnings referring to Kotlin/Native cached archive members, although linking and the simulator tests succeeded. The cause was not established; no shared toolchain cache was deleted or altered as a workaround. Keep this visible for later integration/debugging.
- The generated simulator framework header declares `CurrencyConverter`, `Currency`, `ConversionResult` and its result variants, including `convert(amountText:source:destination:)`. This verifies the exported header shape, not a Swift compiler import or app integration. Device and simulator frameworks were linked again; neither native app has switched to the shared converter.

The existing Stage 3.1 changes remain uncommitted. No new commit was made. Next: Stage 4.1 in Android Studio with `04_ANDROID_INTEGRATION_PROMPT.md`.

## Stage 4 — Android integration

### 4.1 Shared converter integration completed — 2026-12-19

Added `implementation(project(":shared"))` to `KMPNativeLabAndroid/app/build.gradle.kts`. `MainActivity.kt` now imports the shared `Currency`, `CurrencyConverter` and `ConversionResult`; amount/result formatting, Compose state and error copy remain Android-owned. Removed the redundant Android-only production converter and its duplicate contract test file; the full contract tests remain in shared `commonTest`.

Added `app/src/androidTest/java/com/mauroolivo/kmpnativelabandroid/ConverterIntegrationTest.kt` to verify the shared result appears in Compose, updates after amount editing, maps invalid input to Android error copy, and preserves shared currency selections across activity recreation before displaying the missing-rate error. No iOS app files changed.

Verification from `KMPNativeLabAndroid/`:

- `./gradlew --offline :app:dependencyInsight --configuration debugRuntimeClasspath --dependency shared` resolved `project :shared`, variant `androidRuntimeElements`, with the Android JVM runtime attributes. Gradle CLI configuration/build succeeded; the user confirmed that Android Studio's Gradle sync completed successfully.
- The initial offline instrumentation run could not resolve the uncached Android unified-test-platform runner artifact. With permission, an online Gradle run downloaded the missing test dependencies. During test authoring, a compilation error for the unavailable `onLast()` helper was corrected by indexing the matching nodes.
- `./gradlew --offline :shared:testAndroidHostTest :app:testDebugUnitTest :app:assembleDebug :app:connectedDebugAndroidTest` passed. Reports: `shared/build/test-results/testAndroidHostTest/` (7 shared tests, up to date from the previous successful run), `app/build/test-results/testDebugUnitTest/` (1 generated JVM test), and `app/build/outputs/androidTest-results/connected/debug/` (3 integration tests plus 1 generated instrumentation test; no failures or skips).
- Installed and launched the debug APK on the already-running `Pixel_8` emulator (Android 17 / API 37). Its default `100.00 EUR` displayed `108.50 USD`. Visual comparison with `docs/android-stage-1.1-baseline.png` showed the same screen layout and result, apart from the status-bar time; the new capture is `docs/android-stage-4.1-baseline.png`. The test runner removed the app after the first instrumentation run, so it was reinstalled before the manual check.
- Propagation check: temporarily changed only the shared EUR→USD fixture from `1_085_000` to `1_100_000` millionths, ran `./gradlew --offline :app:assembleDebug`, installed the rebuilt APK and observed `100.00 EUR → 110.00 USD`. Evidence: `docs/android-stage-4.1-temporary-rate.png` (intentionally non-contract fixture). Restored `1_085_000`, reran the offline tests/build, reinstalled the final APK, and observed `108.50 USD` again. The shared source has no remaining diff from the committed fixture.

The prior iOS Kotlin/Native test-link cache warnings remain unresolved and iOS framework integration is not yet verified. No commit was made; the last existing commit at the start of this exercise was `2a5a46d`.

## Stage 6 — Async repository and native interop

### 6.1 Shared async repository completed — 2026-12-19

Added pinned dependency versions to the Android Gradle version catalog: Ktor 3.6.3 and kotlinx.coroutines 1.11.0. Applied Kotlin serialization plugin 2.5.0, aligned with the Kotlin compiler. Ktor's Kotlinx JSON content-negotiation module supplies the serializer runtime. Added common dependencies for Ktor client core, JSON content negotiation, and MockEngine, plus coroutines core. Common tests use `kotlinx-coroutines-test`. No platform engines are configured because the course repository uses a deterministic mock transport and must not contact a live service.

Compatibility/references checked on 2026-12-19:

- Ktor [release notes](https://ktor.io/docs/releases.html) show 3.6.3 released 2026-12-17; Ktor [client testing](https://ktor.io/docs/client-testing.html) documents MockEngine for tests, and [client engines](https://ktor.io/docs/client-engines.html) documents per-platform engines/defaults. Ktor's [multiplatform tutorial](https://ktor.io/docs/client-create-multiplatform-application.html) demonstrates kotlinx.coroutines 1.11.0 and common coroutine dependencies. Kotlin [serialization docs](https://kotlinlang.org/docs/serialization.html) describe multiplatform JSON support; its compiler plugin uses the project Kotlin version.
- Added `shared/src/commonMain/kotlin/com/mauroolivo/kmpnativelab/shared/RateRepository.kt`. The public no-argument repository creates an HttpClient configured with `ContentNegotiation` and a Ktor `MockEngine` that responds from a fixed JSON fixture. Its host is `fixture.invalid` and is intercepted by MockEngine; no network request is made. Tests can inject another engine internally to vary the payload/status. To use real service data later, replace the fixture engine with selected platform engines and an approved endpoint.
- `loadRate(source, destination)` is cancellable and maps success to `RateQuote`, non-success HTTP statuses to `HttpFailure(statusCode)`, malformed JSON or nonpositive rate data to `InvalidResponse`, and absent directed pairs to `MissingRate`. Cancellation is rethrown, not converted to a domain error. Unexpected transport exceptions are not swallowed. `close()` closes the client.
- `observeFixtureUpdates()` is a cold Flow: each collector starts with 1.085, waits 250 ms, then emits 1.090. It owns no long-lived scope; collection lifetime/cancellation belongs to the caller. The repository owns the client, and callers must call `close()` when done.
- `RateRepositoryTest.kt` covers default fixture decoding, malformed JSON/nonpositive rates, missing pairs, HTTP 503, ordered Flow values, cancelling Flow collection, and cancellation reaching the suspended MockEngine request.

Verification from `KMPNativeLabAndroid/`:

- `./gradlew :shared:testAndroidHostTest :shared:iosSimulatorArm64Test :shared:linkDebugFrameworkIosArm64 :shared:linkDebugFrameworkIosSimulatorArm64 :app:testDebugUnitTest :app:assembleDebug` returned **BUILD SUCCESSFUL**. Android shared reports contain 7 converter + 6 repository tests (13 total, no failures/errors/skips); iOS simulator shared reports contain the same 13 passing tests. The app JVM test and Android debug assembly passed.
- Gradle linked both iOS frameworks. The regenerated binary header at `shared/build/bin/iosSimulatorArm64/debugFramework/KMPNativeLabShared.framework/Headers/KMPNativeLabShared.h` exposes `RateRepository.init()`, callback-shaped `loadRate(source:destination:completionHandler:)`, `observeFixtureUpdates()` as the raw exported Kotlin Flow protocol, and `close()`. This confirms Objective-C framework API shape only; the Swift adapter/Flow bridge and actual Swift call are deferred to 6.3.
- Kotlin/Native linking again emitted warnings that it could not open cached archive members under `~/.konan/.../klib/cache/ios_simulator_arm64-gSTATIC-system`; the Gradle task and 13 iOS simulator tests nevertheless passed. The cache issue remains unresolved; no cache deletion was attempted.

No Android UI, Swift implementation or live networking was added. Next: Stage 6.2, connect the shared repository to the native Android UI.

### 6.2 Android async UI completed — 2026-12-19

Connected the native Compose converter screen to the common `RateRepository` through an Android `RateViewModel`. A separate async-rate panel automatically loads the selected currency pair and offers Refresh/Retry, loading, loaded-rate and typed-error presentation. Changing either currency starts a new lookup. Refreshing cancels the previous request first, so an obsolete request cannot overwrite the latest result. Shared converter behavior remains unchanged and continues to use its deterministic conversion fixture.

The streaming example is intentionally separate from request/response refresh: Observe updates collects `observeFixtureUpdates()` and displays the most recent quote; Stop updates cancels collection. Both jobs use `viewModelScope`, so ViewModel clearing cancels outstanding work and closes the repository-owned Ktor client. The app-local `RateDataSource` boundary allows deterministic ViewModel tests without changing the shared API. Expected `IOException` request failures are displayed for retry; coroutine cancellation is rethrown, and unrelated programming/runtime exceptions are not hidden.

Added three Android JVM tests covering a missing-rate error followed by successful retry, cancellation of a superseded request and cancellation on ViewModel clearing, and Flow collection cancellation when stopped. Extended Compose instrumentation coverage to refresh the default rate and observe the second Flow fixture. Captured the running native screen at `docs/android-stage-6.2-async.png`.

The MockEngine HTTP fixture waits 1.5 seconds before returning its fixed response so the loading presentation is observable during manual use. This is a local deterministic delay, not simulated network traffic; the separate fixture Flow retains its 250 ms interval. Captured the in-progress spinner and "Loading rate" state in `docs/android-stage-6.2-loading.png`.

Verification from `KMPNativeLabAndroid/`:

- `./gradlew --offline :shared:allTests` returned **BUILD SUCCESSFUL**; the common tests passed on Android host and iOS simulator targets. Kotlin/Native again logged inaccessible cached archive-member warnings, but all tasks completed successfully.
- `./gradlew --offline :app:testDebugUnitTest :app:connectedDebugAndroidTest :app:assembleDebug` returned **BUILD SUCCESSFUL** on Pixel_8 / Android 17. Three new ViewModel tests and the existing JVM sample passed; all four converter integration tests plus the sample instrumentation test passed (five total). The APK installed and launched on the emulator, and the screenshot confirms the shared converter result plus async loaded-rate result.

No Swift implementation was changed. The framework header from 6.1 records the suspend function as a callback-shaped Objective-C API and Flow as a raw Kotlin Flow protocol; actual Swift call/cancellation behavior remains unverified. Next: Stage 6.3 in Xcode, inspect that export behavior and add a native Swift async adapter. No commit was created.

## Stage 5 — Xcode integration

### 5.1 Direct integration preflight — 2026-12-19 (in progress)

`./gradlew --offline :shared:help --task :shared:embedAndSignAppleFrameworkForXcode` from `KMPNativeLabAndroid/` succeeded. The framework at `KMPNativeLabAndroid/shared/build/bin/iosSimulatorArm64/debugFramework/KMPNativeLabShared.framework` is a static archive. The exported Objective-C header identifies the Swift call as `CurrencyConverter.shared.convert(amountText:source:destination:)`. The Xcode project uses Debug/Release, `arm64` on the selected simulator and `ENABLE_USER_SCRIPT_SANDBOXING=YES`.

A temporary Swift source imported `KMPNativeLabShared` and printed the result of converting `100.00` from `.eur` to `.usd`. `xcrun --sdk iphonesimulator swiftc -sdk "$SDK" -target arm64-apple-ios27.2-simulator -F "$FRAMEWORK_PARENT" -typecheck "$SMOKE/main.swift"` passed. The same compile invocation with `-framework KMPNativeLabShared` instead of `-typecheck` linked an executable; `otool -L` showed no dynamic dependency on `KMPNativeLabShared`. `xcrun simctl spawn E954B6A1-A2B2-4C0D-9AFB-29D57B8709A1 "$SMOKE/FrameworkSmoke"` returned `Success(minorUnits=10850)` on iPhone 17 / iOS 27.2. This verifies import, static linking and execution of the existing artifact, not app integration or framework regeneration from Xcode.

Direct integration reference: https://kotlinlang.org/docs/multiplatform/multiplatform-direct-integration.html. Verified the specific behavior locally in Kotlin 2.5.0's bundled plugin sources (`AppleXcodeTasks.kt`, `SymbolicLinkToFrameworkTask.kt`, `CheckSandboxAndWriteProtectionTask.kt`): the Gradle task uses Xcode's configuration/SDK/architecture to build the framework, links it into the built-products directory via a symlink, and does not embed/sign a static framework. The plugin checks the script sandbox setting. The conventional build-phase approach requires explicit approval for a target-scoped exception; the sandbox-preserving fallback is to build the framework outside Xcode and link that artifact manually (no automatic regeneration). No security settings or app files changed; 5.1 stays unchecked.

### 5.1 Direct integration completed — 2026-12-19

With approval, set **User Script Sandboxing = No** only on the `KMPNativeLabIOS` app target (Debug and Release). Resolved Debug build settings showed the app at `NO` and `KMPNativeLabIOSTests` at `YES`; project default remains `YES`. This changes build-script access, not app runtime entitlements or signing settings.

In Xcode, the equivalent configuration is **KMPNativeLabIOS target → Build Phases → Build KMP Framework** above **Compile Sources**, shell `/bin/sh`, dependency analysis off (Gradle owns incremental checks), and environment logging off. Script:

```sh
set -eu
if [ "${OVERRIDE_KOTLIN_BUILD_IDE_SUPPORTED:-NO}" = YES ]; then
    exit 0
fi
cd "${SRCROOT}/../KMPNativeLabAndroid"
./gradlew --offline :shared:embedAndSignAppleFrameworkForXcode
```

`--offline` uses cached dependencies; a clean machine needs caches provisioned separately. **Build Settings → Other Linker Flags** adds `-framework KMPNativeLabShared` and preserves inherited flags. No custom search paths or Embed Frameworks entries were needed: Kotlin 2.5.0 creates a symlink in `BUILT_PRODUCTS_DIR` to `shared/build/xcode-frameworks/<configuration>/<SDK>/KMPNativeLabShared.framework`, and Xcode already searches built products. The final Gradle embed/sign task is reported `SKIPPED` for the static framework; assembly and symlink tasks still run.

Verification on Xcode 27.2 (27B52), iPhone 17 / iOS 27.2 (`SIM=E954B6A1-A2B2-4C0D-9AFB-29D57B8709A1`). From the repo root, `xcodebuild -project KMPNativeLabIOS/KMPNativeLabIOS.xcodeproj -scheme KMPNativeLabIOS -configuration "$CONFIG" -destination "platform=iOS Simulator,id=$SIM" -derivedDataPath "$D" CODE_SIGNING_ALLOWED=NO build` returned **BUILD SUCCEEDED** for both `CONFIG=Debug` and `CONFIG=Release`. Gradle selected `linkDebugFrameworkIosSimulatorArm64` (up-to-date) and `linkReleaseFrameworkIosSimulatorArm64` (ran) respectively. The phase ran before Swift compilation and the app linked successfully. Temporary evidence: `debug.log`, `release.log`, `runtime.log`, and `dependencies.log` under `$TMPDIR/kmp-direct-5.1.oDPXkX`.

Installed the Debug app with `xcrun simctl install "$SIM" "$APP"` and launched it with `xcrun simctl launch --terminate-running-process "$SIM" com.mauroolivo.KMPNativeLabIOS`. The debug startup call logged `KMP framework smoke test: Success(minorUnits=10850)`. `otool -L` on the app's debug dylib reported no dynamic dependency on `KMPNativeLabShared`, and the app bundle contained no embedded copy of it. This confirms compile-time import, static linking, and in-app execution; it does not verify physical-device signing or execution. The SwiftUI screen still uses the Swift baseline. Next: replace the converter through a small Swift adapter, run regression checks, and remove the temporary smoke call in 5.2.

### 5.2 Swift adapter and regression checks completed — 2026-12-19

`CurrencyConverter.swift` now calls Kotlin and maps the result into a native Swift enum. SwiftUI still owns observable state, picks currencies, and formats output and errors; it contains no duplicate rate lookup, parsing or arithmetic. Removed the 5.1 debug startup call. An unrecognized exported result gives a generic UI error rather than crashing or pretending to be a known domain failure.

Inspected `shared/build/xcode-frameworks/Debug/iphonesimulator27.2/KMPNativeLabShared.framework/Headers/KMPNativeLabShared.h` under the Gradle root. Objective-C export provides `CurrencyConverter.shared.convert(amountText:source:destination:)`, a nonnullable protocol result and class-backed `.eur`/`.usd`. The sealed Kotlin interface is not exhaustive in Swift: success is an exported data class (`ConversionResultSuccess`, with copy/equality methods), and errors are exported singleton classes. Its nonnullable `Long` payload crosses as `int64_t` / `Int64`, not a boxed `KotlinLong` or a floating-point number. The header defines boxed `KotlinLong` and nullable bridge APIs such as `KotlinArray.get(index:)`; `Currency.entries` is an `NSArray` of currency values. The converter itself takes no nullable/collection arguments. Expected failures are typed values, so this API does not need `@Throws`; a future Kotlin API intended to surface exceptions as Swift errors needs explicitly declared `@Throws` and boundary tests, not an uncaught Kotlin throw.

On iPhone 17 / iOS 27.2, the seven existing Swift parity tests and the new bridge test all passed (8 passed, 0 failed, 0 skipped in `Parity.xcresult`). The bridge test checks exact `9_007_199_254_740_993` cents (beyond binary64's exact-integer range) and a missing-rate result. From the repository root, using `SIM=E954B6A1-A2B2-4C0D-9AFB-29D57B8709A1`, the command was `xcodebuild -project KMPNativeLabIOS/KMPNativeLabIOS.xcodeproj -scheme KMPNativeLabIOS -configuration Debug -destination "platform=iOS Simulator,id=$SIM" -derivedDataPath "$D" -resultBundlePath "$D/Parity.xcresult" -parallel-testing-enabled NO CODE_SIGNING_ALLOWED=NO test`. The test summary was checked with `xcrun xcresulttool get test-results summary --path "$D/Parity.xcresult"`.

- **Reversible link error:** Ran the same Xcode build settings with action `build` and command-line `OTHER_LDFLAGS=-framework KMPNativeLabSharedTypo`. First causal diagnostic: `ld: framework 'KMPNativeLabSharedTypo' not found` (not the subsequent generic Clang failure). Removing the override restored the build; no project change was needed.
- **Regeneration:** With the same Derived Data directory, changed the Kotlin fixture rate from `1_085_000L` to `1_100_000L`, then ran `xcodebuild ... build`. Gradle ran `compileKotlinIosSimulatorArm64` and `linkDebugFrameworkIosSimulatorArm64`, and the app showed `110.00 USD` for `100.00 EUR`. Restored the Kotlin file byte-for-byte, rebuilt with the same settings, and confirmed both Gradle tasks ran and the app returned to `108.50 USD`. Installed/launched each build with `simctl`, and checked screenshot text with Vision OCR. This matches the displayed amount/result in the Stage 2 baseline (not a pixel comparison).
- **Evidence:** `docs/ios-stage-5.2-shared.png` captures the restored UI. Local logs, screenshots, and test bundle were under `$TMPDIR/kmp-5.2.hoeIiV` (`test.log`, `wrong-link.log`, `restored-link.log`, `rate-change.log`, `rate-restored.log`, `Parity.xcresult`). Physical-device execution and signing were not tested.

Stop here. Next: Android Studio, `06_ADVANCED_INTEROP_PROMPT.md`, exercise 6.1. No commit was made.

### 6.3 Swift async preflight — 2026-12-19 (in progress)

Inspected the current Debug `iphonesimulator27.2` framework header under `shared/build/xcode-frameworks/` and cross-checked the Gradle `iosSimulatorArm64` output. This framework uses Objective-C export: `loadRate` has a completion block with nullable `RateResult` and `NSError`, `observeFixtureUpdates()` returns a raw Kotlin Flow protocol, and `collect` takes a collector plus completion callback. `RateQuote.rateMillionths` exports as an unboxed `int64_t`. Domain failures remain concrete result classes distinct from callback errors. The Flow collector boundary does not preserve `RateQuote` as a Swift element type.

A temporary Swift file type-checked with `xcrun --sdk iphonesimulator swiftc -typecheck -target arm64-apple-ios27.2-simulator -sdk "$SDK" -F "$FRAMEWORK_PARENT" "$SWIFT_PROBE"`. Both `try await repo.loadRate(source: .eur, destination: .usd)` and `try await repo.observeFixtureUpdates().collect(collector: collector)` compiled. This confirms Swift's async import, not runtime cancellation or `AsyncSequence` conformance. Neither export returns a per-operation cancellation handle. Closing the repository is not a substitute for cancelling an individual Flow collector or superseded request.

**Android Studio handoff completed:** added `RateRepositoryBridge.kt` without changing the existing repository API or Android behavior. `startRateRequest(...)` and `startFixtureUpdates(...)` each return a `RateCancellationHandle`; its `cancel()` cancels only that operation's Kotlin `Job`. The bridge owns a `SupervisorJob` scope and repository; `close()` cancels all remaining operations and closes the client.

Both operations provide one terminal callback: request results arrive as `RequestCompleted(result)`, normal Flow exhaustion as `StreamCompleted`, unexpected exceptions as `Failed(message)`, and coroutine cancellation as `Cancelled`. A request's typed domain results (including missing rate/HTTP failure) are normal completed repository results, distinct from thrown operation failures. The completion handler is installed before starting each lazy coroutine, so cancellation before the coroutine body runs still reports exactly one terminal event.

Added four common bridge tests for delayed request completion, cancellation before coroutine start, cancellation during the delayed request, and cancellation of Flow collection (including preventing its next fixture update). Android host and iOS simulator each passed all 17 shared tests (7 converter, 6 repository, 4 bridge). The simulator framework linked successfully; Kotlin/Native emitted the existing cached archive-member warnings.

The regenerated `KMPNativeLabShared.h` exposes `RateRepositoryBridge.init()`, `startRateRequest(source:destination:onTerminal:)` and `startFixtureUpdates(onUpdate:onTerminal:)`, both returning `RateCancellationHandle`; the handle exposes `cancel()`, and the bridge exposes `close()`. `RateBridgeTerminal` is exported as an Objective-C protocol with concrete `RequestCompleted`, `StreamCompleted`, `Failed`, and `Cancelled` classes. This gives the Swift adapter a real Kotlin cancellation handle; it does not itself establish that Swift `Task.cancel()` cancels the handle—the Swift adapter must explicitly connect them and test runtime behavior.

Then resume 6.3 in Xcode: adapt the request to Swift async/await and the stream to an async sequence, propagate Task cancellation to Kotlin, and verify rapid refresh, screen exit and stream lifetime. No Swift app implementation was changed during the Android handoff. 6.3 remains unchecked.

### 6.3 Swift async UI completed — 2026-12-20

Added `FixtureRatesClient.swift`, `FixtureRatesView.swift` and `FixtureRatesTests.swift`. The converter now links to a native Fixture Rates screen with loading, refresh/retry, rate or error, and separate start/stop stream controls. The reverse USD→EUR request is a deterministic missing-rate example; the existing converter remains unchanged.

The framework uses Objective-C export, not Swift export. The raw suspend call imports as `async throws` from a nullable result/error callback; raw Flow uses a generic-erased collector. Neither exposes its Job. The Kotlin bridge returns one handle per operation and reports concrete terminal objects through a protocol. Swift maps terminal and domain errors separately and copies the unboxed `Int64` rate out of Kotlin objects before resuming a checked continuation or yielding into an `AsyncThrowingStream`. The fixture request expects no nullable/collection payloads; the raw header also exposes `Currency.entries` through `NSArray`. The Swift task handler forwards cancellation explicitly; stream collection also forwards termination. Normal stream completion finishes the sequence.

Kotlin callbacks may run off-main. Swift callbacks are explicitly `@Sendable` and do not mutate UI state; `@MainActor` owns the observable state and repository client. The narrowly scoped `@unchecked Sendable` handle slot synchronizes cancellation before installation and drops the handle at termination. Cancellation runs outside the lock because it can invoke the terminal callback synchronously. Swift uses ARC; Kotlin objects use Kotlin/Native GC. Exported callbacks can retain Swift objects until Kotlin work ends, so the state tasks capture the state weakly, and screen exit cancels both tasks and explicitly closes the Kotlin owner. Swift cancellation checks suppress late results, independently of forwarding cancellation to Kotlin.

Verification from the repository root: `xcodebuild -project KMPNativeLabIOS/KMPNativeLabIOS.xcodeproj -scheme KMPNativeLabIOS -configuration Debug -destination 'platform=iOS Simulator,id=E954B6A1-A2B2-4C0D-9AFB-29D57B8709A1' -derivedDataPath "$D" -resultBundlePath "$R/Suite.xcresult" -parallel-testing-enabled NO CODE_SIGNING_ALLOWED=NO test`. `xcrun xcresulttool get test-results summary --path "$R/Suite.xcresult"` reported **13 passed, 0 failed, 0 skipped** on iPhone 17 / iOS 27.2. Evidence under `$TMPDIR/kmp-ios-6.3.u8bmmX/verify.2kdvlq/` (`test.log`, `Suite.xcresult`). The first build required marking the injected client factory `@MainActor`; the final suite includes five async cases plus the eight converter checks.

The tests observed Kotlin `Cancelled` terminals for a superseded request, a stream cancelled after its first emission without closing the repository, and both operations when invoking the same state cleanup that SwiftUI calls from `onDisappear`. A fresh request still succeeded after stream cancellation. The navigation gesture itself was not automated or manually verified; cover it and capture screenshots in 6.4. No physical-device or live-network checks. An earlier verification of the shared bridge passed on retry after the existing Android engine-cancellation assertion failed once; no Kotlin source was changed in the Swift exercise.

### 6.4 Cross-platform verification completed — 2026-12-20

No app or shared source changes. Swift: reran the 6.3 `xcodebuild` test command with simulator ID `DF60FF00-DEEF-4BFB-A4C0-0967520BF088` and output `Swift.xcresult`. **13 passed** on iPhone 17 / iOS 27.3 with Xcode 27.3 (27C47). Android: `./gradlew --offline :shared:allTests :app:testDebugUnitTest :app:connectedDebugAndroidTest`, then `./gradlew --offline :shared:testAndroidHostTest --rerun :app:testDebugUnitTest --rerun` for the two cached tasks. **17 shared passed on each target**, **4 Android JVM**, and **5 Android emulator** tests passed (Pixel_8 / Android 17). No failures or skips. Logs and Swift result bundle: `$TMPDIR/kmp-6.4.BmRZOc/`.

Both platforms verified the default 108.50 USD conversion, rate 1,085,000 millionths, missing reverse-rate behavior, loading, cancellation, and the final stream fixture of 1,090,000. Swift verified normal stream completion; Android shared tests verified the finite Flow and Compose verified the final emission. Android JVM tests verified retry; Mauro confirmed the iOS Retry UI. [Android screenshot](android-stage-6.4-fixture.png) shows the default conversion and loaded rate.

Cross-language diagnostic: `swift.log` reports `rapidRefreshCancelsSupersededKotlinRequest()` passed. The assertion receives `.request` only when the Swift adapter sees the actual Kotlin `RateBridgeTerminalCancelled` object. Generated Objective-C header Swift names: `startRateRequest(source:destination:onTerminal:)` and `startFixtureUpdates(onUpdate:onTerminal:)` both return `RateCancellationHandle`, whose `cancel()` is called from Swift cancellation. This is bridge evidence, not a Back-button trace.

Mauro confirmed the manual iPhone 17 smoke checks: Back during loading and a clean reopen, USD → EUR failure and Retry, and a successful EUR → USD request with a completed stream. The simulator showed the converter when captured, so the [iOS screenshot](ios-stage-6.4-converter.png) documents the 108.50 USD conversion, not the completed stream. Add a dedicated iOS Fixture Rates screenshot to the Stage 7 capture list. No live networking or physical-device verification. No commit created.

### 7.1 Distribution and existing-project audit completed — 2026-12-20

No app or shared source changes were made. Inspected the real `shared/build.gradle.kts`, Xcode project, Gradle wrapper, direct-integration Run Script, static framework configuration, exported Swift/Objective-C call sites, and previously recorded evidence.

**Disposable checkout verification.** Cloned the repository into `/tmp/kmp-clean-5cAymX` and ran the wrapper offline. `:app:assembleDebug` completed **BUILD SUCCESSFUL** with 46 tasks. The standalone `:shared:embedAndSignAppleFrameworkForXcode` task cannot run outside Xcode: it requires `SDK_NAME`, `CONFIGURATION`, `TARGET_BUILD_DIR`, `ARCHS`, `FRAMEWORKS_FOLDER_PATH`, and related environment variables, so a clean standalone invocation correctly failed before framework generation. This is a task-contract check, not an app build failure.

Ran Xcode test from the disposable clone with iPhone 17 / iOS 27.3, Xcode 27.2-era project settings, and `CODE_SIGNING_ALLOWED=NO`. The normal app build invoked `embedAndSignAppleFrameworkForXcode`, produced `KMPNativeLabShared.framework` under `shared/build/xcode-frameworks/Debug/iphonesimulator27.3/`, and **13/13 tests passed**. The framework binary is a `current ar archive`, has `arm64` architecture, and exports `KMPNativeLabShared.h`. A result bundle at `/tmp/kmp-clean-xcode-audit-20261220/Parity.xcresult` recorded 13 passed, 0 failed, 0 skipped. This verifies direct source-project integration and static linking in a clean clone, not binary distribution.

**Distribution decisions.** Direct Gradle-to-Xcode integration is the simplest and current verified mode: Xcode runs the shared Gradle task before compile, links `-framework KMPNativeLabShared`, and the app bundle does not need an embedded copy because the framework is static. It keeps Gradle and Xcode tightly coupled, requires the repository and Android toolchain in the iOS build environment, and adds Gradle invocation cost. It is appropriate for an incremental lab and an existing project that may want to co-locate source and binaries, but CI must provision Java, Gradle dependencies, SDKs and build scripts consistently.

No `XCFramework`, `assembleXCFramework`, or SwiftPM/CocoaPods distribution task is configured in the Gradle task surface. Therefore XCFramework generation and a binary SwiftPM/CocoaPods consumer were not executed. A repository or team would need an explicit packaging task, versioned artifact, slice archive (device arm64 and simulator arm64/simulator x86_64 if supported), checksum and signing policy, plus a real consuming-project test that proves only one framework is linked. These remain optional alternatives and must not be presented as verified in this lab.

**Mature iOS adoption audit.** Preserve native SwiftUI for presentation, navigation and lifecycle. Adopt shared pure domain logic first: parsing, fixture/rate lookup, checked arithmetic, typed failures and async repositories are suitable boundaries. Keep Swift-owned UI state and thin adapters/lifetime handling. For release builds, use a fixed Kotlin/Gradle/AGP/Gradle-JDK compatibility matrix, separate Android and Apple build environments as needed, preserve static/dynamic link naming, run framework and app tests, and verify generated Objective-C headers after Kotlin upgrades. Ownership and rollback should proceed module-by-module: native baseline remains available, shared implementation is integrated behind a stable adapter, and a feature flag or native fallback can be retained until parity and cancellation limits are measured. No clean timing measurement or production benchmark was performed.

Open production checks: iOS physical device, Release/archive signing and symbols, CocoaPods/SwiftPM/XCFramework packaging, simulator/device architecture coverage, live MockEngine/network boundaries, CI cache provision, Gradle configuration cache health, and no duplicate framework/linking. No live networking or secrets were used. No commit created for 7.1.

### 7.2 Publication materials completed — 2026-12-20

Created four source-controlled documentation drafts using actual repository files and recorded lab evidence:

- `docs/KMP_IOS_INTEGRATION_GUIDE.md`: prerequisites, verified version table, direct Xcode integration, static framework behavior, Swift adapter, testing, troubleshooting, binary alternatives and adoption/rollback checklist.
- `docs/KMP_SWIFT_INTEROP_CHEATSHEET.md`: generated API shape, Kotlin/Swift type mapping, nullability, sealed result mapping, request/Flow adaptation, cancellation ownership and lifecycle caveats.
- `docs/ARTICLE_KMP_NATIVE_UI_SHARED_LOGIC.md`: complete editorial draft in Problem, Investigation, Implementation, Stress test, Evidence and Production implications framing.
- `docs/KMP_CAPTURE_PLAN.md`: verified image inventory, missing capture specifications, reproduction steps, test evidence and captions.

The documents distinguish verified simulator/build evidence from documented alternatives and open production work. They do not claim live-network, physical-device, archive/signing, SwiftPM/CocoaPods/XCFramework or CI verification. They also do not claim measured maintenance or timing savings.

External publication was not performed and remains subject to Mauro's approval. No Git commit was created for Stage 7.2.
