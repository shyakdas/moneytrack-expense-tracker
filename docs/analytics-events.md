# Analytics events

MoneyTrack follows the naming scheme it shares with Picmorrow: snake_case names, object then past-tense verb,
short fixed param values, and never text the user typed (notes, category names, amounts, receipt text).
Counts go out as buckets ("0", "1-5", "6-20", "21+"). All events live in `analytics/Events.kt`.

Nothing is sent when **Settings > Usage data** is off, because that switch turns Analytics collection off. The two
privacy switches themselves are never logged.

## Screens

One `screen_view` each time a screen opens, sent from the nav host. `screen_name` and `screen_class` are the route
without its arguments: onboarding, pin_setup, pin_auth, home, transaction, profile, statements, statement,
payment_alerts, settings, currency, theme, security, notification, about, privacy_policy, export_data,
security_pin_setup, expense. Settings, About and Privacy policy also send `settings_opened`, `about_opened` and
`privacy_policy_opened`, the names Picmorrow uses.

## Actions

| Event | Params | When |
|---|---|---|
| expense_saved | source (new, edit), payment_method, has_attachment, repeats, from_payment_alert | An expense is saved |
| category_created | source (manual, voice) | A new category is added |
| voice_entry_used | filled_amount | A spoken sentence fills the form |
| receipt_scanned | found_amount | A scanned receipt fills the form |
| attachment_added / attachment_removed | type | A photo or file is attached or removed |
| repeat_set / repeat_removed | frequency | A repeat is set or removed |
| budget_saved | | A monthly budget is saved |
| time_range_changed | range | Home's week, month or year switch |
| month_changed | screen (home, transaction) | Another month is picked |
| transaction_deleted | source (home, transaction) | An expense is deleted |
| transaction_sorted | sort | The list's sort changes |
| transaction_filtered | filtered | A category filter is set or cleared |
| insight_dismissed | kind (budget_warning, monthly_summary, payment_alert) | A Home card is closed |
| sheet_opened | sheet (edit_profile, clear_data, profile_photo) | A Profile sheet opens |
| profile_name_saved, profile_photo_changed, profile_photo_removed, local_data_cleared | | Profile changes |
| export_started | data_type, range, format | Export starts |
| export_finished | format, result (success, failed) | Export ends |
| theme_changed | mode (system, light, dark) | Theme changes |
| currency_changed | currency (ISO code) | Currency changes |
| reminders_per_day_changed | count | Reminder count changes |
| budget_warnings_toggled, monthly_summary_toggled, payment_alerts_toggled | enabled | A Settings switch flips |
| app_lock_changed | method (pin, biometric, none), source (pin_setup, settings) | The app lock is set or removed |
| biometric_result | result, source | The fingerprint prompt in Settings answers |
| app_unlocked / app_unlock_failed | method (pin, biometric) | The lock screen opens or refuses |
| onboarding_completed | | Onboarding finishes |
| notification_permission_result | granted | Android answers the notification prompt |
| force_update_shown, force_update_tapped | | The block screen shows, or its button is tapped |
| soft_update_shown, soft_update_accepted, soft_update_later, soft_update_restarted | | The "new version" card |
| announcement_shown, announcement_dismissed, announcement_link_opened | announcement_id | The Remote Config banner |
| review_prompt_requested | saved_expenses (bucket) | Play's rating prompt is asked for |
| experiment_exposure | experiment, variant | An A/B experiment is read (see ab-testing.md) |

Each event and screen also leaves a Crashlytics breadcrumb (`event: <name>`, `screen: <name>`) and updates the
`last_event` and `screen` custom keys, so a crash report shows what led up to it.
