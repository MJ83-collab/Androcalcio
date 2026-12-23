L=/opt/gradle-8.14.3/lib; . ./kfiles.sh
bash kc.sh -cp $L/kotlin-stdlib-2.0.21.jar -d out shim/*.kt $F $U Banco.kt 2>&1 | grep -v "^warning\|Picked" | head -${1:-30}
