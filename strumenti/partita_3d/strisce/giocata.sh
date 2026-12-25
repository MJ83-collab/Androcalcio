# Azione giocata: bash giocata.sh, poi le strisce s_giocata0.jpg (gol) e s_giocata1.jpg (parata). In /home/claude/lav, dopo vai.sh
cd /home/claude/banco; . ./kfiles.sh; L=$(ls -d /opt/gradle-8* | tail -1)/lib; CP=out:$L/kotlin-stdlib-2.0.21.jar
rm -rf dbg/g; bash kc.sh -cp $CP -d dbg/g /home/claude/lav/Dump.kt /home/claude/lav/DumpGiocata.kt 2>&1 | grep error | head; java -cp dbg/g:$CP dump.DumpGiocataKt /home/claude/lav/giocata.json 2>&1 | grep -v Picked
cd /home/claude/lav; python3 - <<'P'
import json
from strisce import *
D={q['n']:q for q in json.load(open('giocata.json'))};A=App(900,520)
for n,q in D.items():
    d=len(q['s'])/30;striscia(A,q,[.6+(d-.8)*i/15 for i in range(16)],f's_{n}.jpg')
P
