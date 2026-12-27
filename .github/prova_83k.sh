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
apri 14; for i in $(seq 1 30); do sleep 3; adb logcat -d -s PROVA | grep -q FINE14 && break; done
apri 20; sleep 14; foto testo; for i in $(seq 1 80); do sleep 3; adb logcat -d -s PROVA | grep -q FINE20 && break; done; foto testo2
adb logcat -d | grep -E "PROVA .*(giornata|FINE20|avviso)|ANR in|FATAL" | tail -30
apri 17; sleep 9; foto giar1; adb logcat -d -s AndroidRuntime | tail -30
