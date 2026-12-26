cd /home/claude/banco; . ./kfiles.sh; L=/opt/gradle/lib; CP=out:$L/kotlin-stdlib-2.0.21.jar
rm -rf dbg/p; bash kc.sh -cp $CP -d dbg/p /home/claude/lav/Dump.kt /home/claude/lav/DumpPre.kt 2>&1 | grep error | head; java -cp dbg/p:$CP dump.DumpPre /home/claude/lav/pre.json 2>&1 | grep -v Picked
