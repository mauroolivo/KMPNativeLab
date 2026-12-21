# Integrating KMP in an Existing iOS Application

## Scope

This guide documents the repository's verified incremental-adoption lab. It uses one KMP module for Android and Apple targets, retains native Compose and SwiftUI presentation, and currently verifies direct source-project integration for iOS Simulator.

This is not a production-readiness assessment. Physical-device execution, app signing and archives, live networking, and binary distribution are not verified.

## Repository layout

- Android app and Gradle root: `KMPNativeLabAndroid/`
- Shared KMP module: `KMPNativeLabAndroid/shared/`
- iOS app: `KMPNativeLabIOS/KMPNativeLabIOS.xcodeproj`
- iOS app target: `KMPNativeLabIOS`
- iOS unit-test target: `KMPNativeLabIOSTests`
- Evidence journal: `docs/KMP_LAB_JOURNAL.md`

## Verified versions

| Component                  | Verified value                       |
| -------------------------- | ------------------------------------ |
| macOS                      | 26.6.2, arm64                        |
| Xcode                      | 27.2 / 27.3 during later checks      |
| Swift                      | 6.4.2, project language mode Swift 5 |
| Android Gradle Plugin      | 9.3.3                                |
| Kotlin / Compose / KMP     | 2.5.0                                |
| Gradle wrapper             | 9.5.0                                |
| Gradle daemon JDK          | 25                                   |
| Android compile/target SDK | 37                                   |
| iOS targets                | `iosArm64`, `iosSimulatorArm64`      |
| Framework                  | `KMPNativeLabShared`, static         |

Recheck official Kotlin, Gradle, AGP and Xcode compatibility before changing versions. The lab also documents Xcode 27.2 being newer than Kotlin's explicitly recorded compatibility list of 27.0.

## Prerequisites

1. macOS with Xcode and iOS Simulator.
2. Android SDK with platforms and build tools used by the Gradle project.
3. JDK usable by the Gradle wrapper. The verified daemon uses JDK 25.
4. Network access for the first dependency resolution or a populated Gradle cache for `--offline` use.

Do not use a standalone Gradle or Kotlin installation. Run the project through `KMPNativeLabAndroid/gradlew`.

## Shared module configuration

`KMPNativeLabAndroid/shared/build.gradle.kts` applies the Kotlin Multiplatform, Kotlin serialization, and Android KMP library plugins.

It configures:

```kotlin
android {
    namespace = "com.mauroolivo.kmpnativelab.shared"
    compileSdk = 37
    minSdk = 24
}

listOf(iosArm64(), iosSimulatorArm64()).forEach { target ->
    target.binaries.framework {
        baseName = "KMPNativeLabShared"
        isStatic = true
    }
}
```

The framework export name is `KMPNativeLabShared`. The implementation exports pure domain logic and a callback-shaped async bridge as Objective-C/Swift-facing APIs.

## Shared domain boundary

The shared API starts with:

```kotlin
enum class Currency { EUR, USD }

sealed interface ConversionResult {
    data class Success(val minorUnits: Long)
    data object InvalidAmount
    data object MissingRate
    data object Overflow
}

CurrencyConverter.convert(amountText, source, destination)
```

The common implementation owns:

- ASCII decimal text parsing
- Signed `Int64`/Kotlin `Long` minor units
- EUR to USD fixture rate `1_085_000` millionths
- Checked multiplication
- Half-up rounding at `.5` minor-unit boundaries
- Typed conversion failures

Neither native UI owns conversion arithmetic. UI-specific formatting and error copy remain native.

## Direct Xcode integration

The app target contains an app-only Run Script before Compile Sources:

```sh
set -eu
if [ "${OVERRIDE_KOTLIN_BUILD_IDE_SUPPORTED:-NO}" = YES ]; then
    exit 0
fi
cd "${SRCROOT}/../KMPNativeLabAndroid"
./gradlew --offline :shared:embedAndSignAppleFrameworkForXcode
```

The Xcode project also has:

```text
OTHER_LDFLAGS = -framework KMPNativeLabShared
ENABLE_USER_SCRIPT_SANDBOXING = NO
```

No separate framework search path or manual Embed Frameworks phase is required in the verified configuration. Kotlin creates a symlink under `shared/build/xcode-frameworks/<configuration>/<SDK>/`, and Xcode finds the app-built product through its built-products configuration.

### Build from the repository

```sh
cd KMPNativeLabAndroid
./gradlew --offline :app:assembleDebug
```

In Xcode:

```sh
xcodebuild \
  -project KMPNativeLabIOS/KMPNativeLabIOS.xcodeproj \
  -scheme KMPNativeLabIOS \
  -configuration Debug \
  -destination "platform=iOS Simulator,id=<SIMULATOR_ID>" \
  CODE_SIGNING_ALLOWED=NO test
```

