"""Biagio che corre (velocita' m/s): zampe che strisciano e striscia di fotogrammi. python3 canecorre.py uscita.jpg [v...]"""
import sys;sys.path.insert(0,"/home/claude/lav2");from giri import *
A=App(900,600,q=2);A.prepara(uno());A.p.evaluate("()=>{window._t=1000;performance.now=()=>window._t}")
def st(x,m,k):return [5250+2000,3400,-300,8,0,5250,3400,1,-1,1,9000,3400,0,-1571,IDX['fermo'],0, 1,round(x,1),3400,1571,IDX[m],int(k*1000),0,0,0,'',0,0,0,0,60,240,0,40,0,30,-1,0,0,0,0]
fr=[]
for v in [float(a) for a in sys.argv[2:]] or [1.5,5.]:
    A.p.evaluate("()=>{K83.s.ca=null}");L=[st(4000+v*100*i/60,'c_galoppa' if v>3 else 'c_trotta',i/60*1.7%1) for i in range(120)]
    r=A.p.evaluate("""(L)=>{const s=K83.s;let pr=null,S=[],al=0,n=0;for(const a of L){s.stato(a);s.dts=1;window._t+=16.667;s.passo(1/60);const o=s.ca.o;const P=[[17,.075,.0,.142],[18,-.075,.0,.142],[13,.08,0,-.243],[16,-.08,0,-.243]].map(q=>s.pt(o,...q));if(pr&&n>40)P.forEach((p,i)=>{if(p[1]<.012&&pr[i][1]<.012)S.push(Math.hypot(p[0]-pr[i][0],p[2]-pr[i][2])*60)});pr=P;n++}S.sort((a,b)=>a-b);return [S.length,S.reduce((a,b)=>a+b,0)/S.length,S[S.length*.95|0]]}""",L);print(v,'m/s zampe a terra',r)
    for i in range(8):
        n=120+i*(3 if v>3 else 5)
        d=A.p.evaluate("""([L])=>{const s=K83.s;for(const a of L){s.stato(a);s.dts=1;window._t+=16.667;s.passo(1/60)}const p=s.passo;s.passo=()=>{};const e=s.ca;s.ult.cam=8;s.vista={c:8,P:[e.x+.3,.62,e.z+2.5],M:[e.x+.05,.42,e.z],F:34};s.disegna(.001);s.passo=p;return s.m.c.toDataURL('image/jpeg',.9)}""",[[st(4000+v*100*j/60,'c_galoppa' if v>3 else 'c_trotta',0) for j in range(n-(3 if v>3 else 5)+1 if i else 119,n+1)]])
        open('/tmp/x.jpg','wb').write(base64.b64decode(d.split(',')[1]));fr.append(Image.open('/tmp/x.jpg').convert('RGB').resize((480,320)))
o=Image.new('RGB',(1920,320*((len(fr)+3)//4)))
for i,im in enumerate(fr):o.paste(im,(i%4*480,i//4*320))
o.save(sys.argv[1],quality=88)
