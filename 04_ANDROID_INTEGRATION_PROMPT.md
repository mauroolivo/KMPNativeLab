# Stage 4 — Consume KMP from Android
**IDE: Android Studio | Read COURSE_MASTER.md and COURSE_PROGRESS.md first.**

## 4.1 — Replace the original converter
Add the appropriate Gradle project dependency on the shared module, sync and inspect the resolved configuration. Replace the local Android converter with commonMain APIs; remove the now redundant production implementation. Keep Jetpack Compose, native state holder and navigation unchanged. Retain appropriate integration tests and avoid duplicating all common unit tests.

Run shared and Android tests, build and launch the app. Verify the exact baseline fixture results and compare the UI with the stage 1 screenshot. Make one reversible shared-logic change and verify it reaches the Android app; restore the rule. Record the shared API, dependency declaration, tests and actual Gradle commands.

End: update progress and journal; switch to Xcode with 05_IOS_INTEGRATION_PROMPT.md. Stop.
