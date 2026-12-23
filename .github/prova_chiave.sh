#!/usr/bin/env bash
# Simula il telefono: app con la vecchia chiave -> aggiornamento con la nuova -> i dati devono restare.
set -u
NUOVA=app/build/outputs/apk/release/app-release.apk
M=/data/data/it.androcalcio/files/prova_trasloco
errore() { echo "PROVA FALLITA: $1"; exit 1; }
adb root; sleep 5; adb wait-for-device
adb install prova/vecchia.apk || errore "installazione vecchia"
adb shell am start -W -n it.androcalcio/.MainActivity; sleep 15
adb shell "mkdir -p /data/data/it.androcalcio/files && echo carriera > $M"
adb shell am force-stop it.androcalcio
adb install -r "$NUOVA" || errore "aggiornamento con la nuova chiave rifiutato"
adb shell cat $M | grep -q carriera || errore "dati persi"
adb logcat -c
adb shell am start -W -n it.androcalcio/.MainActivity; sleep 15
adb shell pidof it.androcalcio || errore "l'app non parte dopo l'aggiornamento"
if adb install -r prova/vecchia.apk; then errore "la vecchia chiave puo' ancora aggiornare"; fi
echo "PROVA SUPERATA: dati conservati, vecchia chiave rifiutata."
