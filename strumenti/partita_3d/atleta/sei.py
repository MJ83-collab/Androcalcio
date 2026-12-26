import sys;from vv import *
G=[dict(k=k,n=n,nome=nm,pelle=p,cap=c,tag=t,barba=b,sc=SC[i%5],tipo=0,faccia=f) for i,(k,n,nm,p,c,t,b,f) in enumerate([(CASA,10,'Santoro','#e6b594','#1a1310',1,0,0),(OSP,7,'Baldi','#8a5a3c','#0d0a09',0,.6,4),(CASA,9,'Serra','#efc2a4','#7a5a34',2,.0,2),(OSP,4,'Conti','#5a3726','#0d0a09',3,.3,3),(CASA,3,'Neri','#d9a37e','#3a2415',4,.7,7),(OSP,8,'Lodi','#e6b594','#3a2415',1,.65,1)])]
def foglio(out,A=None):
    A=A or App(640,720,q=2);o=Image.new('RGB',(1920,1660))
    for i,q in enumerate(G):
        foto(A,dict(q),'vigile',.2,(.25,1.72,1.5,0,1.64,0,18),'/tmp/v.jpg');o.paste(Image.open('/tmp/v.jpg').resize((320,360)),(i*320,0))
        foto(A,dict(q),'vigile',.2,(-1.3,1.72,.75,0,1.64,0,18),'/tmp/v.jpg');o.paste(Image.open('/tmp/v.jpg').resize((320,360)),(i*320,360))
        foto(A,dict(q),['corre','fermo','corsetta','conserte','tiro','corre'][i],[.05,.2,.3,.05,.5,.55][i],(1.6,1.2,4.6,0,.93,0,29),'/tmp/v.jpg',ang=-.9);o.paste(Image.open('/tmp/v.jpg').resize((836,940)).crop((258,0,578,940)),(i*320,720))
    o.save(out,quality=92)
if __name__=='__main__':foglio(sys.argv[1])
