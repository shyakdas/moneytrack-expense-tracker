<!-- Copyright (c) 2026 shyakdas -->

# Development guide

How to test MoneyTrack, what CI runs and how it ships. To get the app running, start with the [README](../README.md#run-it).

Android configuration: `compileSdk = 37`, `targetSdk = 37`, `minSdk = 24`. CI builds with JDK 21.

| Flavor | App id | Use |
| --- | --- | --- |
| `dev` | `com.moneytrack.dev` | Local work |
| `prod` | `io.github.shyakdas.moneytrack` | Google Play |

## Tests and checks

| Goal | Command |
| --- | --- |
| Lint and static analysis | `./gradlew ktlintCheck detekt :app:lintDevDebug` |
| Unit tests | `./gradlew testDebugUnitTest` |
| Shared code on the JVM and in WebAssembly | `./gradlew :shared:jvmTest :shared:wasmJsNodeTest` |
| Shared code on the iOS simulator (macOS) | `./gradlew :shared:iosSimulatorArm64Test` |
| Check screenshots | `./gradlew verifyPaparazziDebug` |
| Record screenshots after a UI change | `./gradlew :app:recordPaparazziDevDebug` |
| Compile the UI tests | `./gradlew :app:compileDevDebugAndroidTestKotlin` |
| Unit tests with a Jacoco report | `make coverage` |

End-to-end flows run with Maestro on an emulator or phone. See [.maestro/README.md](../.maestro/README.md).

## CI

| Workflow | What |
| --- | --- |
| `pr-quality-checks.yml` | Lint, unit tests with coverage and Paparazzi snapshots on pull requests |
| `pr-multiplatform.yml` | Shared code on the JVM, web and iOS, plus the web and iPhone builds |
| `pr-rules.yml` | Conventional Commit title with a lowercase subject, description of at least 20 characters |
| `ui-automation.yml` | Compose UI tests and Maestro flows on an emulator |
| `regression.yml` | Unit, snapshot, shared and emulator tests with one report, before a release |
| `nightly.yml` | Lint, tests and snapshots every night |
| `build-apk-main.yml` | APK build on `main` |
| `build-play-bundle.yml` | Signed production bundle |
| `deploy.yml` | Release to closed testing or production |
| `play-listing.yml` | Updates the Play listing from [`store-listing/`](../store-listing/README.md) |

## Releasing

Ship with **Actions > Deploy to Google Play** or the Deploy buttons on the [releases dashboard](https://shyakdas.github.io/releases/). Closed testing cuts `release/x.y`, runs the regression suite, uploads the signed production bundle and tags `vX.Y.Z`. Production promotes the closed testing build after the owner's approval. The steps are in [releasing.md](releasing.md).

## More docs

- [Analytics events](analytics-events.md)
- [Crashlytics](crashlytics.md)
- [A/B testing](ab-testing.md)
