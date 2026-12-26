"""Biagio: python3 can.py uscita.jpg [mossa k ang dist]..."""
import sys;from giri import *
ALT=[.95,.56]
def cane(A,lista,out,W=480,H=400,col=4):
    fr=[]
    for n,k,ang,dist in lista:
        i=IDX['c_'+n];x,z=0,0
        st=[5250+2000,3400,-300,8,0,5250,3400,1,-1,1,9000,3400,0,-1571,IDX['fermo'],0, 1,5250,3400,0,i,int(k*1000),0,0,0,'',0,0,0]+[int(v*100) for v in(math.sin(ang)*dist,ALT[0],math.cos(ang)*dist,0,ALT[1],0,30)]+[-1,0,0,0,0]
        A.foto(st,'/tmp/c.jpg');im=Image.open('/tmp/c.jpg').convert('RGB');w,h=im.size;im=im.resize((W,h*W//w));im=im.crop((0,(im.height-H)//2,W,(im.height-H)//2+H)) if im.height>H else im;ImageDraw.Draw(im).text((6,6),f'{n} {k:.2f}',fill=(255,255,0));fr.append(im)
    r=(len(fr)+col-1)//col;o=Image.new('RGB',(W*min(col,len(fr)),fr[0].height*r))
    for i,im in enumerate(fr):o.paste(im,(i%col*W,i//col*im.height))
    o.save(out,quality=88)
if __name__=='__main__':
    A=App(960,800,q=2);A.prepara(uno());cane(A,[('fermo',.1,.7,2.3),('fermo',.1,1.57,2.3),('fermo',.1,0,2.3),('seduto',.2,.6,2.3),('trotta',.1,1.2,2.3),('galoppa',.25,1.57,2.3),('gioca',.2,.8,2.3),('pipi',.2,-.8,2.3)],sys.argv[1])
