set -u
mkdir -p prova83k; mostra() { echo "SCHERMATA $1"; base64 -w 4000 "$1"; echo "FINE SCHERMATA"; }
adb install -r "$(ls app/build/outputs/apk/debug/*.apk | head -1)" || exit 1
adb shell wm size 800x1700; adb shell wm density 300; adb logcat -c
apri() { adb shell am force-stop it.androcalcio; adb shell am start -W -n it.androcalcio/.ProvaSchermate --ei v $1; sleep 10; }
foto() { adb exec-out screencap -p > prova83k/$1.png; }
apri 0; foto domanda
apri 1; adb shell input swipe 400 1300 400 950 600; sleep 3; foto campo; adb shell input swipe 400 1400 400 300 600; sleep 3; foto elenco
apri 2; foto lavagna
apri 3; adb shell input swipe 400 1300 400 950 600; sleep 3; foto gegen
for f in domanda campo elenco lavagna gegen; do mostra prova83k/$f.png; done; adb logcat -d -s AndroidRuntime | tail -30
