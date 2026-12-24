# Test delle traduzioni (cartella ui): test.sh non li esegue. Prima lanciare tutto.sh.
cd /home/claude/banco; L=/opt/gradle-8.14.3/lib; H=$(find /opt/gradle-8.14.3 -name "hamcrest*.jar" | tr '\n' ':'); J="$L/kotlin-stdlib-2.0.21.jar:$L/junit-4.13.2.jar:$H"
R=/home/claude/androcalcio/app; rm -rf outui
bash kc.sh -Xfriend-paths=out -cp out:$J -d outui $R/src/main/java/it/androcalcio/ui/Traduzioni*.kt $R/src/test/java/it/androcalcio/ui/Traduzioni*Test.kt 2>&1 | grep error | head
[ -d outui ] || { echo "NON COMPILA"; exit 1; }
C=$(cd outui && find . -name "*Test.class" | sed 's#^\./##;s#/#.#g;s#\.class$##' | tr '\n' ' '); cd $R
java -cp /home/claude/banco/outui:/home/claude/banco/out:$J org.junit.runner.JUnitCore $C 2>&1 | grep -E "^OK|^Tests run|^[0-9]+\) |expected|Assertion|Rossi|Neri" | cut -c1-600
