# Releasing MoneyTrack

## Deploy to Google Play (the way to ship)

Press **Cut release**, **Deploy to closed testing** or **Deploy to production** on
[shyakdas.github.io/releases](https://shyakdas.github.io/releases/), or go to Actions >
**Deploy to Google Play** > Run workflow on `main` and pick the track. The dashboard shows the
current release's progress: branch cut, Regression, closed testing, release PR merged, production.

- **release-cut** (the default) does the first half of closed-testing below: it cuts `release/X.Y`,
  sets the version, drafts the notes, opens the release PR and runs **Regression**, then stops.
  Nothing is built, uploaded or tagged. Push any fixes to the branch, then run **closed-testing**
  with the same version (or blank) to ship it; it reuses the branch and skips Regression if it
  already passed on the same commit. The dashboard's Cut release button uses this, not the older
  Cut Release workflow. Use one flow per version: Cut Release tags `vX.Y.Z`, and Deploy refuses a
  version whose tag already exists.

- **closed-testing** cuts `release/X.Y` from `main` (leave the version blank for the next minor
  version, or type one like `1.1.1` to patch an existing release branch), sets the iOS
  `MARKETING_VERSION`, drafts the Play "What's new" text with `scripts/release_notes.py`, opens the
  release PR, runs **Regression** on the branch and waits for its report. Only if it passes does it
  build the signed prod bundle with the next free versionCode on Play, check its package, version and
  signing key, upload it to the closed testing track (`alpha`), tag `vX.Y.Z` and write a GitHub
  Release. Merge the release PR into `main` afterwards.
- **production** waits for your approval in the `production` environment, then promotes the build
  that is in closed testing now to production. Nothing is rebuilt, so production gets exactly the
  build your testers had.

If any step fails, the run fails with a titled error, GitHub emails whoever pressed Run and the
dashboard shows the failed run. The steps live in the shared workflow in
[shyakdas.github.io](https://github.com/shyakdas/shyakdas.github.io/blob/main/.github/workflows/android-release.yml),
which also holds the list of people allowed to deploy (`.github/deployers.txt`).

### One-time setup for Deploy

- Secrets: `PLAY_SERVICE_ACCOUNT_JSON` (the Play service account key shared by all apps) and the
  existing `RELEASE_KEYSTORE_BASE64`, `RELEASE_KEYSTORE_PASSWORD`, `RELEASE_KEY_ALIAS`,
  `RELEASE_KEY_PASSWORD`.
- Settings > Environments > New environment `production`, with yourself as required reviewer and
  `main` as the only deployment branch. Deploy refuses to run production without it.
- Settings > Actions > General > Workflow permissions: "Allow GitHub Actions to create and approve
  pull requests", so it can open the release PR.
- The `play-app` topic on the repo, so the dashboard lists it.
- `v1.0.0` on the commit the hand-uploaded 1.0 was built from (`5c9c544`, also `release/1.0`), so
  the first Deploy works out 1.1.0 by itself.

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

## Cut Release (tags only, no upload)

Cut Release is the older flow: it tags a release after Regression but never builds or uploads. Use
Deploy to ship.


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
