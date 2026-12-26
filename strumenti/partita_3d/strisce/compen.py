"""Quanto i corpi si attraversano (cm) nelle scene vere: python3 compen.py dump.json; confronta con git stash"""
from strisce import *
JS="""(L)=>{const s=K83.s;let n=0,somma=0,peggio=0,piede=0,npi=0;const C=window.CORPO_T||(window.CORPO_T=[[0,0,.98,0,.150],[1,0,1.16,0,.145],[2,0,1.36,0,.160],[4,0,1.68,.01,.110],[5,.19,1.43,0,.070],[6,-.19,1.43,0,.070],[11,.095,.74,0,.082],[12,-.095,.74,0,.082],[13,.098,.50,.01,.062],[14,-.098,.50,.01,.062],[15,.105,.05,.06,.065],[16,-.105,.05,.06,.065]]);
 let t=window._t||1000;performance.now=()=>window._t;
 for(const a of L){window._t=t;s.stato(a);s.dts=1;for(let k=0;k<2;k++){t+=16.67;window._t=t;s.passo(1/60)}
  const G=s.g.map((e,i)=>e.x===undefined||Math.abs(e.x)>60?null:C.map(c=>{const o=e.o,r=c[0]*12;return[0,4,8].map(q=>o[r+q]*c[1]+o[r+q+1]*c[2]+o[r+q+2]*c[3]+o[r+q+3])}));
  for(let i=0;i<G.length;i++)for(let j=i+1;j<G.length;j++){if(!G[i]||!G[j])continue;let w=0;for(let p=0;p<C.length;p++)for(let q=0;q<C.length;q++){const d=C[p][4]+C[q][4]-Math.hypot(...G[i][p].map((v,k)=>v-G[j][q][k]));if(d>w)w=d}const nm=[s.mosse[s.ult.g[i][4]].n,s.mosse[s.ult.g[j][4]].n];if(nm.some(x=>['ferito','barellato','cura'].includes(x)))continue;if(w>.02){n++;somma+=w;if(w>peggio)peggio=w}}}
 return[n,somma/Math.max(1,n)*100,peggio*100,L.length]}"""
if __name__=='__main__':
    D={q['n']:q for f in sys.argv[1:] for q in json.load(open(f))};A=App(500,300)
    for n,q in D.items():
        if n in('foto','fotol'):continue
        A.p.evaluate('d=>{K83.prepara(d);K83.s.g.forEach(e=>{e.x=undefined;e.m=-1})}',q['f']);r=A.p.evaluate(JS,q['s']);print(f'{n:14s} coppie-fotogramma dentro {r[0]:5d}  media {r[1]:.1f} cm  peggio {r[2]:.1f} cm  su {r[3]} fotogrammi')
