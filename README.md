<!-- Copyright (c) 2026 shyakdas -->

<p align="center">
  <img src="store-listing/feature-graphic-1024x500.png" alt="MoneyTrack: your AI money helper. Scan receipts, add by voice, smart budget alerts." width="100%">
</p>

<p align="center">
  <b>Say it, snap it, or let the payment alert do it.</b><br>
  A private expense tracker that always shows what is left to spend this month. No account, no ads.
</p>

<p align="center">
  <a href="https://github.com/shyakdas/moneytrack-expense-tracker/actions/workflows/pr-quality-checks.yml"><img alt="PR checks" src="https://github.com/shyakdas/moneytrack-expense-tracker/actions/workflows/pr-quality-checks.yml/badge.svg"></a>
  <a href="https://github.com/shyakdas/moneytrack-expense-tracker/actions/workflows/nightly.yml"><img alt="Nightly build" src="https://github.com/shyakdas/moneytrack-expense-tracker/actions/workflows/nightly.yml/badge.svg"></a>
  <a href="https://codecov.io/gh/shyakdas/moneytrack-expense-tracker"><img alt="Coverage" src="https://codecov.io/gh/shyakdas/moneytrack-expense-tracker/branch/main/graph/badge.svg"></a>
  <a href="LICENSE"><img alt="MIT license" src="https://img.shields.io/badge/license-MIT-blue"></a>
</p>

<p align="center">
  <img alt="Kotlin" src="https://img.shields.io/badge/Kotlin-2.3-7F52FF?style=flat-square&logo=kotlin&logoColor=white">
  <img alt="Jetpack Compose" src="https://img.shields.io/badge/Jetpack-Compose-4285F4?style=flat-square&logo=jetpackcompose&logoColor=white">
  <img alt="Android 7.0+" src="https://img.shields.io/badge/Android-7.0%2B-3DDC84?style=flat-square&logo=android&logoColor=white">
  <img alt="23 languages" src="https://img.shields.io/badge/Languages-23-6C4DDB?style=flat-square">
</p>

<p align="center">
  <a href="#three-ways-to-add-a-spend">How it works</a> ·
  <a href="#screenshots">Screenshots</a> ·
  <a href="#features">Features</a> ·
  <a href="#what-stays-on-your-phone">Privacy</a> ·
  <a href="#run-it">Run it</a> ·
  <a href="#how-it-is-built">How it is built</a> ·
  <a href="#roadmap">Roadmap</a>
</p>

> [!NOTE]
> Version 2.0.2 for Android is in closed testing on Google Play. The iPhone app and the web page in this repo are early: today they only show the shared voice parser at work.

## Three ways to add a spend

<table>
<tr>
<td width="50%"><a href="https://youtu.be/5Dxtl82MQwc"><img src="docs/store/promo-video-thumbnail.jpg" alt="Watch the 30-second MoneyTrack video on YouTube"></a></td>
<td valign="top">

- **Say it.** "Spent 250 on lunch with GPay yesterday" becomes an amount, category, payment method and date.
- **Snap it.** Point at a bill and the amount, shop and date are read for you.
- **Let it come to you.** UPI and card payment notifications become drafts you add in one tap.

You check it and save. That's all.

