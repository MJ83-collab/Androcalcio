import sys,math;sys.path.insert(0,'/home/claude/androcalcio/strumenti/partita_3d')
from prova_app import *
from PIL import Image,ImageDraw
def tavola(A,lista,out,W=300,H=420,sera=False,col=8,dist=4.2,alt=1.15,ang=0.5,fov=30,q0=None):
    """lista: (mossa,k[,salto]) -> un riquadro ognuna, stesso giocatore visto di tre quarti"""
    fr=[]
    for it in lista:
        n,k=it[0],it[1];a=it[2] if len(it)>2 else ang;b=it[3] if len(it)>3 else (5250+200,3400+500,150)
        P=[(5250,3400)]
        st=[b[0],b[1],b[2],8,0,5250,3400,1,-1,1,5250,3400,0,int(-math.pi/2*1000),IDX[n],int(k*1000)]
        st+=[0,0,0,0,'',0,0,0]+[int(v*100) for v in(math.sin(a)*dist,alt,math.cos(a)*dist,0,.95,0,fov)]
        A.foto(st,'/tmp/x.jpg');im=Image.open('/tmp/x.jpg').convert('RGB');w,h=im.size;q=h*W//H;im=im.crop(((w-q)//2,0,(w+q)//2,h)).resize((W,H));ImageDraw.Draw(im).text((6,6),f'{n} {k}',fill=(255,255,0));fr.append(im)
    r=(len(fr)+col-1)//col;o=Image.new('RGB',(W*min(col,len(fr)),H*r))
    for i,im in enumerate(fr):o.paste(im,(i%col*W,i//col*H))
    o.save(out,quality=88)
def uno(kit=CASA,nome='Santoro',n=10):
    return dict(cart=CART,tifo=['#c4182c','#f5f5f5'],sera=False,g=[dict(k=kit,n=n,nome=nome,pelle=PEL[0],cap=CAP[0],tag=1,barba=0,sc=SC[0],tipo=0)])
