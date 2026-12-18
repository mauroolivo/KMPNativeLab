# Kotlin Multiplatform — Native UI, Shared Logic

A short hands-on course for Mauro, a senior native iOS engineer integrating KMP into an existing iOS project.

**8 stages (0–7).** Aim for 6–8 hours of core hands-on work, excluding tool installation, troubleshooting, optional experiments and article writing. This is a learning repository, not a customer's codebase or a production-ready currency application.

## Start here

1. Extract these ten Markdown files into a new empty directory, e.g. `~/Developer/KMPNativeLab`.
2. Open that directory in VS Code; use the existing GitHub Copilot subscription.
3. Attach or explicitly reference this file, `COURSE_PROGRESS.md`, and `00_SETUP_PROMPT.md` in Copilot Chat.
4. Say: **Read these three files and start Exercise 0.1. Stop after the exercise.**
5. Follow the IDE column below. Create applications using their native IDEs when instructed, not before.
6. When staying in the same IDE/session, just say `next`. When switching IDEs, use the handoff instruction below.

| Stage | Prompt | IDE | Result |
|---|---|---|---|
| 0 | 00_SETUP_PROMPT.md | VS Code | Toolchain and repository baseline |
| 1 | 01_ANDROID_NATIVE_PROMPT.md | Android Studio | Standalone Kotlin/Jetpack Compose app |
| 2 | 02_IOS_NATIVE_PROMPT.md | Xcode | Standalone SwiftUI app |
| 3 | 03_KMP_SHARED_MODULE_PROMPT.md | Android Studio | Shared pure Kotlin logic and tests |
| 4 | 04_ANDROID_INTEGRATION_PROMPT.md | Android Studio | Android consumes shared module |
| 5 | 05_IOS_INTEGRATION_PROMPT.md | Xcode | Existing iOS app consumes shared framework |
| 6 | 06_ADVANCED_INTEROP_PROMPT.md | Android Studio, then Xcode | Shared async data; native presentation |
| 7 | 07_PUBLICATION_PROMPT.md | VS Code, native IDEs for manual verification | Integration guide, evidence and publication draft |

## Simple handoff between IDEs

One repository, independent IDE chat sessions, one shared progress file. No agent orchestration, MCP server or CLI agent required.

In the next IDE, attach or reference the repository-root master, progress and current stage prompt. Paste:

> Read COURSE_MASTER.md, COURSE_PROGRESS.md and the current stage prompt. Inspect the existing files, resume the next incomplete exercise, and stop after it. Do not redo previous stages or assume chat history is shared.

If the IDE's chat cannot access files outside its project, attach them manually or paste their contents. At the end, ensure the actual root progress file is updated (manually if necessary). Do not create competing copies inside each app. Never start multiple agents editing the same files at once.

## Agent contract (applies to every stage)

- Be a hands-on mentor, not an autonomous app factory. Explain the goal and minimum concepts first, give exact file changes and commands or IDE steps, verify behavior, explain the result and stop.
- Read progress and inspect the real repository before editing. Work only on the current exercise. With each `next`, advance one exercise; follow-up questions do not advance it. At a stage/IDE boundary, tell Mauro which IDE and prompt to open, then stop.
- Keep the project working. Protect existing changes. Ask before installations, global configuration, network-dependent actions, destructive operations or commits. No secrets, real client data or credentials in files or logs.
- Inspect actual versions, compatibility and available tasks. Consult version-matched official Kotlin, Android, Gradle and Apple documentation; record exact links and dates for important decisions. Never invent APIs, generated interfaces, successful builds or measurements.
- When a GUI action is needed, give clear instructions in the native IDE and wait for confirmation. If the agent cannot verify a build or emulator run, mark it unverified until Mauro supplies evidence.
- At each exercise end, update root `COURSE_PROGRESS.md` and append to `docs/KMP_LAB_JOURNAL.md`: changes, commands, results, errors/fixes, decisions, evidence paths, limitations. Keep progress brief; the journal holds detail. Mark blocked work honestly.
- Use small, deterministic examples. No unnecessary frameworks, backend, authentication, DI container, UI polish or shared navigation. No Compose Multiplatform.
- Keep SwiftUI and Jetpack Compose native, including each platform's presentation state, navigation, lifecycle, localization and formatting. Share domain models, validation, conversion and later small data-access logic. Use a thin Swift adapter where it helps.

## Repository shape

Start with only these course files. Android Studio creates the Gradle workspace at stage 1; prefer root-level Gradle files and sibling app/module directories if supported, otherwise record the actual Gradle root and paths. Do not manually scaffold before the relevant stage.

```text
KMPNativeLab/
  COURSE_MASTER.md
  COURSE_PROGRESS.md
  00_SETUP_PROMPT.md ... 07_PUBLICATION_PROMPT.md
  androidApp/       # native Android app (stage 1)
  iosApp/           # independent Xcode project (stage 2)
  shared/           # KMP module (stage 3)
  gradle/           # wrapper/version catalog if generated
  gradlew
  settings.gradle.kts
  build.gradle.kts
  docs/
```

Use one Git repository; avoid nested .git directories. Preserve Gradle wrapper, build configuration and native project files. Ignore machine-local settings, credentials and build outputs. Record actual project names, Gradle root, Xcode project/scheme and framework name in progress.

## Lab application and contract

A tiny currency converter: amount field, source/destination currency, result; add refresh/loading/error in stage 6. Start with independent native implementations, then remove duplicated logic only after baseline tests and screenshots.

Agree on deterministic shared fixtures in stage 0:
- EUR → USD at fixed fixture rate 1.085: 100.00 → 108.50.
- Same currency → unchanged amount (subject to chosen rounding).
- Zero, invalid/negative or non-finite amounts, missing rates and rounding boundary: define exact semantics and test on both platforms.
- Choose one explicit numeric representation and rounding policy, including tie behavior and overflow/range checks. Keep policy identical across platforms. A learning converter is not financial settlement software; do not claim production-grade decimal precision.
- Use fixture data; no real exchange-rate API required.

## End results

Both apps consume one shared KMP implementation and retain native UI. Verify shared and native integration tests, async behavior, cancellation limits, and direct Xcode integration. Optional work must not obscure the core path. The final stage writes:

- docs/KMP_IOS_INTEGRATION_GUIDE.md
- docs/KMP_SWIFT_INTEROP_CHEATSHEET.md
- docs/ARTICLE_KMP_NATIVE_UI_SHARED_LOGIC.md
- docs/KMP_CAPTURE_PLAN.md
- docs/KMP_LAB_JOURNAL.md (accumulated)

For UI Matters, focus on incremental adoption, native experience, engineering judgment, and reproducible evidence. No external publication without approval.
