# Releasing MoneyTrack

A release is one click to prepare and one approval to ship. Every release goes through the full
regression suite, and nothing is tagged or sent to Google Play until you approve it.

## What runs

The **Regression** workflow (`.github/workflows/regression.yml`) runs everything the app has:

- ktlint, detekt and Android lint
- all unit tests and the Paparazzi screenshot tests
- the shared voice parser tests on the JVM and in WebAssembly
- every Compose UI test and every Maestro flow on an Android 14 emulator, in English and Hindi

Its last job, **Regression report**, passes only when all of these pass.

It runs on a pull request into `main` or `release/*` that has the `regression` label (and on every
push while the label is on), from Actions > Regression > Run workflow, and when Cut Release starts it.

## Each release

1. **Actions > Cut Release > Run workflow** on `main`, with the version (for example `1.1.0`) and
   the Play track to ship to after approval (`alpha`, the closed testing track, by default).
2. The **prepare** job:
   - makes `release/1.1` from `main` (a patch like `1.1.1` reuses `release/1.1`),
   - sets `MARKETING_VERSION` in `iosApp/project.yml`,
   - drafts the Play "What's new" text in `fastlane/metadata/android/en-US/changelogs/default.txt`
     from the `feat` and `fix` changes merged since the last `v*` tag,
   - opens the release PR into `main` with the full list of changes and the `regression` label,
   - starts **Regression** on the branch.
3. Read the release PR. Edit the Play notes on the branch if you want (they must stay under 500
   characters). Each push to the branch runs Regression again.
4. When Regression is green, open the Cut Release run and **approve the ship job**
   ("Review deployments" > `release` > Approve). It checks that Regression passed on the branch's
   latest commit, tags that commit `v1.1.0` and starts **Play Release** for the tag. If Regression
   has not passed yet, the job fails without tagging; re-run it once Regression is green.
5. **Play Release** builds the signed prod bundle (`:app:bundleProdRelease`) with versionName
   `1.1.0` and versionCode 100 + its run number, checks the package, version and signing key, and
   uploads it with the Play notes and the R8 mapping file to the chosen track.
6. Promote the build to production in Play Console when you are happy, and merge the release PR
   into `main` so `main` has the notes and the iOS version. The release branch is kept for patches.

Fixes for a release go on `release/1.1` (a PR into that branch, or cherry-picks), then cut the
patch version (`1.1.1`) the same way.

Play Release can also be run by hand from Actions > Play Release (track `alpha` or `internal`,
status `completed` or `draft`), and pushing a `v*` tag yourself starts it for the `alpha` track.

## Releases so far

- **1.0.0** (versionCode 1): built by the signed Play bundle workflow from `5c9c544` and uploaded to
  closed testing by hand. `release/1.0` and the `v1.0.0` tag point at that commit.

## One-time setup

1. **Settings > Environments > New environment** named `release`:
   - **Required reviewers:** add yourself. Leave "Prevent self-review" off, since you are the only
     reviewer.
   - **Deployment branches and tags:** Selected branches, add `main` (the workflow runs from main).
2. **Settings > Actions > General > Workflow permissions:** tick "Allow GitHub Actions to create and
   approve pull requests", so the workflow can open the release PR.
3. **Settings > Rules > Rulesets:** a branch ruleset for `main` and `release/*` that restricts
   deletions and blocks force pushes. The repo deletes merged branches automatically, and this keeps
   `release/*` alive after its release PR is merged.
4. Secrets: `RELEASE_KEYSTORE_BASE64`, `RELEASE_KEYSTORE_PASSWORD`, `RELEASE_KEY_ALIAS`,
   `RELEASE_KEY_PASSWORD` (already used by the signed bundle builds) and `PLAY_SERVICE_ACCOUNT_JSON`:
   - In Google Cloud (any project), enable the **Google Play Android Developer API**, create a
     service account and download a JSON key for it.
   - In Play Console > **Users and permissions**, invite the service account's email, give it
     access to MoneyTrack only, with **Release to testing tracks** (and nothing for production).
   - Add the whole JSON file as the repository secret `PLAY_SERVICE_ACCOUNT_JSON`.

## Good to know

- The release PR is opened by GitHub Actions, so the usual PR checks do not start on it by
  themselves; push a commit to the branch, or close and reopen the PR, if `main` requires them.
- The tag is made by the workflow's own token, which does not start workflows on its own, so the
  ship job starts Play Release for the tag directly.
- If a tag ruleset covers `v*` tags, allow GitHub Actions to create them.
- If Play turns the upload away with "Only releases with status draft may be created on draft
  app", the hand-uploaded 1.0 has not finished Google's review yet. Run Play Release with status
  `draft` until it has.
