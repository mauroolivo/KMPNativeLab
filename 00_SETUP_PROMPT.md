# Stage 0 — Setup
**IDE: VS Code | Read COURSE_MASTER.md and COURSE_PROGRESS.md first.**

## 0.1 — Verify the toolchain
Inspect the Mac, Git, selected Xcode, Swift and iOS simulators (e.g. `sw_vers`, `uname -m`, `xcodebuild -version`, `xcode-select -p`, `swift --version`, `xcrun simctl list devices available`), Java (`java -version`, `/usr/libexec/java_home -V`), Android Studio, SDK and emulator. Check actual SDK locations; an unset shell variable does not prove a tool is absent. Check the version of the JDK Android Studio/Gradle will actually use. Explain Kotlin/JVM vs Kotlin/Native and why Apple builds need a Mac.

Consult the official compatibility guidance for a stable compatible Kotlin/Gradle/AGP/JDK/Xcode combination; record versions or choices still to confirm when Android Studio generates its project. Do not install standalone Gradle/Kotlin or multiple JDKs speculatively. Use the Gradle wrapper when created. Give only necessary setup instructions; verify simulators/emulator where possible. Record findings in progress and stop.

## 0.2 — Repository and fixture contract
Initialize Git if absent; check there is no existing project needing preservation. Create docs/KMP_LAB_JOURNAL.md and a small shared fixture specification in it using the master examples. Set explicit valid input, rounding and failure rules. Add sensible ignore rules, preserving native project configuration and wrapper files. Commit only with approval. Do not generate any applications or shared module yet.

End: update progress and journal; tell Mauro to open Android Studio, create a standard native Android app in the existing repository (guide in stage 1) and attach the three documents. Stop.
