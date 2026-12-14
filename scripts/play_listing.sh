#!/usr/bin/env bash
# Copyright (c) 2026 shyakdas
#
# Puts the store listing in store-listing/ on Google Play: short description, full description,
# phone screenshots and feature graphic for the app's default language. The app name is left as it is.
#
#   PLAY_SERVICE_ACCOUNT_JSON='{...}' scripts/play_listing.sh <package-name> <apply: true|false>
#
# With apply=false it only prints the listing that is on Play now and what would change.
set -euo pipefail

PKG="$1"
APPLY="${2:-false}"
DIR="store-listing"
API="https://androidpublisher.googleapis.com/androidpublisher/v3/applications/$PKG"
UPLOAD="https://androidpublisher.googleapis.com/upload/androidpublisher/v3/applications/$PKG"

b64url() { openssl base64 -A | tr '+/' '-_' | tr -d '='; }

# Service account sign-in (OAuth 2.0 JWT bearer).
KEY_FILE="$(mktemp)"
trap 'rm -f "$KEY_FILE"' EXIT
jq -r '.private_key' <<<"$PLAY_SERVICE_ACCOUNT_JSON" >"$KEY_FILE"
EMAIL="$(jq -r '.client_email' <<<"$PLAY_SERVICE_ACCOUNT_JSON")"
NOW="$(date +%s)"
HEADER="$(printf '{"alg":"RS256","typ":"JWT"}' | b64url)"
CLAIMS="$(jq -cn --arg iss "$EMAIL" --argjson iat "$NOW" '{iss:$iss,
  scope:"https://www.googleapis.com/auth/androidpublisher",
  aud:"https://oauth2.googleapis.com/token", iat:$iat, exp:($iat + 1800)}' | b64url)"
SIG="$(printf '%s.%s' "$HEADER" "$CLAIMS" | openssl dgst -sha256 -sign "$KEY_FILE" | b64url)"
TOKEN="$(curl -sSf https://oauth2.googleapis.com/token \
  --data-urlencode grant_type=urn:ietf:params:oauth:grant-type:jwt-bearer \
  --data-urlencode "assertion=$HEADER.$CLAIMS.$SIG" | jq -r '.access_token')"
echo "::add-mask::$TOKEN"

call() { # method url [curl args...]; prints the body, fails with the body on an HTTP error
  local method="$1" url="$2"; shift 2
  local out code
  out="$(mktemp)"
  code="$(curl -sS -o "$out" -w '%{http_code}' -X "$method" -H "Authorization: Bearer $TOKEN" "$@" "$url")"
  if [[ "$code" -ge 300 ]]; then
    echo "::error::$method ${url#https://androidpublisher.googleapis.com} failed with HTTP $code" >&2
    cat "$out" >&2
    rm -f "$out"
    return 1
  fi
  cat "$out"; rm -f "$out"
}

EDIT="$(call POST "$API/edits" -H 'Content-Type: application/json' -d '{}' | jq -r '.id')"
LANG_CODE="$(call GET "$API/edits/$EDIT/details" | jq -r '.defaultLanguage')"
echo "Default listing language: $LANG_CODE"
echo "Listings on Play now: $(call GET "$API/edits/$EDIT/listings" | jq -r '[.listings[].language] | join(", ")')"

CURRENT="$(call GET "$API/edits/$EDIT/listings/$LANG_CODE")"
SHORT="$(cat "$DIR/short_description.txt")"
FULL="$(cat "$DIR/full_description.txt")"
{
  echo "## Play listing ($LANG_CODE)"
  echo "**App name (kept):** $(jq -r '.title' <<<"$CURRENT")"
  echo
  echo "**Short description now:** $(jq -r '.shortDescription' <<<"$CURRENT")"
  echo
  echo "**Short description new:** $SHORT"
  echo
  echo "**Screenshots now:** $(call GET "$API/edits/$EDIT/listings/$LANG_CODE/phoneScreenshots" | jq '.images | length') phone screenshots"
  echo "**Screenshots new:** $(ls "$DIR"/screenshots/*.png | wc -l) phone screenshots and a new feature graphic"
} | tee -a "${GITHUB_STEP_SUMMARY:-/dev/null}"

if [[ "$APPLY" != "true" ]]; then
  call DELETE "$API/edits/$EDIT" >/dev/null
  echo "Nothing was changed on Play (apply was false)."
  exit 0
fi

call PATCH "$API/edits/$EDIT/listings/$LANG_CODE" -H 'Content-Type: application/json' \
  -d "$(jq -n --arg s "$SHORT" --arg f "$FULL" '{shortDescription:$s, fullDescription:$f}')" >/dev/null

call DELETE "$API/edits/$EDIT/listings/$LANG_CODE/phoneScreenshots" >/dev/null
for img in "$DIR"/screenshots/*.png; do
  call POST "$UPLOAD/edits/$EDIT/listings/$LANG_CODE/phoneScreenshots?uploadType=media" \
    -H 'Content-Type: image/png' --data-binary "@$img" >/dev/null
  echo "Uploaded $(basename "$img")"
done
call DELETE "$API/edits/$EDIT/listings/$LANG_CODE/featureGraphic" >/dev/null
call POST "$UPLOAD/edits/$EDIT/listings/$LANG_CODE/featureGraphic?uploadType=media" \
  -H 'Content-Type: image/png' --data-binary "@$DIR/feature-graphic-1024x500.png" >/dev/null
echo "Uploaded the feature graphic"

call POST "$API/edits/$EDIT:validate" >/dev/null
if ! call POST "$API/edits/$EDIT:commit" >/dev/null 2>"$RUNNER_TEMP/commit.err"; then
  if grep -q changesNotSentForReview "$RUNNER_TEMP/commit.err"; then
    call POST "$API/edits/$EDIT:commit?changesNotSentForReview=true" >/dev/null
    echo "Saved on Play. Press Send for review in Play Console (Publishing overview) to publish it." \
      | tee -a "${GITHUB_STEP_SUMMARY:-/dev/null}"
    exit 0
  fi
  cat "$RUNNER_TEMP/commit.err" >&2
  exit 1
fi
echo "Saved on Play and sent for review." | tee -a "${GITHUB_STEP_SUMMARY:-/dev/null}"
