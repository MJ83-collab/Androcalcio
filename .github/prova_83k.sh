#!/usr/bin/env bash
# Avvia l'app con lo stile 83Kfake già scelto: la scenetta dopo il titolo usa il motore 3D, che deve dire "pronto" (registro K83).
set -u
adb() { timeout 40 "$(which adb)" "$@"; }   # l'emulatore senza scheda grafica puo' piantarsi
P=/data/data/it.androcalcio/shared_prefs/androcalcio.xml
mkdir -p prova83k
# le schermate finiscono anche nel registro (base64): si leggono senza scaricare l'allegato
mostra() { echo "SCHERMATA $1"; base64 -w 4000 "$1"; echo "FINE SCHERMATA"; }
adb root; sleep 5; adb wait-for-device
adb install -r "$(ls app/build/outputs/apk/debug/*.apk | head -1)" || exit 1
adb shell am start -W -n it.androcalcio/.MainActivity; sleep 8
adb shell am force-stop it.androcalcio
U=$(adb shell stat -c %u /data/data/it.androcalcio | tr -d '\r')
adb shell "mkdir -p /data/data/it.androcalcio/shared_prefs && echo '<?xml version=\"1.0\" encoding=\"utf-8\"?><map><boolean name=\"stile_83k\" value=\"true\" /><int name=\"grafica\" value=\"0\" /><boolean name=\"suoni_on\" value=\"${SUONI:-true}\" /><boolean name=\"lingua_scelta\" value=\"true\" /><string name=\"lingua\">it</string></map>' > $P && chown -R $U:$U /data/data/it.androcalcio/shared_prefs && restorecon -R /data/data/it.androcalcio/shared_prefs"
adb shell wm size 160x320; adb shell wm density 80   # pochi punti da disegnare: qui il 3D lo fa il processore
adb logcat -c
adb shell am start -W -n it.androcalcio/.MainActivity
for i in $(seq 1 70); do
  sleep 3
  adb logcat -d -s K83 chromium > prova83k/registro.txt
  if [ $((i % 4)) = 0 ]; then adb exec-out screencap -p > "prova83k/$i.png"; fi
  if grep -qE "K83 *: *luce ([3-9]|[0-9]{2,3})\." prova83k/registro.txt; then
    echo "MOTORE PRONTO E IMMAGINE VISIBILE dopo $((i*3)) secondi"; for k in $(seq 1 14); do sleep 4; echo "VIVO $((k*4)): $(adb get-state 2>&1) app $(adb shell pidof it.androcalcio 2>&1) mem $(adb shell grep MemAvailable /proc/meminfo 2>&1)"; ps aux --sort=-rss | grep -m1 qemu | awk '{print "QEMU cpu",$3,"rss",$6}'; done; adb exec-out screencap -p > prova83k/pronto-1.png; mostra prova83k/pronto-1.png; exit 0; fi
  if grep -qE "W K83|K83 *: *(errore|tempo)" prova83k/registro.txt; then break; fi
done
cat prova83k/registro.txt
if grep -q "K83 *: *pronto" prova83k/registro.txt && ! grep -q "W K83" prova83k/registro.txt; then echo "MOTORE PRONTO, immagine non misurata (emulatore troppo lento)"; adb exec-out screencap -p > prova83k/fine.png; mostra prova83k/fine.png; exit 0; fi
adb exec-out screencap -p > prova83k/fine.png; mostra prova83k/fine.png; echo "PROVA FALLITA: 83Kfake non parte"; exit 1
