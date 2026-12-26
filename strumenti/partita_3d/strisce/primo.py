"""primi piani: python3 primo.py uscita.jpg"""
from giri import *
def primo(A,out):
    fr=[]
    for sera,L in((True,[('conserte',.2,0,3400+960)]),):
        A.prepara(squadre(sera))
        for (cx,cy,cz,mx,my,mz,fov) in((-.9,1.15,4.3,-.6,1.1,0,34),(0.3,1.55,1.9,0,1.55,0,24)):
            st=[5305,3380,0,8,0,5250,3400,1,-1,4,5250,3400,0,-1571,IDX['conserte'],200, 5620,3750,0,-1571,IDX['applauso'],300, 4900,4100,0,-1571,IDX['cammina'],300,5800,4300,0,-1571,IDX['fermo'],300]
            st+=[0,0,0,0,'',0,0,0]+[int(v*100) for v in(cx,cy,cz,mx,my,mz,fov)]
            A.foto(st,'/tmp/y.jpg');fr.append(Image.open('/tmp/y.jpg').convert('RGB'))
    o=Image.new('RGB',(fr[0].width,sum(f.height for f in fr)));y=0
    for f in fr:o.paste(f,(0,y));y+=f.height
    o.save(out,quality=90)
if __name__=='__main__':primo(App(1400,640,q=2),sys.argv[1])
