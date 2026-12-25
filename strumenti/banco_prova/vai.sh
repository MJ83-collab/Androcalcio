L=$(ls -d /opt/gradle-8* | tail -1)/lib; . ./kfiles.sh
bash kc.sh -cp $L/$(cd $L; ls kotlin-stdlib-2* | head -1) -d out shim/*.kt $F $U Banco.kt 2>&1 | grep -v "^warning\|Picked" | head -${1:-30}
