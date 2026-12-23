
import re
B='/home/claude/androcalcio/app/src/main/java/it/androcalcio/ui/'
s=open(B+'components/Pitch3D.kt').read()
imp='\n'.join(l for l in s.split('\n') if re.match(r'import (androidx.compose.ui.(geometry|graphics)|it.androcalcio.(engine|ui.cart)|kotlin.math)',l) and not l.endswith('.Shadow'))
def fun(name):
    m=re.search(r'\n(private |internal )?(inline )?fun DrawScope\.%s\('%name,s);i=m.start()
    e=s.find('\n}\n',i);v=s.find('\n\n',i);hdr=s[i:s.index('\n',i+1)]
    return s[i:v] if hdr.rstrip().endswith('=') else s[i:e+3]
names=[n for n in re.findall(r'\n(?:private |internal )?fun DrawScope\.(\w+)\(',s) if n!='radar']
top='\n'.join(re.findall(r'^(?:private |internal )?(?:const )?val [A-Z]\w+\s*=.*?(?=\n(?:/\*\*|private|internal|val|const|@|\n|fun|data|typealias))',s,re.S|re.M))
om=s[s.index('/** Un omino del falso 3D'):s.index('/**\n * Dati delle scritte')]
open('gen_pitch.kt','w').write('package it.androcalcio.ui.components\n'+imp+'\n'+om+'\nprivate typealias Proietta = (Float, Float, Float) -> Offset\n'+top+'\n'+''.join(fun(n).replace('\nprivate fun','\ninternal fun') for n in names))
