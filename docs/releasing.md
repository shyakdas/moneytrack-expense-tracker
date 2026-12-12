# Releasing MoneyTrack

Every release goes through the full regression suite before it is tagged.

## What runs

The **Regression** workflow (`.github/workflows/regression.yml`) runs everything the app has:

- ktlint, detekt and Android lint
- all unit tests and the Paparazzi screenshot tests
- the shared voice parser tests on the JVM and in WebAssembly
- every Compose UI test and every Maestro flow on an Android 14 emulator, in English and Hindi

Its last job, **Regression report**, passes only when all of these pass.

It runs on a pull request into `main` or `release/*` that has the `regression` label (and on every
push while the label is on), from Actions > Regression > Run workflow, and when Cut Release starts it.

## Cutting a release

1. Actions > **Cut Release** > Run workflow on `main`, with a version like `1.1.0`.
2. It creates `release/1.1` from `main` (a patch like `1.1.1` reuses the branch), opens the release PR
   with the `regression` label and starts Regression on the branch.
3. Set `versionCode` and `versionName` in `app/build.gradle.kts` on the branch if they need to change.
   Each push to the release PR runs Regression again.
4. When Regression is green, open the Cut Release run and approve the **Tag the release** job. It
   checks that Regression passed for the branch's latest commit, then tags it `v1.1.0`.
5. Build and upload the release the way you do today, then merge the release PR into `main`.

Cut Release never builds, signs or uploads anything.

## One-time setup

- Settings > Environments > New environment named `release`, with yourself as a required reviewer.
  Without it, the tag job runs without waiting for approval (it still refuses to tag unless
  Regression passed).
- Settings > Actions > General > Workflow permissions: tick
  "Allow GitHub Actions to create and approve pull requests", so Cut Release can open the release PR.
