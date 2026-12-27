L=$(ls -d /opt/gradle-8* | tail -1)/lib; T=/home/claude/androcalcio/app/src/test/java/it/androcalcio
H=$(find $(ls -d /opt/gradle-8* | tail -1) -name "hamcrest*.jar" | tr '\n' ':'); J="$L/$(cd $L; ls kotlin-stdlib-2* | head -1):$(find ${L%/lib} -name "junit-4*.jar" | head -1):$L/$(cd $L; ls kotlinx-coroutines-core-jvm* | head -1):$H"
rm -rf outt; bash kc.sh -Xfriend-paths=out -cp out:$J -d outt $T/engine/*.kt 2>&1 | grep "error" | head -8
C=$(cd outt && find . -name "*Test.class" | sed 's#^\./##;s#/#.#g;s#\.class$##' | tr '\n' ' ')
cd /home/claude/androcalcio/app; java -Xmx3g -cp /home/claude/banco/outt:/home/claude/banco/out:$J org.junit.runner.JUnitCore $C 2>&1 | grep -v Picked | grep -E "^OK|^Tests run|^[0-9]+\) |AssertionError|^java.lang|expected|LUNGA|icone a 22|gemme prima|vivai " | head -40
