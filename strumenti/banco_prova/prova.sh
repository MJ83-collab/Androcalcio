L=$(ls -d /opt/gradle-8* | tail -1)/lib; for m in "$@"; do java -cp out:$L/$(cd $L; ls kotlin-stdlib-2* | head -1) BancoKt $m 2>&1 | grep -v Picked | head -8; done
