# Stage 5 — Integrate KMP into the existing Xcode project
**IDE: Xcode | Read COURSE_MASTER.md and COURSE_PROGRESS.md first.**

## 5.1 — Direct framework integration
Use the existing independently created iOS project; do not replace it with a KMP template. Inspect the shared module's actual framework artifact and supported direct integration task (commonly embedAndSignAppleFrameworkForXcode). Follow official version-matched Kotlin instructions. Use the correct wrapper and repo-relative paths from the Xcode project; inspect Debug/Release, SDK/architecture, phase ordering, framework linking/search or embedding settings only where required. Check script sandboxing and signing implications. If the documented process requires a security-setting exception, explain its scope and alternatives and request approval; do not blanket-disable protections.

Guide manual Xcode configuration step by step. Import the generated module in Swift and make a minimal call. Build/run on simulator; distinguish compilation, linking and runtime loading. Record exact settings, script and successful (or blocked) build evidence.

## 5.2 — Swift adapter and regression checks
Inspect the exported interface/header, including naming, primitives, nullable/boxed values, collections, data classes and error representation. Use a small Swift adapter to translate Kotlin results into ergonomic Swift types where useful; no duplicate conversion algorithm. Replace the original converter and keep native SwiftUI state/UI. Run existing Swift tests and a boundary integration test; compare fixture output and baseline UI. Explore safe error mapping, @Throws where relevant, without causing an uncaught Kotlin crash in the main app.

Create one reversible misconfiguration (wrong module or path), read the first causal build error, restore. Change a shared function temporarily; verify regeneration and updated output, then revert. Document troubleshooting and observed rebuild behavior.

End: update progress and journal. Open Android Studio and 06_ADVANCED_INTEROP_PROMPT.md for 6.1. Stop after each exercise per master.
