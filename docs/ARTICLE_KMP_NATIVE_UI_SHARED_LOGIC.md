# Integrating Kotlin Multiplatform into an Existing iOS Application - Native SwiftUI, Shared Business Logic

## Problem

An existing iOS application does not need to become a Kotlin UI application to adopt Kotlin Multiplatform. The more useful starting point is a narrow shared domain boundary: deterministic conversion, validation, fixture lookup, typed failures and cancellation-aware data access.

The KMP Native Lab set out to test that boundary. It built independent Android and iOS currency converters, added fixture and cancellation behavior, and then connected both native applications to one Kotlin implementation through a static Apple framework.

The constraint was explicit: no production-ready currency claims, no real exchange-rate service, no Compose Multiplatform, and no replacement of native presentation. Android stayed in Jetpack Compose. iOS stayed in SwiftUI.

## Investigation

### Independent baselines

Stage 1 established a native Jetpack Compose converter. It used a plain Kotlin converter separate from Compose state and returned typed success or failure results.

Stage 2 established the same behavior in SwiftUI. The Swift implementation used `Int64` minor units, an uppercase currency enum and an independent EUR→USD fixture rate of `1_085_000` millionths.

The native contracts agreed on:

- `100.00 EUR` becomes `108.50 USD`.
- Same-currency conversion needs no exchange rate.
- USD→EUR is missing-rate behavior.
- Input uses canonical decimal text with up to two fractional digits.
- Invalid, negative or out-of-range text is rejected.
- Multiplication overflow is distinct from invalid input.
- Tie rounding is half-up.

Seven Android JVM cases and seven Swift cases mirrored 30 assertions. This proved the behavior of independent implementations, not that they were yet sharing code.

### Distribution choices

The lab compared direct integration conceptually with XCFramework, binary SwiftPM and CocoaPods distribution. It did not execute binary package delivery.

Direct integration won the first experiment because it was transparent and reversible:

1. Gradle builds a named static framework.
2. Xcode runs the framework embed task before compile sources.
3. Xcode links `KMPNativeLabShared` through Other Linker Flags.
4. Swift imports that framework and adapts generated APIs.

This kept the framework source and app in one repository. It also coupled iOS CI to Java, Gradle, Android SDK configuration and the shared module build. That tradeoff is acceptable for an incremental lab or tightly coordinated product team, but not automatically for an independently released iOS binary.

XCFramework or package-manager distribution would separate SDK production from iOS consumption. It would require signing, architecture slices, versioning, checksums, symbols and a disposable consumer test. CocoaPods adds repository and podspec ownership. SwiftPM adds package resolution and binary-target details. Those alternatives need real packaging and consumer verification before they can replace direct integration.

## Implementation

### Architecture

```text
┌──────────────────────────────────────────────────────────┐
│ Native presentation                                      │
│ SwiftUI / Jetpack Compose                                │
├───────────────────────────┬──────────────────────────────┤
│ Native state and lifetime │ native ViewModel / Observable state   │
├───────────────────────────┴──────────────────────────────┤
│ Thin Swift/Kotlin adapter                                │
│ async/await, callbacks, cancellation, terminal mapping    │
├──────────────────────────────────────────────────────────┤
│ Shared domain and fixture repository                     │
│ conversion, validation, rates, checked arithmetic, Flow  │
├──────────────────────────────────────────────────────────┤
│ Static KMP Apple framework                               │
│ KMPNativeLabShared                                       │
└──────────────────────────────────────────────────────────┘
```

Native UI remains responsible for controls, localization, formatting, navigation, lifecycle and presentation state. Shared code owns the domain contract and fixture behavior.

### Shared module

The Gradle module declares Android plus `iosArm64` and `iosSimulatorArm64` targets. It uses a static framework named `KMPNativeLabShared`:

```kotlin
listOf(iosArm64(), iosSimulatorArm64()).forEach { target ->
    target.binaries.framework {
        baseName = "KMPNativeLabShared"
        isStatic = true
    }
}
```

The Android app and iOS app consume one shared module. The Android app is the source of truth for Gradle ownership; Xcode invokes the wrapper from an app-only Run Script before compile sources:

```sh
cd "${SRCROOT}/../KMPNativeLabAndroid"
./gradlew --offline :shared:embedAndSignAppleFrameworkForXcode
```

The Xcode app target links `-framework KMPNativeLabShared`. The lab did not embed a dynamic copy and observed static linkage.

### Shared converter

The shared converter uses Kotlin `Long` and integer millionths rather than binary floating point:

```kotlin
fun convert(amountText: String, source: Currency, destination: Currency): ConversionResult
```

It returns one of:

- `Success(minorUnits)`
- `InvalidAmount`
- `MissingRate`
- `Overflow`

The implementation checks multiplication before calculating the rate and rounds with half-up ties. Same-currency conversion succeeds without a fixture rate. USD→EUR remains missing rate even for zero.

The SwiftUI app imports `KMPNativeLabShared`, converts native currency values to the generated enum and interprets generated result classes. The Android app calls the Kotlin API directly.

### Async boundary

The lab also shared a fixture repository rather than a real HTTP service. Ktor MockEngine returns deterministic success, missing-rate and HTTP-style failures plus a finite update stream.

A callback-shaped bridge exports request and stream operations. It returns operation-specific cancellation handles and reports terminal outcomes:

- request completed
- stream completed
- failure
- cancelled

Swift adapts each callback operation to either `async throws` or `AsyncThrowingStream`. Swift task cancellation calls the Kotlin job handle explicitly. SwiftUI owns the `Task` and closing the bridge on screen disappearance.

