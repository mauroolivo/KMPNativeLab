# Stage 7 — Production integration guide and UI Matters article
**IDE: VS Code for consolidation and writing; Xcode/Android Studio for targeted manual verification. Read COURSE_MASTER.md, COURSE_PROGRESS.md and docs/KMP_LAB_JOURNAL.md first.**

## 7.1 — Distribution and existing-project audit
Read real build files and recorded evidence. Verify documented direct integration from a clean checkout if practical (use disposable clone, preserve work; no destructive cleanup). Investigate local XCFramework generation using supported Gradle tasks and inspect slices. If feasible, consume it in a disposable iOS configuration/copy without linking the same framework twice. Treat binary consumption as optional hands-on extension; if not executed, label it a documented alternative, not a verified recipe. Compare direct integration, XCFramework/binary SwiftPM and CocoaPods where relevant, including versioning/checksums, signing, symbols, dependencies, architectures and CI. No remote publishing.

Audit mature iOS adoption: keep native UI; adopt pure shared logic first; adapters, task lifetimes, build integration, naming, release builds, tests, debugging, ownership, updates and rollback. Record clean/incremental timing only if measured with comparable conditions. Identify any unverified device/archive/CI work.

## 7.2 — Write publication materials
Write the following using **actual project files and verified journal evidence**, not a generic summary or fabricated output:
- docs/KMP_IOS_INTEGRATION_GUIDE.md: reproducible prerequisites, version table, relative repository paths, actual Gradle and Xcode setup, commands, screenshot references, direct integration, async boundary, testing, troubleshooting, CI considerations, optional binary alternatives and adoption/rollback checklist.
- docs/KMP_SWIFT_INTEROP_CHEATSHEET.md: actual exported API examples, Type mapping, nullability, errors, suspend/Flow adapter, cancellation, ownership and caveats.
- docs/ARTICLE_KMP_NATIVE_UI_SHARED_LOGIC.md: complete editorial draft for uimatters.io, suggested title “Integrating Kotlin Multiplatform into an Existing iOS Application — Native SwiftUI, Shared Business Logic”.
- docs/KMP_CAPTURE_PLAN.md: evidence inventory and missing captures, with captions, filenames, reproduction steps and source locations.

Article framing: **Problem → Investigation → Implementation → Stress test → Evidence → Production implications**. Audience: experienced iOS engineers, mobile leads and decision-makers. Show the difference between independent native baselines and shared logic; include the actual migration diff and Swift call sites, configuration and pitfalls, shared tests, cancellation limitations, and when KMP is not worth the additional build complexity. Connect to customer value: incremental modernization without rewriting the existing iOS UI, consistent business rules, and measurable maintenance/verification benefits where demonstrated. Avoid marketing and generic technology history.

Use a simple architecture diagram distinguishing native presentation from shared domain/data. Include paired Android/iOS baseline and integrated screenshots if captured, generated interface, Gradle source tree, Xcode build-phase evidence and test output. Mark missing visuals as capture tasks, not as evidence. Link official sources and versions; link GitHub only if a real authorized repository URL exists. Never expose secrets or client material. Write the article now, after experiments, and leave external publishing for Mauro's approval.

## Completion
Update progress and journal. Report whether both apps actually build/run, tests passed, integration/cancellation were verified, and which production checks remain open. The lab is evidence for an article, not proof of production readiness. Stop after each exercise.
