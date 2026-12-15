# SIVA's AutoPilot

A native Android automation starter project written in Kotlin.

## Included in version 1.0
- One-time and daily scheduled automations
- Notification action
- Open a website
- Launch an installed app by package name
- Copy a prepared prompt after tapping the notification
- Enable/disable/delete automations
- Execution history
- Restore scheduled tasks after device reboot
- GitHub Actions APK build

## Build an APK with GitHub Actions
1. Create a GitHub repository named `SIVAs-AutoPilot`.
2. Upload the complete contents of this project to the repository root.
3. Open **Actions** and allow workflows if GitHub asks.
4. Select **Build SIVA's AutoPilot APK** and press **Run workflow**.
5. Open the completed workflow run.
6. Under **Artifacts**, download `SIVAs-AutoPilot-APK`.
7. Extract the ZIP and install `app-debug.apk` on your Android phone.

A push to `main` also starts a build.

## Build locally
Requirements: JDK 17 and Gradle 8.9.
Run:
```bash
gradle assembleDebug
```
APK output:
`app/build/outputs/apk/debug/app-debug.apk`

## Notes and limitations
- Android may delay inexact alarms due to Doze, battery optimization, or manufacturer restrictions.
- This starter uses `setAndAllowWhileIdle`; it does not promise second-perfect timing.
- Notifications require notification permission on Android 13+.
- For **Open app**, enter the Android package name, not its display name. Example: `com.android.chrome`. Package names vary by app/version.
- **Copy prompt** places the text on the clipboard when the user taps the notification and AutoPilot opens. Android restricts background clipboard access.
- It cannot silently type/send messages inside Claude or other apps. That requires explicit, user-enabled accessibility automation and must be designed around each app's interface.
- Android may restrict launching another app directly from the background. If blocked, use the notification to open AutoPilot and tap through.
- This is an editable foundation, not yet a full Tasker replacement. Add actions and triggers incrementally.
