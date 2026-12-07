#!/usr/bin/env bash
# One-time setup for BetterKeyNav release signing.
#
# Creates the release keystore OUTSIDE the repo (or reuses an existing one), stores the four
# ANDROID_* secrets that .github/workflows/release.yml needs, and prints the certificate's
# SHA-256 fingerprint for the README.
#
# Run it yourself in a terminal (it prompts for the password):
#   scripts/setup-release-signing.sh [keystore-path]
#
# Back up the keystore file AND its password offline (e.g. a password manager). If either is lost,
# no future APK can update an installed copy of the app.
set -euo pipefail

REPO="${REPO:-dpad-warrior/better-keynav}"
KEYSTORE="${1:-$HOME/keys/betterkeynav-release.p12}"
ALIAS="betterkeynav"

for tool in keytool gh base64; do
  command -v "$tool" >/dev/null || { echo "error: $tool not found on PATH" >&2; exit 1; }
done
gh auth status >/dev/null 2>&1 || { echo "error: run 'gh auth login' first" >&2; exit 1; }

case "$(realpath -m "$KEYSTORE")" in
  "$(git rev-parse --show-toplevel 2>/dev/null || echo /nonexistent)"/*)
    echo "error: keep the keystore outside the repo" >&2; exit 1 ;;
esac

read -rsp "Keystore password (6+ chars; used for both store and key): " KS_PASS; echo
if [ ! -f "$KEYSTORE" ]; then
  read -rsp "Repeat password: " KS_PASS2; echo
  [ "$KS_PASS" = "$KS_PASS2" ] || { echo "error: passwords differ" >&2; exit 1; }
  unset KS_PASS2
fi
[ ${#KS_PASS} -ge 6 ] || { echo "error: password must be at least 6 characters" >&2; exit 1; }
export KS_PASS

if [ -f "$KEYSTORE" ]; then
  echo "Reusing existing keystore $KEYSTORE"
else
  mkdir -p -m 700 "$(dirname "$KEYSTORE")"
  keytool -genkeypair -v \
    -keystore "$KEYSTORE" -storetype PKCS12 \
    -alias "$ALIAS" -keyalg RSA -keysize 4096 -validity 10950 \
    -dname "CN=BetterKeyNav" \
    -storepass:env KS_PASS -keypass:env KS_PASS
  chmod 600 "$KEYSTORE"
fi

# Fails here (before touching any secrets) if the password is wrong for an existing keystore.
LISTING="$(keytool -list -v -keystore "$KEYSTORE" -storepass:env KS_PASS -alias "$ALIAS" 2>&1)" \
  || { echo "error: can't open $KEYSTORE with that password/alias: ${LISTING%%$'\n'*}" >&2; exit 1; }
FINGERPRINT="$(sed -n 's/^[[:space:]]*SHA256:[[:space:]]*//p' <<<"$LISTING")"
[ -n "$FINGERPRINT" ] || { echo "error: could not read the certificate fingerprint" >&2; exit 1; }

# Values go to gh on stdin, never as command-line arguments.
base64 -w0 "$KEYSTORE" | gh secret set ANDROID_KEYSTORE_BASE64 --repo "$REPO"
printf '%s' "$KS_PASS" | gh secret set ANDROID_KEYSTORE_PASSWORD --repo "$REPO"
printf '%s' "$KS_PASS" | gh secret set ANDROID_KEY_PASSWORD --repo "$REPO"
printf '%s' "$ALIAS" | gh secret set ANDROID_KEY_ALIAS --repo "$REPO"
unset KS_PASS

# The fingerprint is public (it's in every APK); saved so it can go in the README.
echo "$FINGERPRINT" > "$KEYSTORE.sha256"

cat <<EOF

Done. Secrets set on $REPO.
Signing certificate SHA-256 (also saved to $KEYSTORE.sha256):
  $FINGERPRINT

NOW back up $KEYSTORE and its password offline (e.g. in your password manager).
Losing either means no future release can update the installed app.
EOF
