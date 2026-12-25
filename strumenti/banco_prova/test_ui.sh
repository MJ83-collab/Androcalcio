# Test delle traduzioni (cartella ui): test.sh non li esegue. Prima lanciare tutto.sh.
cd /home/claude/banco; L=$(ls -d /opt/gradle-8* | tail -1)/lib; H=$(find $(ls -d /opt/gradle-8* | tail -1) -name "hamcrest*.jar" | tr '\n' ':'); J="$L/$(cd $L; ls kotlin-stdlib-2* | head -1):$(find ${L%/lib} -name "junit-4*.jar" | head -1):$H"
R=/home/claude/androcalcio/app; rm -rf outui
bash kc.sh -Xfriend-paths=out -cp out:$J -d outui $R/src/main/java/it/androcalcio/ui/Traduzioni*.kt $R/src/test/java/it/androcalcio/ui/Traduzioni*Test.kt 2>&1 | grep error | head
[ -d outui ] || { echo "NON COMPILA"; exit 1; }
C=$(cd outui && find . -name "*Test.class" | sed 's#^\./##;s#/#.#g;s#\.class$##' | tr '\n' ' '); cd $R
java -cp /home/claude/banco/outui:/home/claude/banco/out:$J org.junit.runner.JUnitCore $C 2>&1 | grep -E "^OK|^Tests run|^[0-9]+\) |expected|Assertion|Rossi|Neri" | cut -c1-600
