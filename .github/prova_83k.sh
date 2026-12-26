set -u
mkdir -p prova83k; mostra() { echo "SCHERMATA $1"; base64 -w 4000 "$1"; echo "FINE SCHERMATA"; }
foto() { adb exec-out screencap -p > prova83k/$1.png; python3 -c "
import sys
try:
 from PIL import Image
except Exception:
 import subprocess;subprocess.run([sys.executable,'-m','pip','install','-q','--break-system-packages','pillow']);from PIL import Image
Image.open('prova83k/$1.png').convert('RGB').resize((540,1181)).save('prova83k/$1.jpg',quality=80)"; mostra prova83k/$1.jpg; }
adb install -r "$(ls app/build/outputs/apk/debug/*.apk | head -1)" || exit 1
adb shell wm size 864x1890; adb shell wm density 352; adb logcat -c
apri() { adb shell am force-stop it.androcalcio; adb shell am start -W -n it.androcalcio/.ProvaSchermate --ei n $1; }
sfoglia() { adb shell input swipe 700 1300 120 1300 180; sleep 2; }
python3 -c "import PIL" || python3 -m pip install -q --break-system-packages pillow
apri 0; for i in $(seq 1 60); do sleep 3; adb logcat -d -s PROVA | grep -q FINE && break; done
adb logcat -d -s PROVA AndroidRuntime | tail -8
apri 15; sleep 14; for i in 1 2 3 4 5 6 7; do adb shell input tap 717 127; sleep 2; done; adb shell input tap 324 1268; sleep 7; for i in 1 2; do for p in "432 1315" "324 1315" "432 1268"; do adb shell input tap $p; sleep 2; done; done; for i in 0 1 2 3 4 5 6 7 8 9 10 11 12 13 14 15 16 17 18 19 20 21 22 23; do foto p$i; sleep 3; done
adb logcat -d -s AndroidRuntime | tail -40
