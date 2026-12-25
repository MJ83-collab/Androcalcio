L=$(ls -d /opt/gradle-8* | tail -1)/lib
CP=$(ls $L/kotlin-compiler-embeddable* $L/kotlin-stdlib-2* $L/kotlin-script-runtime* $L/kotlin-reflect* $L/kotlin-daemon* $L/kotlinx-coroutines-core* $L/trove4j* $L/annotations-24* | tr '\n' ':')
java -Xmx3g -cp $CP org.jetbrains.kotlin.cli.jvm.K2JVMCompiler -no-stdlib -no-reflect -nowarn "$@"
