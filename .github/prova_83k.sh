set -u
mkdir -p prova83k; mostra() { echo "SCHERMATA $1"; base64 -w 4000 "$1"; echo "FINE SCHERMATA"; }
adb install -r "$(ls app/build/outputs/apk/debug/*.apk | head -1)" || exit 1
adb shell wm size 720x1560; adb shell wm density 300; adb logcat -c
adb shell am start -W -n it.androcalcio/.ProvaSchermate; sleep 12
adb exec-out screencap -p > prova83k/a.png; adb shell input tap 600 1500; sleep 8; adb exec-out screencap -p > prova83k/b.png
adb shell input tap 600 1500; sleep 8; adb exec-out screencap -p > prova83k/c.png
for f in a b c; do mostra prova83k/$f.png; done; adb logcat -d -s AndroidRuntime | tail -30
