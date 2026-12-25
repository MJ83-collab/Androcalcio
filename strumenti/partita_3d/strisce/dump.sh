cd /home/claude/banco; . ./kfiles.sh; L=$(ls -d /opt/gradle-8* | tail -1)/lib; CP=out:$L/kotlin-stdlib-2.0.21.jar
[ "$1" = "m" ] && bash vai.sh
rm -rf dbg/dmp; bash kc.sh -cp $CP -d dbg/dmp /home/claude/lav/Dump.kt 2>&1 | grep error | head; java -cp dbg/dmp:$CP dump.DumpKt /home/claude/lav/dump.json 2>&1 | grep -v Picked
