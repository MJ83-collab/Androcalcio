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
apri 10; sleep 7; foto f0; for i in 1 2 3 4 5; do sfoglia; foto f$i; done
apri 11; sleep 7; foto o0; for i in 1 2 3 4 5; do sfoglia; foto o$i; done
apri 12; sleep 7; foto e0; for i in 1 2 3; do sfoglia; foto e$i; done
apri 13; sleep 7; foto g0; adb shell input tap 400 1100; sleep 3; foto g1; sfoglia; foto g2
apri 2; sleep 8; sfoglia; foto w1; adb shell input swipe 400 1500 400 700 300; sleep 2; foto w2
apri 15; sleep 16; for i in 0 1 2 3 4 5 6 7 8 9; do foto p$i; sleep 5; done
adb logcat -d -s PROVA | tail -3
adb logcat -d -s AndroidRuntime | tail -40
