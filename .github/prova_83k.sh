set -u
mkdir -p prova83k; mostra() { echo "SCHERMATA $1"; base64 -w 4000 "$1"; echo "FINE SCHERMATA"; }
foto() { adb exec-out screencap -p > prova83k/$1.png; python3 -c "
import sys
try:
 from PIL import Image
except Exception:
 import subprocess;subprocess.run([sys.executable,'-m','pip','install','-q','--break-system-packages','pillow']);from PIL import Image
Image.open('prova83k/$1.png').convert('RGB').save('prova83k/$1.jpg',quality=80)"; mostra prova83k/$1.jpg; }
adb install -r "$(ls app/build/outputs/apk/debug/*.apk | head -1)" || exit 1
adb shell wm size 864x1890; adb shell wm density 352; adb logcat -c
adb shell settings put system accelerometer_rotation 0; adb shell settings put system user_rotation 1
apri() { adb shell am force-stop it.androcalcio; adb shell am start -W -n it.androcalcio/.ProvaSchermate --ei n $1 --ez k83 ${2:-false}; }
apri 0; sleep 14; foto formazioni; adb shell input tap 1790 40; sleep 4; foto campo
apri 1; sleep 5; foto stelle; sleep 5; foto allenatore
apri 3; sleep 9; foto partita
apri 5; sleep 12; foto infortunio
apri 2; sleep 25; foto app
adb shell settings put system user_rotation 0; apri 1; sleep 5; foto stelle_v; sleep 5; foto allenatore_v
apri 5; sleep 12; foto infortunio_v
adb logcat -d -s AndroidRuntime | tail -40
