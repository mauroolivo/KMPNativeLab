# Stage 1 — Standalone native Android
**IDE: Android Studio | Read COURSE_MASTER.md and COURSE_PROGRESS.md first.**

## 1.1 — Build the baseline
Guide Mauro through Android Studio's standard native Android project wizard (Kotlin, Jetpack Compose for Android only). Choose the existing repo as workspace where supported; otherwise create a subdirectory and record its actual Gradle root. Avoid nested Git repositories. Inspect generated Gradle wrapper, version catalog and plugin settings. Confirm compatible versions with stage 0, not arbitrary upgrades.

Implement the smallest screen: amount, two currency selectors and result. Keep converter and validation in a plain Kotlin class/function, separate from Compose. Use native screen state or a simple ViewModel. Use the agreed deterministic fixture; explain only Kotlin syntax unfamiliar to Swift engineers. Run on emulator and save a baseline screenshot or record that it still needs capturing.

## 1.2 — Test the logic
Add JVM unit tests for the agreed fixtures, rounding and invalid input. Show actual Gradle test/build commands using the generated wrapper and task names. Explain Kotlin data classes/nullability and error representation. Keep the implementation independent of KMP. Record files, test output and baseline behavior in the journal and progress. Offer a Git checkpoint.

End: switch to Xcode with 02_IOS_NATIVE_PROMPT.md. Stop after each exercise per master.
