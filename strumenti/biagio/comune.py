"""Scrive lo shader comune di Biagio (FS_C e VS_C) dai ritocchi elencati in pagina.py. python3 comune.py motore_originale.js uscita_motore.js"""
import sys
s=open('pagina.py').read();i=s.index('for a,bb in [');j=s.index(']:\n',i)+3;src=open(sys.argv[1]).read();f=src[src.index('const FS_C='):src.index('const VS_O=')]
for a,bb in eval(s[i+len('for a,bb in '):j-2]):
    assert f.count(a)==1,(f.count(a),a);f=f.replace(a,bb)
v="const VS_C=VS_G.replace('uGu*.019-vec3(0.,uGu*uGu*.006,0.)','uGu*(.019+.012*smoothstep(.665,.74,p.y)*step(.12,p.z)-.006*smoothstep(.36,.42,p.z))-vec3(0.,uGu*uGu*(.006+.008*smoothstep(.10,.15,abs(p.x))*step(.12,p.z)),0.)');   // pelo di Biagio: ciuffo lungo in testa, corto sul muso, orecchie che pendono\n"
o=src[:src.index('const FS_C=')]+f+v+src[src.index('const VS_O='):];assert o.count('c:this.prog(VS_G,FS_C)')==1
open(sys.argv[2],'w').write(o.replace('c:this.prog(VS_G,FS_C)','c:this.prog(VS_C,FS_C)'));open('shader_comune.js','w').write(f+v)
