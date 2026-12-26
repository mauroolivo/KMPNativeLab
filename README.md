# KMP Native Lab

This repository explores incremental Kotlin Multiplatform adoption in an existing native iOS application without replacing native UI. It keeps Android presentation in Jetpack Compose and iOS presentation in SwiftUI while sharing Kotlin domain logic and asynchronous fixture data access.

The lab builds two native currency-converter apps around one shared KMP module. It verifies currency conversion, typed failures, integer minor-unit rounding, fixture rates, Kotlin-to-Swift interop, async state, and cancellation on Android and the iOS Simulator.

## What it demonstrates

- Shared currency conversion and EUR/USD fixture-rate lookup in common Kotlin code.
- Android consumption through the `:shared` Gradle module.
- Direct iOS integration through a static `KMPNativeLabShared` Apple framework.
- Native UI ownership: Jetpack Compose on Android and SwiftUI on iOS.
- A cancellation-aware repository/Flow bridge adapted to Swift async/await and `AsyncThrowingStream`.
- Common tests for the shared module, plus native Android and iOS integration checks.

## Repository layout

- [`KMPNativeLabAndroid/`](KMPNativeLabAndroid/) - Android app and Gradle root.
- [`KMPNativeLabAndroid/app/`](KMPNativeLabAndroid/app/) - Jetpack Compose Android application.
- [`KMPNativeLabAndroid/shared/`](KMPNativeLabAndroid/shared/) - Shared KMP module and common tests.
- [`KMPNativeLabIOS/`](KMPNativeLabIOS/) - SwiftUI iOS application and unit tests.
- [`docs/`](docs/) - Integration notes, lab journal, evidence captures, and the full article draft.

## Run or build

From the repository root, run Android checks with:

```bash
cd KMPNativeLabAndroid
./gradlew test
```

The iOS project is in `KMPNativeLabIOS/KMPNativeLabIOS.xcodeproj`. Open it in Xcode and build or test the `KMPNativeLabIOS` scheme on an iOS Simulator.

The Xcode project runs the Gradle framework build before compiling sources. Details and prerequisites are documented in the [iOS integration guide](docs/KMP_IOS_INTEGRATION_GUIDE.md).

## Scope and limitations

This is a learning and integration lab, not a production-ready currency application. It uses fixture exchange rates and Ktor MockEngine rather than a live exchange-rate service. Simulator and native integration checks are recorded, but physical-device execution, app signing and archives, live networking, and binary XCFramework/package distribution remain outside the verified scope.

## Article

Read the full write-up: [Native UI, Shared Kotlin: Integrating Kotlin Multiplatform into an Existing iOS Application](https://uimatters.io/articles/native-ui-shared-kotlin).
