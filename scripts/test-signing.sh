#!/bin/sh
set -eu
cd "$(dirname "$0")/.."

folder="$HOME/.steppy"
key="$folder/steppy-test.jks"

if [ -e "$key" ]; then
    echo "A test key already exists at $key. Nothing was changed."
    exit 1
fi

if ! gh auth status > /dev/null 2>&1; then
    echo "Sign in to GitHub first: gh auth login"
    exit 1
fi

studio="/Applications/Android Studio.app/Contents/jbr/Contents/Home"
[ -n "${JAVA_HOME:-}" ] || JAVA_HOME="$studio"

mkdir -p "$folder"
chmod 700 "$folder"
STEPPY_KEYSTORE_PASSWORD=$(openssl rand -hex 24)
export STEPPY_KEYSTORE_PASSWORD

"$JAVA_HOME/bin/keytool" -genkeypair \
    -keystore "$key" -storetype PKCS12 -storepass:env STEPPY_KEYSTORE_PASSWORD \
    -alias steppy -keyalg RSA -keysize 4096 -validity 10000 \
    -dname "CN=MH TOUFIK, OU=Test, O=Steppy Fundamental"
chmod 600 "$key"

security add-generic-password -U -a steppy -s "Steppy test signing" -w "$STEPPY_KEYSTORE_PASSWORD"
base64 < "$key" | tr -d '\n' | gh secret set STEPPY_KEYSTORE
printf '%s' "$STEPPY_KEYSTORE_PASSWORD" | gh secret set STEPPY_KEYSTORE_PASSWORD

echo "Done. The key is in $key and its password is in your Keychain as \"Steppy test signing\"."
echo "Back up both. Updates only install over apps signed with the same key."
