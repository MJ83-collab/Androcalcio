"""Volti da vicino e figure intere: python3 volti.py uscita.jpg"""
import sys;from giri import *
def foto(A,q,mo,k,cam,out,ang=-math.pi/2):
    st=[5250+800,3400,0,8,0,5250,3400,1,-1,1,5250,3400,0,int(ang*1000),IDX[mo],int(k*1000),0,0,0,0,'',0,0,0]+[int(v*100) for v in cam]+[-1,0,0,0,0]
    A.prepara(dict(cart=CART,tifo=['#c4182c','#f5f5f5'],sera=q.pop('sera',False),g=[q]));A.foto(st,out)
G=[dict(k=k,n=n,nome=nm,pelle=p,cap=c,tag=t,barba=b,sc=SC[i%5],tipo=0) for i,(k,n,nm,p,c,t,b) in enumerate([(CASA,10,'Santoro','#e6b594','#1a1310',1,0),(OSP,7,'Baldi','#8a5a3c','#0d0a09',0,.6),(CASA,9,'Serra','#efc2a4','#7a5a34',2,.0),(OSP,4,'Conti','#5a3726','#0d0a09',3,.3),(CASA,3,'Neri','#d9a37e','#3a2415',4,.6),(OSP,8,'Lodi','#e6b594','#3a2415',1,.65)])]
if __name__=='__main__':
    A=App(640,720,q=2);o=Image.new('RGB',(1920,1300))
    for i,q in enumerate(G):
        foto(A,dict(q),'vigile',.2,(.32,1.68,1.15,0,1.60,0,28),'/tmp/v.jpg');o.paste(Image.open('/tmp/v.jpg').resize((320,360)),(i*320,0))
        foto(A,dict(q),'vigile',.2,(-1.0,1.66,.50,0,1.60,0,30),'/tmp/v.jpg');o.paste(Image.open('/tmp/v.jpg').resize((320,360)),(i*320,360))
        foto(A,dict(q),['corre','fermo','corsetta','applauso','cammina','corre'][i],[.05,.2,.3,.05,.3,.55][i],(1.1,1.2,3.6,0,.95,0,34),'/tmp/v.jpg',ang=-.9);o.paste(Image.open('/tmp/v.jpg').resize((516,580)).crop((98,0,418,580)),(i*320,720))
    o.save(sys.argv[1],quality=90)
