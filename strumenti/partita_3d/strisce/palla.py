import sys;from giri import *
def quadri(A,lista,out,W=420,H=520,col=6,come=2):
    """lista: (mossa,k,ang camera,dist,alt,mira)"""
    fr=[]
    for n,k,a,d,al,mi in lista:
        A.p.evaluate('()=>{K83.s.g.forEach(e=>{e.x=undefined;e.m=-1;e.da=null;e.w=1});K83.s.bola=null;K83.s.presa=null}')
        st=[5250,3400,95,8,0,5250,3400,1,-1,1,5250,3400,0,int(-math.pi/2*1000),IDX[n],int(k*1000),0,0,0,0,'',0,0,0]+[int(v*100) for v in(math.sin(a)*d,al,math.cos(a)*d,0,mi,0,26)]+[0,come,0,0,0]
        dd=A.p.evaluate("""a=>{const s=K83.s;for(let i=0;i<40;i++){s.stato(a);s.pre=s.ult;s.ts=-1e9;s.passo(1/60)}const p=s.passo;s.passo=()=>{};s.disegna(.001);s.passo=p;return s.m.c.toDataURL('image/jpeg',.9)}""",st)
        open('/tmp/x.jpg','wb').write(base64.b64decode(dd.split(',')[1]));im=Image.open('/tmp/x.jpg').convert('RGB');w,h=im.size;q=h*W//H;im=im.crop(((w-q)//2,0,(w+q)//2,h)).resize((W,H));fr.append(im)
    r=(len(fr)+col-1)//col;o=Image.new('RGB',(W*col,H*r))
    for i,im in enumerate(fr):o.paste(im,(i%col*W,i//col*H))
    o.save(out,quality=88)
if __name__=='__main__':
    A=App(1000,1000);A.p.evaluate('d=>K83.prepara(d)',uno(CASA,'',0))
    quadri(A,[('fermo',.1,2.2,2.3,1.2,1.1),('cammina',.3,1.3,2.3,1.2,1.1),('fermo',.1,0,2.3,1.2,1.1),('fermo',.1,.9,2.3,1.2,1.1),('cammina',.1,0,2.3,1.2,1.1),('cammina',.6,-.5,2.3,1.2,1.1)],'p1.jpg')
