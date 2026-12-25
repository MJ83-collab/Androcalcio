import sys,json,math;from giri import *
def striscia(A,sc,tempi,out,W=480,col=4,hz=30,crop=None):
    A.p.evaluate('d=>{K83.prepara(d);K83.s.vista=null;K83.s.g.forEach(e=>{e.x=undefined;e.m=-1;e.da=null;e.w=1});K83.s.bola=null;K83.s.presa=null}',sc['f']);T=sorted(int(t*hz) for t in tempi);fr=[];pr=0
    for f in T:
        L=sc['s'][pr:f+1];pr=f+1
        d=A.p.evaluate("""([a,X])=>{const s=K83.s;for(const q of a){s.stato(q);s.pre=s.ult;s.ts=-1e9;s.passo(1/60);s.passo(1/60)}const p=s.passo;s.passo=()=>{};s.effetti(X);s.disegna(.001);s.passo=p;return s.m.c.toDataURL('image/jpeg',.9)}""",[L,sc["x"][f] if "x" in sc else []])
        open('/tmp/x.jpg','wb').write(base64.b64decode(d.split(',')[1]));im=Image.open('/tmp/x.jpg').convert('RGB');im=im.resize((W,im.height*W//im.width));ImageDraw.Draw(im).text((6,6),f'{f/hz:.2f}s',fill=(255,255,0));fr.append(im)
    H=fr[0].height;r=(len(fr)+col-1)//col;o=Image.new('RGB',(W*col,H*r))
    for i,im in enumerate(fr):o.paste(im,(i%col*W,i//col*H))
    o.save(out,quality=86)
if __name__=='__main__':
    D={q['n']:q for q in json.load(open('dump.json'))};A=App(900,640);R=lambda a,b,n:[a+(b-a)*i/(n-1) for i in range(n)]
    P=dict(ferito=R(.3,9.8,16),parata=R(.3,4.6,16),alta=R(.7,3.6,12),fuori_largo=R(.5,2.4,8),lontano=R(.5,3.2,16),lontano_gol=R(.5,3.2,16),ingresso=R(.4,3.8,8),rov=R(9.0,12.6,16),fine=[16.6,17.4,18.5,19.5])
    for n in sys.argv[1:] or P:
        k={'ingresso':'gol','rov':'gol','fine':'gol'}.get(n,n);striscia(A,D[k],P[n],f's_{n}.jpg')