[▶ Watch the 30-second video](https://youtu.be/5Dxtl82MQwc)

</td>
</tr>
</table>

## Screenshots

<table>
<tr>
<td width="33%"><img src="store-listing/screenshots/01-ai-receipt-scan.png" alt="Snap a receipt and the amount, shop and date are filled in"></td>
<td width="33%"><img src="store-listing/screenshots/02-ai-voice-entry.png" alt="Add spends by voice in 23 languages"></td>
<td width="33%"><img src="store-listing/screenshots/03-ai-payment-drafts.png" alt="Payment alerts become draft expenses"></td>
</tr>
<tr>
<td width="33%"><img src="store-listing/screenshots/04-ai-smart-alerts.png" alt="A heads-up before you overspend"></td>
<td width="33%"><img src="store-listing/screenshots/06-monthly-budget.png" alt="Set a monthly budget"></td>
<td width="33%"><img src="store-listing/screenshots/07-pdf-export.png" alt="Export a PDF or CSV"></td>
</tr>
</table>

## Features

**Know what's left**
- A monthly budget, what is left of it, and a daily amount that keeps you on track
- Spending by category and the last 7 days at a glance
- A warning when you are ahead of your budget's pace, or one category is well above your usual
- A review of last month on the 1st

**Add spends quickly**
- Voice in 23 languages, also from a home screen widget and a Quick Settings tile
- Receipt scan, payment alert drafts, or typing it in
- Repeating expenses, attachments and your own categories

**Yours to keep**
- Export a PDF statement or a CSV file
- PIN or fingerprint lock
- Reminders to log your spends
- Light and dark themes, 23 app languages and your own currency

<details>
<summary><b>The 23 languages</b></summary>

English, Hindi, Bengali, Kannada, Marathi, Telugu, Tamil, Gujarati, Urdu, Malayalam, Odia, Punjabi, Assamese, Spanish, French, German, Portuguese, Russian, Arabic, Chinese, Japanese, Korean and Turkish.

</details>

## What stays on your phone

There are no MoneyTrack servers. Your expenses are stored in a database on your phone.

| | Where it happens |
| --- | --- |
| Expenses and budgets | On your phone |
| Reading a receipt | On your phone, with ML Kit |
| Reading payment alerts | On your phone. Off until you turn it on, and one-time codes are ignored |
| Budget warnings and the monthly review | On your phone, from your own numbers |
| Turning speech into text | Your phone's speech service, which may use Google's servers when it can't work offline |
| App statistics, crash reports and settings | Firebase. Never your amounts, notes or receipts, and statistics and crash reports can be turned off in Settings. See the [event list](docs/analytics-events.md) |

## Run it

You need JDK 21 and the latest stable Android Studio.

```bash
git clone https://github.com/shyakdas/moneytrack-expense-tracker.git
cd moneytrack-expense-tracker
./gradlew :app:assembleDevDebug
```

In Android Studio, pick the `devDebug` variant. To use your own Firebase projects, replace `app/src/dev/google-services.json` and `app/src/prod/google-services.json`.

**iPhone** (Apple Silicon Mac, Xcode 16 or newer): follow [iosApp/README.md](iosApp/README.md).

**Web**: `./gradlew :webApp:wasmJsBrowserDistribution` builds a static page where you can type a sentence and see the expense it becomes.

Tests, CI and releases are in the [development guide](docs/development.md).

## How it is built

The Android app is Jetpack Compose with one folder per feature, split into `presentation`, `domain` and `data`. The parts that understand language and money are plain Kotlin in `shared`, so the phone, the iPhone app and the browser all run the same code.

```mermaid
flowchart LR
    V[Voice] --> VP[VoiceExpenseParser]
    R[Receipt photo] --> ML[ML Kit text] --> RP[ReceiptTextParser]
    N[Payment alert] --> PP[PaymentAlertParser]
    subgraph shared["shared (Kotlin Multiplatform)"]
        VP
        RP
        PP
        B[BudgetCoach]
    end
    VP --> C[You check and save]
    RP --> C
    PP --> C
    C --> DB[(Room, on your phone)]
    DB --> B --> W[Budget warnings]
```

| Module | What is in it |
| --- | --- |
| `app` | The Android app: screens, Room database, reminders, widget and tile |
| `shared` | Voice, receipt and payment alert parsers, budget warnings and the monthly review |
| `designsystem` | Theme, cards, form controls and navigation bars |
| `iosApp` | A first iPhone screen on the shared parser, with a Shortcuts and Siri action |
| `webApp` | The shared parser in the browser, through WebAssembly |

**Built with** Kotlin, Jetpack Compose, Material 3, Hilt, Room, DataStore, ML Kit and Firebase. **Checked with** ktlint, detekt, Paparazzi, Jacoco and Maestro.

> [!TIP]
> Start with [`VoiceExpenseParser`](shared/src/commonMain/kotlin/com/moneytrack/voice/parser/VoiceExpenseParser.kt). It turns a spoken sentence in any of the 23 languages into an expense using word lists and rules, with no language model and no network call.

## Roadmap

- [x] Receipt scan, payment alert drafts and smart budget alerts
- [x] Voice parser shared by Android, iPhone and the web
- [ ] Production release on Google Play
- [ ] Home, Activity and Add expense on iPhone
- [ ] Database and repositories moved into `shared`

## Contributing

Contributions are welcome. Start with [CONTRIBUTING.md](CONTRIBUTING.md) and the [code of conduct](CODE_OF_CONDUCT.md). Please report security problems as [SECURITY.md](SECURITY.md) describes.

## License

[MIT](LICENSE) © 2026 shyakdas
