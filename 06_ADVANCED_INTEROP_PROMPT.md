# Stage 6 — Shared data and Swift–Kotlin interoperability
**IDE: Android Studio for 6.1–6.2; Xcode for 6.3–6.4. Read COURSE_MASTER.md and COURSE_PROGRESS.md first.**

Keep this stage focused: one small shared rate repository, deterministic asynchronous fixtures, one streaming example, native state. No Compose Multiplatform, shared ViewModel, backend or cache framework.

## 6.1 — Shared async repository (Android Studio)
Introduce pinned compatible Ktor and Kotlin serialization dependencies if possible. Implement a minimal commonMain rate client/repository, DTO mapping and error semantics; configure platform engines as needed. Use Ktor MockEngine or injected fixture transport, not a live service. Add a cancellable suspend operation and a small Flow of fixture updates; define lifecycle/scope ownership and cleanup. Test success, malformed/missing data, failure and cancellation. If dependencies are blocked, keep an equivalent fake suspend/Flow repository and explicitly mark Ktor integration unverified.

## 6.2 — Android async UI (Android Studio)
Connect the native Compose/ViewModel screen to the repository. Add refresh, loading, result, error and retry. Observe coroutine lifetime, cancellation and repeated requests. Run common and Android tests. Record exported API and instructions for the Swift agent. Update progress and stop; next exercise is in Xcode. Do not have the Android agent edit Swift implementation.

## 6.3 — Swift interoperability and native async UI (Xcode)
Inspect the newly built framework interface; verify export behavior of nullable values, collections and errors, suspend functions and Flow. Explain the actual export mechanism (Objective-C interoperability or Swift export if supported); distinguish API shape from runtime behavior. Implement an ergonomic small Swift adapter for async calls and Flow consumption using a supported approach. Use native Swift async/await and MainActor-safe observable presentation state. Add a minimal shared Kotlin bridge only if needed; request the Android Studio agent to make that change, record the handoff, then resume this exercise.

Verify real cancellation propagation and lifetime, not just hiding stale results. Swift Task cancellation may not stop Kotlin coroutines automatically. Test leaving a screen during delayed work and rapid refresh; cancel or discard superseded results intentionally, release subscriptions and scopes, record limitations. Explain ARC vs Kotlin/Native GC, retention across boundaries and Sendable/isolation constraints. Optional: compare SKIE/KMP-NativeCoroutines only if necessary for a working integration and compatible with the toolchain; do not install both by default.

## 6.4 — Cross-platform verification (Xcode / Android Studio as needed)
Run Swift integration tests and repeat relevant shared/Android checks. Verify equivalent fixture results, loading/failure/retry, cancellation and stream completion on both. Inspect one cross-language diagnostic trace/log. If a native IDE check needs manual action, ask Mauro and mark it pending until confirmed. Save evidence, actual interface snippets, and screenshots of both native UIs. No performance claims without measurements.

End: update progress and journal; open repository root in VS Code with 07_PUBLICATION_PROMPT.md. Stop after each exercise per master.
