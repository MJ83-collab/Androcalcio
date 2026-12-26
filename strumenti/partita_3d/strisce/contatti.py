"""conduzione con difensore al fianco, da vicino: piede sul pallone e mano addosso. python3 contatti.py uscita.jpg"""
from strisce import *
JS="""([L,cam])=>{const s=K83.s;let t=window._t||1000;performance.now=()=>window._t;for(const a of L){window._t=t;s.stato(a);s.dts=1;for(let k=0;k<2;k++){t+=16.67;window._t=t;s.passo(1/60)}}
 const e=s.g[0],R=s.regia;s.vista={c:4,P:[e.x-.6,1.35,e.z+3.0],M:[e.x+.25,.85,e.z],F:42};const p=s.passo;s.passo=()=>{};s.disegna(.001);s.passo=p;return s.m.c.toDataURL('image/jpeg',.92)}"""
def st(t,v,scen):
    x=2000+v*t*100;f=(v*t/2.6)%1;av=.40+min(1,v/7)*(.75*(f/.08) if f<.08 else .75*(1-(f-.08)/.92))
    m='corre' if v>4.6 else 'corsetta' if v>2.4 else 'cammina' if v>.3 else 'fermo'
    a=[round(x+av*100),3400,0,4,0,5250,3400,1,0,2,round(x),3400,0,0,IDX[m],0,round(x-15 if scen else x+75),3400-(52 if scen else 0),0,0 if scen else 3142,IDX[m if scen else 'addosso'],int(t*800)%1000]
    return a+[0,0,0,0,'',0,0,0]
if __name__=='__main__':
    A=App(700,520);d=squadre();d['g']=[d['g'][9],d['g'][15]];fr=[]
    for v,scen in((5.5,1),(1.6,1),(0,0)):
        A.prepara(d);A.p.evaluate('K83.s.g.forEach(e=>{e.x=undefined;e.m=-1})');pr=0
        for k in range(6):
            T=30+k*3;L=[st(j/30,v,scen) for j in range(pr,T)];pr=T
            b=A.p.evaluate(JS,[L,0]);open('/tmp/z.jpg','wb').write(base64.b64decode(b.split(',')[1]));fr.append(Image.open('/tmp/z.jpg').convert('RGB').resize((420,312)))
    o=Image.new('RGB',(420*6,312*3))
    for i,f in enumerate(fr):o.paste(f,(i%6*420,i//6*312))
    o.save(sys.argv[1],quality=88)
