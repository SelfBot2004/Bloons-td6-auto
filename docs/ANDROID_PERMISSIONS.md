# Android Permissions and Safety

## Screen capture
Use Android MediaProjection and the system consent flow. Handle session termination and permission revocation. Do not bypass secure-window protections or capture content Android makes unavailable.

## Touch automation
Use an AccessibilityService only for user-authorised game UI gestures. Explain its purpose and how to disable it in Android Settings. Do not inspect unrelated apps or collect credentials.

## Floating overlay
Request draw-over-other-apps permission through Android Settings. Keep the overlay dismissible and provide a persistent, obvious pause/stop control during automation.

## Safety requirements
- Never hide or misrepresent Android permission prompts.
- Never bypass DRM, anti-cheat, payment systems or account restrictions.
- Never modify Netflix/BTD6 installation, files or memory.
- Stop on capture loss, service disconnection, uncertain state or unexpected UI.
- Do not automate real-money purchases or external payment dialogs.
- Store screenshots only when explicitly needed for local debugging and provide a way to clear diagnostics.
- Do not upload screen contents or gameplay telemetry by default.
- Capture/process only after the user explicitly starts a session.

## Compatibility
Validate foreground-service types, MediaProjection lifecycle, overlay restrictions and accessibility gesture behaviour on the actual phone and Android version. Permissions may be revoked and must be checked at runtime.
