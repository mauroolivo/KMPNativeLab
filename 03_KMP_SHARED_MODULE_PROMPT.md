# Stage 3 — Create the shared KMP module
**IDE: Android Studio | Read COURSE_MASTER.md and COURSE_PROGRESS.md first.**

## 3.1 — Targets and source sets
Add a KMP module to the existing Android Gradle workspace, using the Android library/KMP plugin arrangement supported by the actual compatible toolchain. Consult official migration/compatibility guidance; do not replace the standalone Android app. Configure Android and needed Apple device/simulator targets (typically iosArm64 and iosSimulatorArm64; add iosX64 only if required). Explain commonMain, commonTest, androidMain, iosMain and default hierarchy. Inspect Gradle tasks. Configure a named Apple framework; explain static/dynamic linkage and choose one. Verify framework generation on the Mac; record actual task, output and module name.

## 3.2 — Extract pure logic
Move the Kotlin conversion, validation and domain models into commonMain and relevant tests into commonTest. Preserve the exact fixture contract. Keep API small, platform-neutral and easy to export to Swift. Use expect/actual only if needed (optional tiny example). Run shared tests on available targets and record actual results. Keep the native apps' baselines until each is deliberately connected; if moving code would break Android prematurely, keep a temporary baseline copy and remove it in 4.1.

End: stay in Android Studio and open 04_ANDROID_INTEGRATION_PROMPT.md. Stop after each exercise per master.
