L=/opt/gradle-8.14.3/lib; T=/home/claude/androcalcio/app/src/test/java/it/androcalcio
H=$(find /opt/gradle-8.14.3 -name "hamcrest*.jar" | tr '\n' ':'); J="$L/kotlin-stdlib-2.0.21.jar:$L/junit-4.13.2.jar:$L/kotlinx-coroutines-core-jvm-1.6.4.jar:$H"
rm -rf outt; bash kc.sh -Xfriend-paths=out -cp out:$J -d outt $T/engine/*.kt 2>&1 | grep "error" | head -8
C=$(cd outt && find . -name "*Test.class" | sed 's#^\./##;s#/#.#g;s#\.class$##' | tr '\n' ' ')
cd /home/claude/androcalcio/app; java -Xmx3g -cp /home/claude/banco/outt:/home/claude/banco/out:$J org.junit.runner.JUnitCore $C 2>&1 | grep -v Picked | grep -E "^OK|^Tests run|^[0-9]+\) |AssertionError|^java.lang|expected" | head -20