The framework task requires Xcode environment variables such as `SDK_NAME`, `CONFIGURATION`, `TARGET_BUILD_DIR`, `ARCHS`, and `FRAMEWORKS_FOLDER_PATH`. It is not a standalone shell task; direct CLI invocation outside Xcode correctly reports that the Xcode environment is missing.

## Static framework behavior

The verified simulator framework was a static archive for `arm64`. The app bundle did not contain an embedded copy, and no dynamic framework dependency was observed. This is appropriate for compile-time linking but must be rechecked for release symbols and every target architecture.

Do not add another framework link for the same module. Symptoms of duplicate linking include duplicate symbols or framework-not-found diagnostics. Keep one linker reference to `KMPNativeLabShared` and one Gradle build script.

## Swift adapter

Swift imports `KMPNativeLabShared` through a thin adapter rather than leaking Kotlin callback types throughout the view model. The converter call is:

```swift
let result = KMPNativeLabShared.CurrencyConverter.shared.convert(
    amountText: amount,
    source: .eur,
    destination: .usd
)
```

Generated Swift names vary with Kotlin versions and export rules. Reinspect the generated Objective-C header after compiler/plugin upgrades instead of assuming names in hand-written Swift remain stable.

For async work, `FixtureRatesClient` adapts callback-shaped Kotlin operations to Swift `async throws` and `AsyncThrowingStream`. A separate `RateCancellationHandle` cancels the Kotlin operation. Swift cancellation calls it through a thread-safe handle slot.

The Swift view model owns presentation tasks and lifetimes:

- Refresh cancels a superseded Swift task and request.
- Selection changes cancel active work.
- Stopping the stream cancels collection and Kotlin work.
- Screen disappearance closes the bridge and clears the client.

This boundary is a cancellation bridge, not a guarantee that every native navigation action or Kotlin coroutine can be observed.

## Testing

### Android

```sh
cd KMPNativeLabAndroid
./gradlew --offline :shared:allTests
./gradlew --offline :app:testDebugUnitTest
./gradlew --offline :app:assembleDebug
```

Instrumented emulator tests require the emulator and ADB environment.

### iOS

Use the `KMPNativeLabIOS` scheme and `KMPNativeLabIOSTests` target.

Verified test coverage includes conversion parity, missing reverse rates, invalid text, half-cent rounding, overflow, async request results, stream completion, stream cancellation, rapid refresh, and screen-exit cancellation.

## Troubleshooting

| Symptom                             | Likely cause                                         | Check                                                                              |
| ----------------------------------- | ---------------------------------------------------- | ---------------------------------------------------------------------------------- |
| Framework not found                 | Xcode build script did not create/link the framework | Confirm Run Script output and framework path under `shared/build/xcode-frameworks` |
| `ld: framework 'X' not found`       | Typo or stale linker override                        | Remove duplicate/incorrect `OTHER_LDFLAGS` entries                                 |
| Missing generated Swift API         | Kotlin version/export shape changed                  | Rebuild and inspect `KMPNativeLabShared.h`                                         |
| Gradle cannot download dependencies | Cache or network is missing                          | Provision dependencies or use an intended cache/network policy                     |
| Static framework duplicate symbol   | Same framework linked more than once                 | Keep one linker entry and one build-script export                                  |
| iOS test cannot connect to app      | Simulator target, bundle ID or test host mismatch    | Inspect the target dependency and scheme test plan                                 |

## Binary alternatives

The lab did not execute `XCFramework`, CocoaPods, or binary SwiftPM distribution. A mature alternative needs:

- Device and simulator slices
- Versioned artifact and checksum
- Signing and symbol policy
- Dependency and architecture inventory
- SwiftPM/CocoaPods package metadata
- A disposable consumer project proving exactly one framework is linked
- CI artifact publication and rollback procedure

Do not describe these options as verified recipes until that work succeeds.

## Adoption checklist

- Keep native presentation during incremental adoption.
- Share pure logic before platform repositories or UI state.
- Add a thin Swift adapter and owner for cancellation.
- Preserve native baseline behavior and fixture tests until parity passes.
- Pin and test Kotlin/Gradle/AGP/Xcode compatibility.
- Automate framework build, app build and tests.
- Verify Debug and Release configurations.
- Test physical devices, archive/signing, and CI caches.
- Define release ownership, update approval, rollback and native fallback behavior.

## Verified evidence

- Clean-clone Android debug assembly passed.
- Clean-clone iOS test passed 13/13 on iPhone 17 / iOS 27.3.
- Direct static simulator framework was generated and inspected.
- Swift cancellation callbacks were observed for request, stream and screen cleanup.
- No live network, physical device, archive/signing or binary package verification was performed.
