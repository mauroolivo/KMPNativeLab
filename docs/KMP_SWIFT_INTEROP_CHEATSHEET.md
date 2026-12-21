# Kotlin-to-Swift Interoperability Cheatsheet

## Package and import

The lab framework is named `KMPNativeLabShared` and is configured as a static Apple framework.

```swift
import KMPNativeLabShared
```

Rebuild the framework and inspect the generated Objective-C header after Kotlin or export changes:

```text
KMPNativeLabAndroid/shared/build/xcode-frameworks/Debug/iphonesimulator27.2/KMPNativeLabShared.framework/Headers/KMPNativeLabShared.h
```

Generated Swift names are generated-interface details. Prefer the Swift adapter as the stable app-facing API; keep generated names inside a thin boundary.

## Currency converter

Kotlin:

```kotlin
enum class Currency { EUR, USD }

sealed interface ConversionResult {
    data class Success(val minorUnits: Long)
    data object InvalidAmount
    data object MissingRate
    data object Overflow
}

object CurrencyConverter {
    fun convert(amountText: String, source: Currency, destination: Currency): ConversionResult
}
```

Swift-facing call:

```swift
let result = KMPNativeLabShared.CurrencyConverter.shared.convert(
    amountText: "100.00",
    source: .eur,
    destination: .usd
)

switch result {
case let success as KMPNativeLabShared.CurrencyConverterResultSuccess:
    let cents = success.minorUnits
case is KMPNativeLabShared.CurrencyConverterResultInvalidAmount:
    break
case is KMPNativeLabShared.CurrencyConverterResultMissingRate:
    break
case is KMPNativeLabShared.CurrencyConverterResultOverflow:
    break
default:
    break
}
```

The exact generated names may differ if Kotlin export rules or declarations change. The verified Swift implementation distinguishes generated result types with `switch` in `CurrencyConverter.swift` and `FixtureRatesClient.swift`.

## Type mapping

| Kotlin                | Swift-facing type                                      | Notes                                     |
| --------------------- | ------------------------------------------------------ | ----------------------------------------- |
| `String`              | `String`                                               | Keep plain value strings                  |
| `Long`                | `Int64`                                                | Signed 64-bit minor units                 |
| `enum class Currency` | Swift enum-like generated type                         | Use generated `.eur` / `.usd` names       |
| `sealed interface`    | Sealed Objective-C hierarchy, exposed as Swift classes | Match with `is` / `as`                    |
| `data class`          | Generated immutable-looking Swift class                | Inspect properties and type names         |
| `Unit` / no value     | `Void` or no return                                    | Not used for the main converter API       |
| `Exception`           | Swift `Error` only at native adapter boundaries        | Domain failures are typed, not exceptions |

Nullability: Kotlin non-null parameters/results should arrive without Objective-C nullable metadata. When bridging a callback or external response, still handle unexpected generated states in a default branch. Never force unwrap generated nullable state unless the interface contract proves it exists.

## Numeric boundary

Use integer cents/minor units, not `Double`, for this lab.

- `100.00 EUR` is `10_000` minor units.
- The fixture EUR→USD rate is `1_085_000` millionths.
- `10_000 * 1_085_000 / 1_000_000 = 10_850`.
- Tie rounding is half-up.
- Same currency requires no rate.
- USD→EUR is missing rate.
- Multiplication overflow returns `Overflow`; input overflow/invalid text returns `InvalidAmount`.

The shared boundary should not return localized strings. Native UI owns formatting and copy.

## Kotlin callback exports

Kotlin:

```kotlin
sealed interface RateBridgeTerminal {
    data class RequestCompleted(val result: RateResult)
    data object StreamCompleted
    data class Failed(val message: String)
    data object Cancelled
}

class RateRepositoryBridge {
    fun startRateRequest(
        source: Currency,
        destination: Currency,
        onTerminal: (RateBridgeTerminal) -> Unit
    ): RateCancellationHandle

    fun startFixtureUpdates(
        onUpdate: (RateQuote) -> Unit,
        onTerminal: (RateBridgeTerminal) -> Unit
    ): RateCancellationHandle

    fun close()
}
```

Swift-facing generated calls include:

```swift
bridge.startRateRequest(
    source: source,
    destination: destination,
    onTerminal: { terminal in /* ... */ }
)

bridge.startFixtureUpdates(
    onUpdate: { quote in /* ... */ },
    onTerminal: { terminal in /* ... */ }
)
```

