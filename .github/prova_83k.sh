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
apri 0; for i in $(seq 1 60); do sleep 3; adb logcat -d -s PROVA | grep -q FINE && break; done
adb logcat -d -s PROVA AndroidRuntime | tail -90
apri 1; sleep 9; foto t0; for i in 1 2 3 4 5 6; do sfoglia; foto t$i; done
apri 2; sleep 7; foto c0; sfoglia; foto c1; sfoglia; foto c2
apri 3; sleep 7; foto a0
apri 4; sleep 7; foto s0; sfoglia; foto s1
apri 5; sleep 7; foto d0; sfoglia; foto d1
apri 7; sleep 7; foto l0; sfoglia; foto l1
adb logcat -d -s AndroidRuntime | tail -40
