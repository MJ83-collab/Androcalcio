cd /home/claude/banco; . ./kfiles.sh; L=$(ls -d /opt/gradle-8* | tail -1)/lib; CP=out:$L/kotlin-stdlib-2.0.21.jar
[ "$1" = "m" ] && bash vai.sh
rm -rf dbg/dfx; bash kc.sh -cp $CP -d dbg/dfx /tmp/DumpA.kt /home/claude/lav/DumpFx.kt 2>&1 | grep error | head; java -cp dbg/dfx:$CP dump.DumpFxKt /home/claude/lav/fx.json 2>&1 | grep -v Picked
