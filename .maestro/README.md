# End-to-end flows (Maestro)

These flows drive the real dev build on an emulator or phone, the way a person would.

```bash
./gradlew :app:installDevDebug
maestro test --exclude-tags hindi .maestro
adb shell cmd locale set-app-locales com.moneytrack.dev --locales hi   # Android 13+
maestro test --include-tags hindi .maestro
```

| Flow | What it checks |
| --- | --- |
| 01_first_run | Onboarding, skipping the PIN, the three tabs |
| 02_add_expense | Adding an expense by hand and seeing it in Activity |
| 03_edge_empty_amount | An expense without an amount is not saved |
| 04_profile_photo | Photo options open from the avatar's screen-reader label |
| 05_settings_language | The Language row in Settings |
| 06_hindi | The app in Hindi after switching its language |

CI runs them in `.github/workflows/ui-automation.yml`, together with the Compose UI tests in `app/src/androidTest`.
