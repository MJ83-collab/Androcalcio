#!/usr/bin/env bash
# Firma la APK release. Senza argomenti: rotazione (vecchia -> nuova chiave).
# Con "vecchia": solo vecchia chiave, serve alla prova di aggiornamento.
set -euo pipefail
for v in VECCHIA_CHIAVE_BASE64 VECCHIA_CHIAVE_PASSWORD NUOVA_CHIAVE_BASE64 NUOVA_CHIAVE_PASSWORD; do
  [ -n "${!v:-}" ] || { echo "Manca il Secret $v"; exit 1; }
done
export VP="$(printf %s "$VECCHIA_CHIAVE_PASSWORD" | tr -d '\r\n')"
export NP="$(printf %s "$NUOVA_CHIAVE_PASSWORD" | tr -d '\r\n')"
T="$(mktemp -d)"
trap 'rm -rf "$T"' EXIT
printf %s "$VECCHIA_CHIAVE_BASE64" | tr -d ' \r\n' | base64 -d > "$T/vecchia"
printf %s "$NUOVA_CHIAVE_BASE64" | tr -d ' \r\n' | base64 -d > "$T/nuova"
AS="$(ls "$ANDROID_HOME"/build-tools/*/apksigner | sort -V | tail -1)"
DIR=app/build/outputs/apk/release
IN="$DIR/app-release-unsigned.apk"
VECCHIA=(--ks "$T/vecchia" --ks-key-alias androcalcio --ks-pass env:VP --key-pass env:VP)
NUOVA=(--ks "$T/nuova" --ks-key-alias androcalcio2 --ks-pass env:NP --key-pass env:NP)
if [ "${1:-}" = "vecchia" ]; then
  mkdir -p prova
  "$AS" sign "${VECCHIA[@]}" --out prova/vecchia.apk "$IN"
  exit 0
fi
"$AS" rotate --out "$T/lineage" --old-signer "${VECCHIA[@]}" --new-signer "${NUOVA[@]}"
"$AS" sign --lineage "$T/lineage" --rotation-min-sdk-version 28 \
  "${VECCHIA[@]}" --next-signer "${NUOVA[@]}" --out "$DIR/app-release.apk" "$IN"
"$AS" verify --print-certs "$DIR/app-release.apk"
rm -f "$IN" "$DIR"/*.idsig