This is more complicated than sharing the converter alone. It is also where ownership mistakes become visible: a Swift task ending, Kotlin coroutine completing and a callback terminal arriving are not identical lifecycle events.

## Stress test

### Cross-language fixtures

The Android and Swift suites covered the same fixtures:

- default EUR→USD conversion
- same currency
- canonical text and zero
- signed `Int64` limits
- missing reverse rate
- values below, at and above the half-cent tie
- invalid text
- multiplication overflow

The boundary used `1.00 EUR` → `109` minor units, not a binary float result of `1.085`. It also verified the upper conversion boundary around `85,008,037,206.03 EUR`.

### Cancellation

Swift tests covered rapid refresh, stream cancellation, and screen-state cleanup. Kotlin terminal cancellation was observed for superseded request work and stream cancellation. Android tests covered retry and the finite Flow.

A stream cancellation result could leave the repository reusable for a new request. That was a useful distinction: cancelling one operation does not necessarily close the entire repository.

The bridge also has an explicit terminal callback and handle slot so that cancellation which happens before handle installation can cancel immediately after installation. The implementation avoids holding a lock while invoking Kotlin cancellation, because cancellation can synchronously reach the callback.

### Navigation and UI

Mauro confirmed iPhone 17 simulator navigation: Back during loading and reopening, USD→EUR failure and Retry, and a successful EUR→USD stream completion. Android emulator checks used Pixel_8 / Android 17.

The navigation gesture itself was not transformed into a synthetic automated test, and the iOS completed-stream screenshot is still missing. These remain capture and verification tasks rather than hidden evidence.

## Evidence

Verified outcomes include:

- Android Stage 1.1: default conversion `108.50 USD` on Pixel_8.
- Seven Android converter tests and seven Swift converter tests passed with matching fixtures.
- Android and iOS async suites passed, including cancellation observations.
- A clean disposable Android clone passed `:app:assembleDebug`.
- A disposable clone Xcode test passed 13/13 on iPhone 17 / iOS 27.3.
- The clean Xcode build generated `KMPNativeLabShared.framework` for the iOS Simulator.
- The framework was a static `arm64` archive with an exported Objective-C header.

Evidence is captured in `docs/KMP_LAB_JOURNAL.md` and the existing stage screenshots under `docs/`.

Open work remains:

- iOS physical device
- app signing and Release/archive validation
- live networking
- XCFramework generation and a real binary consumer
- SwiftPM/CocoaPods package verification
- CI cache and clean-build policy
- duplicate-framework and architecture coverage checks
- completed-stream screenshot

## Production implications

### What is immediately useful

The shared boundary is best applied to logic that is:

- small and testable
- deterministic or service-agnostic
- expensive to keep inconsistent across native clients
- independent of platform UI
- easy to express as typed values and failures

Pure conversion, parsing, validation, policy, data mapping and small repositories fit this profile. Navigation, presentation state, accessibility, platform permissions and native animations do not need to move.

### What creates complexity

The first added cost is build integration. Kotlin, Gradle, Apple targets and Xcode all have compatibility constraints. A framework export can change names and metadata across compiler upgrades. Static/dynamic linking affects packaging and release ownership.

The second cost is lifetime management. Suspend functions and callback APIs need adapters. Swift tasks need Kotlin cancellation handles; Kotlin scopes need owner closure; callbacks need exactly one terminal mapping.

The third cost is organizational ownership. A shared module needs version review, test ownership, release governance and rollback. Native teams must retain enough Kotlin knowledge to diagnose framework and Gradle failures.

### When KMP is not worth it

KMP is weak as an immediate answer when:

- two platforms need only one duplicated algorithm
- UI parity is the main goal
- a team cannot own Gradle and Kotlin build/toolchain upgrades
- one platform must ship or roll back independently
- binary distribution and signing do not have an existing owner
- a shared API would be a thin wrapper around heavily platform-specific behavior

It is also premature to claim maintenance savings. The lab did not measure comparable build timing or customer defect rates. It demonstrated technical parity and integration, not measurable delivery improvement.

## Incremental adoption and rollback

A practical existing-iOS adoption sequence is:

1. Keep the SwiftUI baseline and tests intact.
2. Add one pure shared domain API and matching Android/iOS tests.
3. Add a thin Swift adapter and keep native state ownership.
4. Integrate direct source builds only when the app and build teams agree to the toolchain boundary.
5. Add async repositories and cancellation only after the converter and typed failures are stable.
6. Verify simulator, device, archive, signing and CI.
7. Add binary distribution only if independent iOS shipping requires it.

Rollback should not mean deleting the framework at once. Preserve native fallback implementation and a feature-switch or owner boundary until parity and crash/performance checks are complete. Remove duplicate logic after both native clients consume the shared API and automated parity coverage is stable.

## Decision

The lab supports an incremental recommendation: start with domain logic, not shared UI. Keep native presentation and presentation state. Add a thin adapter that translates generated types and cancellation explicitly. Test parity and lifetime behavior across both platforms before expanding scope.

For this repository, direct static-framework integration works on the verified simulator toolchain. It is a useful adoption technique, but it is not proof of production readiness. Mature delivery still requires physical-device validation, release signing, CI, binary distribution policy and live integration tests.

## Suggested title

**Integrating Kotlin Multiplatform into an Existing iOS Application - Native SwiftUI, Shared Business Logic**

## External publication

This draft is suitable for technical review but is not authorized for external publication. A GitHub link should only be added if Mauro provides a real authorized repository URL.
