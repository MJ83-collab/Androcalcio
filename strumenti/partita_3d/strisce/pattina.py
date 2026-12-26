"""Quanto pattinano i giocatori in un'azione simulata intera: python3 pattina.py file.json ... (scivolamento del punto della suola che tocca, m/s)"""
import sys,json;sys.path.insert(0,'/home/claude/androcalcio/strumenti/partita_3d')
import prova_app as P
JS="""(L)=>{const s=K83.s;let t=1000,pr=null;performance.now=()=>window._t;const R={};let n=0;
 for(const a of L){window._t=t;s.stato(a);s.dts=1;t+=16.667;window._t=t;s.passo(1/60);n++;
  const q=s.g.slice(0,22).map(e=>[0,1].map(l=>{const o=e.o,r=(15+l)*12;return[-.05,.05,.16].map(z=>[0,4,8].map(k=>o[r+k]*(l?-.105:.105)+o[r+k+2]*z+o[r+k+3]))}));
  if(pr&&n>60)q.forEach((f,i)=>{const e=s.g[i],v=e.v,b=(v<.15?'0 fermo':v<.9?'1 <0,9':v<2.4?'2 cammina':v<4.6?'3 corsetta':'4 corre')+' '+(['guardia','addosso','controllo','passa'].includes(e.nome)?e.nome:'');const S=R[b]||(R[b]=[]);let m=null;
   for(let l=0;l<2;l++){let j=0;for(let k=1;k<3;k++)if(f[l][k][1]<f[l][j][1])j=k;const c=f[l][j],d=pr[i][l][j];if(c[1]<.02&&d[1]<.02)m=Math.max(m||0,Math.hypot(c[0]-d[0],c[2]-d[2])*60)}S.push(m)});pr=q}
 return R}"""
A=P.App(300,200);A.prepara(P.squadre())
for f in sys.argv[1:]:
    A.p.evaluate('K83.s.g.forEach(e=>{e.x=undefined;e.m=-1})');r=A.p.evaluate(JS,json.load(open(f)));print(f);T=[]
    for k in sorted(r):
        q=sorted(x for x in r[k] if x is not None);T+=q
        if len(q)>20:print(f'  {k:22s} {len(r[k]):6d} fot. media {sum(q)/len(q):.2f}  95% {q[int(len(q)*.95)]:.2f}  oltre 0,5 m/s: {100*sum(x>.5 for x in q)/len(q):.0f}%  in aria {100*(1-len(q)/len(r[k])):.0f}%')
    print(f'  TUTTI media {sum(T)/len(T):.3f}  oltre 0,5 m/s {100*sum(x>.5 for x in T)/len(T):.1f}%')
