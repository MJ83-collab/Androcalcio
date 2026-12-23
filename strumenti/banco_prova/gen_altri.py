"""Estrae dai sorgenti le parti di disegno senza Compose: mosaico, loghi, cartelloni, dati iniziali."""
import re
B='/home/claude/androcalcio/app/src/main/java/it/androcalcio/'
r=lambda p:open(B+p).read()
s=r('ui/Spalti.kt');open('gen_mosaico.kt','w').write('package it.androcalcio.ui\nimport it.androcalcio.engine.Pubblico.Coreo\nimport kotlin.math.abs\nimport kotlin.math.sin\n'+s[s.index('/** Lettere 3x5'):])
s=r('ui/LogoSponsor.kt');s=re.sub(r'import androidx\.compose\.(foundation|runtime|ui\.Modifier|ui\.unit).*\n','',s);open('gen_logo.kt','w').write(s[:s.index('/** Logo inventato di un marchio')])
s=r('ui/ScenaEsultanza.kt');open('gen_cart.kt','w').write(s[:s.index('/** Oggetti e personaggi')])
s=r('data/SeedData.kt');i=s.index('    suspend fun insertInto');open('gen_seed.kt','w').write(s[:i]+s[s.index('\n    }\n',i)+7:])
