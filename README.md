# HandsAI — Phase 1 and Phase 2 starter

Native Android project:
- Kotlin
- Jetpack Compose
- minSdk 26
- compileSdk 35 / targetSdk 35

## Open and build
1. Install Android Studio on a computer.
2. Open this `HandsAI` folder as an existing Gradle project.
3. Allow Gradle sync to finish.
4. Connect an Android phone with USB debugging enabled.
5. Press Run.

This environment did not run an Android SDK/Gradle device build, so compilation and device behavior must be verified in Android Studio. Do not treat this ZIP as a tested APK.

## Phase 1 test
1. Install and launch HandsAI.
2. Tap **Open Accessibility Settings**.
3. Enable **HandsAI Screen Reader**.
4. Return to HandsAI.

## Phase 2 test
1. Open a simple app such as Android Settings.
2. Return to HandsAI.
3. Tap **Refresh UI tree**.
4. Confirm visible accessible controls and labels appear.
5. Tap a harmless button using its numbered debug control.
6. Repeat after navigating to a different screen.

## Current scope
This is the Phase 1–2 foundation only. It is deliberately a manual accessibility debugger, not yet an autonomous agent. Cloud LLM, encrypted key storage, voice, overlay, media sessions, calls, messaging, screenshot capture, action history, and on-device model are not implemented in this starter.

## Important implementation notes
- Accessibility trees can be incomplete or stale; indexes are temporary and must be refreshed before actions.
- Some apps intentionally hide sensitive content from accessibility services.
- MediaProjection requires a separate system consent flow and foreground service.
- Calls, messages, deletion, payments, and installs require explicit confirmation in the later action controller.
- Never send passwords, banking data, or UPI information to an LLM.
