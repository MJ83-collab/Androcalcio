L=/opt/gradle-8.14.3/lib; for m in "$@"; do java -cp out:$L/kotlin-stdlib-2.0.21.jar BancoKt $m 2>&1 | grep -v Picked | head -8; done
