# How to read and edit this project

1. `app/src/main/java/com/siva/autopilot/MainActivity.kt` — main screen and task creation.
2. `AutomationTask.kt` — data model for each automation.
3. `TaskStore.kt` — local task storage and execution history.
4. `TaskScheduler.kt` — schedule, cancel, and restore alarms.
5. `TaskReceiver.kt` — executes an automation when its alarm fires.
6. `BootReceiver.kt` — restores schedules after device reboot.
7. `app/src/main/AndroidManifest.xml` — Android permissions and component registration.
8. `.github/workflows/build-apk.yml` — builds the APK on GitHub Actions.

Make changes in the source files, commit/push to `main`, then download the new APK from Actions > workflow run > Artifacts.