Generated terminal names used by the lab include:

- `RateBridgeTerminalRequestCompleted`
- `RateBridgeTerminalStreamCompleted`
- `RateBridgeTerminalFailed`
- `RateBridgeTerminalCancelled`

Request result types include success, missing rate, invalid response, HTTP failure and unexpected fallback handling.

## Swift async adapter

Use `withCheckedThrowingContinuation` for a one-shot callback, and `AsyncThrowingStream` for Kotlin Flow/callback updates.

```swift
try await withTaskCancellationHandler {
    try await withCheckedThrowingContinuation { continuation in
        let handle = bridge.startRateRequest(
            source: .eur,
            destination: .usd,
            onTerminal: { terminal in
                continuation.resume(with: requestResult(terminal))
            }
        )
        slot.install(handle)
    }
} onCancel: {
    slot.cancel()
}
```

Use `Task.checkCancellation()` before and after bridge calls. Swift task cancellation alone does not cancel a Kotlin callback Job. Cancel a `RateCancellationHandle` explicitly.

## Stream adapter

```swift
let (stream, continuation) = AsyncThrowingStream<Int64, Error>.makeStream()

let handle = bridge.startFixtureUpdates(
    onUpdate: { quote in
        continuation.yield(quote.rateMillionths)
    },
    onTerminal: { terminal in
        // Finish, complete, fail, or cancel the Swift stream.
    }
)
```

One terminal callback owns stream completion. Avoid emitting updates after terminal completion. The lab also prevents duplicate terminal handling in the request continuation.

## Cancellation ownership

A cancellation handle is operation-specific. One handle is not the repository lifecycle; `close()` closes the bridge and repository scope.

Recommended ownership:

1. Swift creates a handle slot for an operation.
2. Swift installs a handle or immediately cancels it if cancellation already happened.
3. Swift calls `cancel()` on task cancellation.
4. Kotlin reports a terminal cancelled value.
5. The Swift adapter observes cancellation and closes the continuation/stream.
6. Swift calls `close()` when the UI owner is disposed.

The bridge callback and cancellation may execute on another thread. Never call Kotlin under the Swift handle lock. Use locking only to atomically install, finish or cancel the handle, then invoke `cancel()` outside the lock.

## Cancellation caveats

Verified:

- Superseded Swift requests cancel Kotlin work.
- Stream cancellation reports Kotlin cancellation and leaves a repository usable for a fresh operation.
- SwiftUI screen cleanup closes the bridge and cancels owned work.
- A Kotlin terminal is observed as cancelled for the affected operation.

Not proven:

- A simulator navigation gesture itself as the source of cancellation.
- Physical-device lifecycle behavior.
- Cancellation correctness for arbitrary third-party dispatchers or thread hops.
- That every code location reports exactly one terminal callback.

## Memory and lifecycle

- Keep the Kotlin bridge as a property of a Swift owner.
- Do not store callbacks that strongly reference disappearing UI state.
- Cancel Swift tasks and Kotlin handles when the owner disappears.
- Call `close()` after all work is cancelled.
- Create a fresh bridge/client if the bridge has already been closed.
- Do not construct a separate repository and bridge for every UI field update.

## Generated API troubleshooting

| Problem                      | First check                                                                                |
| ---------------------------- | ------------------------------------------------------------------------------------------ |
| Framework not found          | Run Script generated the framework and Xcode sees the built-products path                  |
| Swift type name changed      | Rebuild and compare the generated Objective-C header                                       |
| Callback never completes     | Verify terminal callback and handle lifecycle                                              |
| Stream hangs                 | Confirm terminal completion and no duplicate callback owner                                |
| Cancellation becomes failure | Distinguish `CancellationException`/`Cancelled` from ordinary `Failed`                     |
| Duplicate symbols            | Check static framework linker flags and embedding phases                                   |
| Main-actor compiler error    | Mark UI state and injected test clients appropriately; bridge callbacks may be nonisolated |

## Verification evidence

Seven Swift converter tests and 13 async/interop tests passed on iPhone 17 / iOS 27.2 or 27.3 at the stages where those checks ran. The clean-clone audit passed 13/13 through the direct static-framework build on iOS 27.3.

No claim is made for CocoaPods, SwiftPM/XCFramework binary distributions, physical devices, live networking or app archives.
