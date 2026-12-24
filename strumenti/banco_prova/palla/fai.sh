# Fa girare il codice vero della palla (PallonePista in Manga.kt) con 22 giocatori: blocchi, scatti, tempi. Prima lanciare tutto.sh.
cp -r "$(cd "$(dirname "$0")" && pwd)" /home/claude/banco/; cd /home/claude/banco; mkdir -p dbg; L=/opt/gradle-8.14.3/lib; CP=out:$L/kotlin-stdlib-2.0.21.jar:$L/kotlinx-coroutines-core-jvm-1.6.4.jar
python3 - <<'P'
s=open('/home/claude/androcalcio/app/src/main/java/it/androcalcio/ui/Manga.kt').read()
i=s.index('/** Lavoro 100: corsetta di rientro');j=s.index('private typealias TG')
open('/home/claude/banco/dbg/Pista.kt','w').write('package it.androcalcio.ui\nimport androidx.compose.runtime.*\nimport androidx.compose.ui.geometry.Offset\nimport androidx.compose.ui.graphics.Color\nimport it.androcalcio.engine.*\nimport kotlin.math.*\nprivate typealias TG = it.androcalcio.engine.TipoGol.Tipo\n'+s[i:j])
P
rm -rf dbg/out2; bash kc.sh -cp $CP -d dbg/out2 palla/Rt.kt dbg/Pista.kt palla/Prova.kt 2>&1 | grep 'error' | cut -c1-240 | head -20; java -cp dbg/out2:$CP it.androcalcio.ui.ProvaKt 2>&1 | grep -v Picked | tail -40
