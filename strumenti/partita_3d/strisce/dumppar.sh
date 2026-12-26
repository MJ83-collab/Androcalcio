cd /home/claude/banco; . ./kfiles.sh; L=/opt/gradle/lib; CP=out:$L/kotlin-stdlib-2.0.21.jar
[ "$1" = m ] && bash vai.sh
rm -rf dbg/par; bash kc.sh -cp $CP -d dbg/par /home/claude/lav/DumpPartita.kt 2>&1 | grep -A2 error | head -30
for k in v n; do java -cp dbg/par:$CP dump.DumpPartitaKt /home/claude/lav/par_$k.json $k ${2:-40} 2>&1 | grep -v Picked|head -5; done
