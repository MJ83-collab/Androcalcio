"""Prova dello stile 83Kfake come gira nell'app (assets/k83), senza telefono: python3 prova_app.py [cartella uscita]"""
import http.server,threading,functools,json,sys,base64,math,os
from playwright.sync_api import sync_playwright
D='/home/claude/androcalcio/app/src/main/assets/k83'
class Q(http.server.SimpleHTTPRequestHandler):
    def log_message(s,*a):pass
class App:
    def __init__(s,W=1280,H=600,q=1):
        s.sv=http.server.ThreadingHTTPServer(('127.0.0.1',0),functools.partial(Q,directory=D));threading.Thread(target=s.sv.serve_forever,daemon=True).start()
        s.pw=sync_playwright().start();s.b=s.pw.chromium.launch(args=['--use-gl=angle','--use-angle=swiftshader','--enable-unsafe-swiftshader','--ignore-gpu-blocklist']);s.p=s.b.new_page(viewport=dict(width=W,height=H))
        s.p.on('console',lambda m:None if 'ReadPixels' in m.text else print('JS',m.text[:300]));s.p.on('pageerror',lambda e:print('ERR',str(e)[:400]))
        s.p.goto(f'http://127.0.0.1:{s.sv.server_port}/pagina.html?amano&q={q}');s.p.wait_for_function("K83.esito!='carico'",timeout=60000);print(s.p.evaluate('K83.misura()'))
    def prepara(s,d):s.p.evaluate('d=>K83.prepara(d)',d)
    def schermo(s,nome):s.p.screenshot(path=nome)      # con il fumetto, che sta sopra al disegno
    def foto(s,st,nome,n=1):
        d=s.p.evaluate("""([a,n])=>{const s=K83.s;s.stato(a);s.stato(a);s.ts=-1e9;for(let i=0;i<20;i++)s.passo(.05);if(!s.disegna(.016))return '';const g=s.m.g,e=g.getError();if(e)console.log('GL',e);return s.m.c.toDataURL('image/jpeg',.92)}""",[st,n])
        open(nome,'wb').write(base64.b64decode(d.split(',')[1]))
I=json.load(open(D+'/pose.json'));IDX={q['n']:i for i,q in enumerate(I)}
def r(u0,u1,v0,v1,c=2):return [c,[u0,v0,u1,v0,u1,v1,u0,v1]]
CASA=dict(c1='#c4182c',c2='#f5f5f5',c3='#1b2f86',num='#ffffff',pan='#f5f5f5',cal='#c4182c',man='',sf=0,sp='OSSO DURO',f=[r(.05+i*.2,.15+i*.2,0,1) for i in range(5)])
OSP=dict(c1='#1f6fd0',c2='#0d1b4a',c3='#ffd821',num='#ffffff',pan='#0d1b4a',cal='#1f6fd0',man='#0d1b4a',sf=0,sp='CAN BAGNATO',f=[[2,[0,.25,.5,.48,1,.25,1,.4,.5,.63,0,.4]]])
POR=dict(CASA,c1='#19b98a',c2='#19b98a',num='#0a1512',pan='#0a3a30',cal='#19b98a',f=[]);ARB=dict(CASA,c1='#ffe23d',c2='#ffe23d',c3='#111111',num='#111111',pan='#111111',cal='#111111',sp='',f=[])
PEL=['#e6b594','#8a5a3c','#d9a37e','#5a3726','#efc2a4'];CAP=['#1a1310','#0d0a09','#3a2415','#7a5a34'];SC=['#f01858','#f4f4f6','#18b8e8','#f0e020','#111114']
CART=[['Osso Duro',1],['Officina Saetta',0],['Can Bagnato',1],['Banca del Borgo',0],['Seduto Forse',1],['Pizzeria Vesuvio',0]]
NO=['Ferrandi','Rossini','Baldi','Moretto','Gallo','Vitali','Serra','Conti','Neri','Lodi','Marchi']
def squadre(sera=False):
    g=[]
    for t,k in enumerate((CASA,OSP)):
        for i in range(11):g.append(dict(k=POR if i==0 else k,n=i+1,nome=NO[(i+t*3)%11],pelle=PEL[(i*3+t)%5],cap=CAP[(i+t)%4],tag=(i*2+t)%5,barba=[0,.6,.2][i%3],sc=SC[i%5]))
    g.append(dict(k=ARB,n=0,nome='',pelle=PEL[0],cap=CAP[0],tag=1,barba=0,sc='#111114'));return dict(cart=CART,tifo=['#c4182c','#f5f5f5'],sera=sera,g=g)
def scena(bx,by,cam,mosse=None,bq=0,festa=0,fuoco=(5250,3400),verso=1,porta=9,cane=None,gialla=None,extra=None):
    P=[(300,3400),(2200,900),(1900,2600),(1900,4300),(2300,5900),(4300,1500),(4000,3300),(4300,5000),(6300,1000),(bx-60,by+40),(6200,5600),(10250,3500),(7600,900),(7900,2700),(7800,4200),(7500,6000),(6100,1900),(5900,3600),(6100,5000),(4700,1600),(bx+190,by+70),(4500,5300),(bx-900,by+900)]
    a=[bx,by,bq,cam,festa,*fuoco,verso,porta,len(P)]
    for i,(x,y) in enumerate(P):
        an=math.atan2(by-y,bx-x)
        m,k=(mosse or {}).get(i,(['corre','cammina','fermo','pronto'][i%4],(i*137)%1000));a+=[int(x),int(y),0,int(an*1000),IDX[m],k]
    a+=[1,*cane] if cane else [0];a+=[1,*gialla] if gialla else [0];return a+(extra or [0,0,'',0,0,0])
if __name__=='__main__':
    U=sys.argv[1] if len(sys.argv)>1 else '.';A=App();A.prepara(squadre())
    A.foto(scena(5400,3600,0),U+'/a0.jpg');A.foto(scena(5400,5600,1),U+'/a1.jpg');A.foto(scena(8300,3000,3),U+'/a2.jpg');A.foto(scena(9400,3900,5,{9:('tiro',620)}),U+'/a3.jpg')
    A.prepara(squadre(True));A.foto(scena(5400,3600,0,cane=(5700,6950,1571,IDX['c_galoppa'],100),gialla=(5850,6950,30)),U+'/a4.jpg');A.foto(scena(7000,5200,6,{9:('ginocchia',300),10:('corre_su',200),7:('su',300)},festa=1,fuoco=(6940,5240)),U+'/a5.jpg')
    from PIL import Image
    o=Image.new('RGB',(1600,1125))
    for i in range(6):o.paste(Image.open(f'{U}/a{i}.jpg').resize((800,375)),(i%2*800,i//2*375))
    o.save(U+'/app.jpg',quality=90)
