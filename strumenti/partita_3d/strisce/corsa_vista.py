"""Striscia di un'azione vera vista da vicino: python3 corsa_vista.py par_n.json primo passo uscita.jpg [chi]"""
import sys,json;from giri import *
L=json.load(open(sys.argv[1]));da,pa,out=int(sys.argv[2]),int(sys.argv[3]),sys.argv[4];chi=int(sys.argv[5]) if len(sys.argv)>5 else None
A=App(760,520,q=2);A.prepara(squadre());fr=[]
A.p.evaluate("()=>{window._t=1000;performance.now=()=>window._t}")
for k in range(16):
    f=da+k*pa;pr=da-90 if k==0 else f-pa
    d=A.p.evaluate("""([a,chi])=>{const s=K83.s;for(const q of a){s.stato(q);s.dts=1;window._t+=16.667;s.passo(1/60)}const p=s.passo;s.passo=()=>{};const e=s.g[chi==null?s.ult.p<0?0:s.ult.p:chi];s.ult.cam=8;s.vista={c:8,P:[e.X,1.0,e.Z+5.2],M:[e.X,.85,e.Z],F:30};s.disegna(.001);s.passo=p;return [s.m.c.toDataURL('image/jpeg',.9),e.nome,e.v,e.k83]}""",[L[pr+1:f+1],chi])
    open('/tmp/x.jpg','wb').write(base64.b64decode(d[0].split(',')[1]));im=Image.open('/tmp/x.jpg').convert('RGB').resize((480,328));ImageDraw.Draw(im).text((6,6),f'{f} {d[1]} v={d[2]:.1f} k={d[3]:.2f}',fill=(255,255,0));fr.append(im)
o=Image.new('RGB',(1920,1312))
for i,im in enumerate(fr):o.paste(im,(i%4*480,i//4*328))
o.save(out,quality=85)
