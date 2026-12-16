# Crashlytics

Crashes are reported on their own. Caught errors that matter are sent as non-fatals through
`crash/FirebaseCrashReporter`, each after an `error: <where>` breadcrumb and with the `last_error` key set:
statements_catch_up, month_end_statements, statements_screen, budget_warning_check, receipt_scan, export_build,
profile_photo_save, announcement_dismiss and review_prompt. A cancelled coroutine is never reported.

Every report carries the keys `version_name`, `version_code`, `build_type` and `environment` (dev or prod).
Nothing is sent when **Settings > Crash reports** is off.

## Readable release stack traces

Release builds keep line numbers (`proguard-rules.pro`) and upload the R8 mapping file
(`mappingFileUploadEnabled = true`), so release crashes show the real class and line.

## Test crash (debug builds only)

```
adb shell am broadcast -a com.moneytrack.debug.TEST_CRASH -p com.moneytrack.dev
```

The app crashes with `TestCrashException`. Open it again so the report uploads, then look in the moneytrack-dev
Crashlytics dashboard. The dev `google-services.json` in the repo has a placeholder key, so use your real dev file for
this check.
