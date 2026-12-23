"""Difensori svegli, portiere vero, arbitro e reazioni al gol subito (23/12 sera). Stessa fisica di gioco.py, in piu' le mosse intere di difesa.py."""
from gioco import *
import gioco as GI, fisica as FI, difesa as DF, pickle
from film5 import fo
from articola import *
from fisica import su,mix
FPS=30;PASSI=4
_passo,_posa=FI.Atleta.passo,FI.Atleta.posa
def via(a,c,yaw,contatto,sp=1,v=None,fren=6.5,fermo=0.):
    """comincia la mossa c: slancio pieno fino al contatto, poi l'erba frena"""
    a.clip=dict(t0=a.t,c=c,yaw=yaw,k=contatto,sp=sp,fr=fren,P0=getattr(a,'Pu',None));a.ev=[];a.cac=None
    if v is not None:a.v=A(v[0],0,v[1])
def passo(s,dt,palla,guarda=None):
    c=getattr(s,'clip',None)
    if c:
        x=s.t+dt-c['t0']
        if x<c['c'].fine:
            s.t+=dt;s.palla=palla;n=np.linalg.norm(s.v)
            if x>c['k']:s.v=s.v*max(0,1-c['fr']*dt/(n+1e-9))
            s.p=s.p+s.v*dt;s.a=s.a*0;s.yaw+=np.clip(gradi(c['yaw']-s.yaw)*9,-540,540)*dt;s.sposta=A(0,0,0);return
        s.clip=None;s.Pf=(s.t,s.Pc);s.v=s.v*0
        for q in s.pi:
            C=s.p+lato(s.yaw)*q.l*.17;q_=FI.Piede(q.l,A(C[0],0,C[2]),s.yaw);q.terra=True;q.B,q.yaw,q.th,q.C=q_.B,q_.yaw,0.,q_.C
        s.h=.86
    _passo(s,dt,palla,guarda)
def rel(P,y=None):
    q=dict(P);h=nan(q['bacino']);
    for n in('piedeS','piedeD','manoS','manoD','bacino'):q[n]=nan(q[n])-h
    return q,float(h[1]) if y is None else y
def posa(s,palla=None):
    c=getattr(s,'clip',None)
    if c:
        x=s.t-c['t0'];P=c['c'](x,c['sp']);y=P.pop('_y')
        if c['P0'] is not None and x<.13:q,h=c['P0'];w=liscio(x/.13);P=tra(q,P,w);y=mix(h,y,w)
        s.Pc=(dict(P),y);r=dict(P);r['_y']=y;s.Pu=s.Pc;return r
    P=_posa(s,palla);s.Pu=rel(P);f=getattr(s,'Pf',None)
    if f and s.t-f[0]<.22:
        w=liscio((s.t-f[0])/.22);q,h=s.Pu;R=tra(f[1][0],q,w);R['_y']=mix(f[1][1],h,w);return R
    return P
FI.Atleta.passo=passo;FI.Atleta.posa=posa
# ---- portiere: le mosse di difesa.py, una strada sola (come engine/Portieri.kt)
def lancia(s):
    p=s.por;B=s.strada(200);X=p.p[0]+.10;i=next((i for i in range(len(B)) if B[i][0]>=X),len(B)-1);s.tq=(i+1)*DT;q=B[i];s.sg=-1 if q[2]<p.p[2] else 1;dz=abs(q[2]-p.p[2]);s.qp=q;s.tf=s.t;s.tb=p.p.copy();s.tP=p.Pu
    alto=q[1]>1.15;s.mo=DF.TUFFO_ALTO if alto else DF.UNA_MANO if getattr(s,'una',0) else DF.TUFFO;s.tk=.34 if alto else .36;s.re=.80 if alto else .98
    s.para=getattr(s,'salva',False);d=max(0,dz-s.re-(0 if s.para else .55));s.fin=max(.5,d/.62);s.parte=0. if not s.para else max(0,s.tq-s.tk/.75)
def tuffo_(s):
    u=s.t-s.tf;tq=max(s.tq,s.parte+.05)
    x=0. if u<=s.parte else ((u-s.parte)/(tq-s.parte)*s.tk if u<tq else s.tk+u-tq) if s.para else max(0,u-.05);x=min(x,s.mo.fine);v=.62*1.3/(s.tk-.08)
    f=0. if x<=.08 else .62*((x-.08)/(s.tk-.08))**1.3 if x<s.tk else 1-.38*np.exp(-(x-s.tk)*v/.38)
    P=s.mo(x,s.sg);y=P.pop('_y');q,h=s.tP;w=liscio(u/.14);P=tra(q,P,w);y=mix(h,y,w);yaw=s.por.yaw+gradi(-90-s.por.yaw)*liscio(u/.2);pos=A(s.tb[0]+.1*f,y,s.tb[2]+s.sg*s.fin*f);Gm=ry(np.radians(yaw))@rot(nan(P['corpo']))
    if s.para:
        k=su(-.16,-.02,u-tq)
        if s.parata is None and u>=tq-DT*.6:s.parata=s.t;s.fatti.append((round(s.t,2),'PARATA',0,0,round(float(s.pal.p[1]),2)));s.pal.v=A(0,0,0)
        if s.parata is None and k>0 or (s.parata is not None and x<s.tk+.30):      # le mani vanno sulla palla
            tg=s.pal.p if s.parata is None else pos+Gm@A(0,1.02,.10)
            if s.parata is not None:s.pal.p=mix(s.pal.p,A(tg[0],max(tg[1],.12),tg[2]),.25)
            for n,l in(('S',1),('D',-1)):P['mano'+n]=mix(nan(P['mano'+n]),Gm.T@(s.pal.p-pos)+A(l*.10,-.03,-.02),k if s.parata is None else 1-su(.0,.30,x-s.tk))
        if s.parata is not None:
            M=ossa(P,pos,yaw);h=.5*(M[9][:,:3]@O['polso']+M[9][:,3]+M[10][:,:3]@(O['polso']*A(-1,1,1))+M[10][:,3]);w=su(0,.25,s.t-s.parata);av=ry(np.radians(yaw))@A(0,0,.12*w)
            s.pal.p=mix(s.pal.p,h+av,min(1,.12+w));s.pal.p[1]=max(.11,s.pal.p[1]);s.pal.v=A(0,0,0)
    return P,pos,yaw
Partita.lancia=lancia;Partita.tuffo_=tuffo_
def avanza(s):
    _av(s)
    for a in s.A:
        if not getattr(a,'Pu',None) and not a.salto:a.posa()
    for g in getattr(s,'gesti',[]):
        if not g.get('ok') and g['se'](s):g['ok']=s.t;g['fa'](s)
_av=Partita.avanza;Partita.avanza=avanza
def fatto(s,n):return next((f[0] for f in s.fatti if f[1]==n),None)
def dopo(n,dt=0.):return lambda s:fatto(s,n) is not None and s.t>=fatto(s,n)+dt
def verso(a,b,av=0.):return ang((b.p+b.v*av-a.p)*A(1,0,1))
def scivola(i,j,v=6.2,av=.42,sp=1,off=0.):
    """il difensore i scivola dove il giocatore j sara' fra un attimo"""
    def f(s):a=s.A[i];y=verso(a,s.A[j],av)+off;d=dirz(y);via(a,DF.SCIVOLATA,y,.42,sp,(d[0]*v,d[2]*v),7.);s.fatti.append((round(s.t,2),'scivolata',0,0,0))
    return f
def gesto(i,c,k=.3,su_=None,v=None,sp=1,fr=8.):
    def f(s):
        a=s.A[i];y=verso(a,s.A[su_]) if su_ is not None else a.yaw;d=dirz(y);via(a,c,y,k,sp,None if v is None else (d[0]*v,d[2]*v),fr)
    return f
class Ciclo:
    """gesto che si ripete, per n secondi"""
    def __init__(s,f,n,giri=1.):s.f,s.fine,s.g=f,n,giri
    def __call__(s,x,sp=1):return s.f((x*s.g)%1)
def salta(i,tc_nome='COLPO DI TESTA',anticipo=.40,vy=2.6):
    def f(s):a=s.A[i];a.salto=[s.t+.24,vy,TESTA,TESTA_TC,-1,False,2*vy/G,verso(a,s.A[1])]
    return f
# ---- scene
def uno_contro_uno():
    s=dribbling();s.gesti=[dict(se=lambda s:fatto(s,'conduzione') and s.t>fatto(s,'conduzione')+1.15,fa=gesto(1,DF.AFFONDO,.32,0,2.2)),
      dict(se=dopo('taglio',.22),fa=scivola(2,0,6.0,.45,1)),dict(se=dopo('TIRO DI COLLO',.05),fa=gesto(8,DF.MURO,.3,0))];s.una=1;return s
def ruba_palla():
    s=pochi_piedi();s.gesti=[dict(se=dopo('IL DIFENSORE RINGRAZIA'),fa=lambda s:(gesto(1,DF.CONTRASTO,.10,0,1.8)(s),s.A[1].clip.update(t0=s.A[1].t-.24),gesto(0,DF.CADUTA,.10,None,2.4)(s)))];return s
def volo_di_testa():
    s=testata();s.salva=True;s.gesti=[dict(se=dopo('CROSS',.78),fa=salta(3)),dict(se=dopo('CROSS',.06),fa=scivola(2,0,5.2,.3))];return s
def giravolta():
    s=veronica();s.salva=True;s.gesti=[dict(se=dopo('conduzione',.30),fa=scivola(2,0,6.4,.55,-1,-6)),dict(se=dopo('IMBUCATA',.62),fa=scivola(3,1,6.6,.40)),];return s
def fallo():
    s=dribbling();x=s.A[0];s.cop=s.cop[:1]+[dict(chi=x,tipo='tocco',dir=96,v=4.6,vm=5.4,nome='allunga'),dict(chi=x,tipo='tocco',dir=88,v=3.2,vm=5.,nome='poi')];R=6
    def giu(s):
        gesto(0,DF.CADUTA,.12,None,3.4)(s);s.cop=[];s.att=None;s.pal.v=s.pal.v*.4+A(1.2,0,1.8);s.fatti.append((round(s.t,2),'FALLO',0,0,0));r=s.A[R];r.meta=lambda t,a:((x.p[0]-1.4,x.p[2]+2.0),5.6)
        for i in range(1,len(s.A)):
            if i not in(R,3):s.A[i].meta=(lambda a:(lambda t,b:((a.p[0]+1.5,a.p[2]),1.2)))(s.A[i])
    s.gesti=[dict(se=dopo('allunga',.10),fa=scivola(1,0,6.6,.34)),dict(se=dopo('scivolata',.40),fa=giu),
      dict(se=dopo('FALLO',2.2),fa=lambda s:via(s.A[R],Ciclo(DF.CARTELLINO,2.6),verso(s.A[R],s.A[1]),0,1,(0,0))),dict(se=dopo('FALLO',2.35),fa=lambda s:via(s.A[1],Ciclo(DF.CAPELLI,2.6,.8),verso(s.A[1],s.A[R]),0,1,(0,0)))];s.lungo=5.2;return s
def reazioni():
    """dopo il gol: ognuno a modo suo"""
    g=[(0,DF.CAPELLI,'medio','3'),(1.5,DF.FIANCHI,'corto','5'),(3.0,DF.PIEGATO,'rasato','8'),(4.5,DF.RABBIA,'afro','4'),(6.0,DF.APPLAUSO,'corto','10'),(7.5,DF.INCITA,'lungo','7')];return g
SC6=dict(uno=uno_contro_uno,ruba=ruba_palla,giravolta=giravolta,testa=volo_di_testa,fallo=fallo)
def tv(nome):
    s=SC6[nome]();c=s.pal.p.copy();F=[];fine=None;c[1]=0;gol=None;vc=A(0,0,0)
    while fine is None or s.t<fine:
        for _ in range(PASSI):
            s.avanza();m=s.pal.p*A(1,0,1)+s.pal.v*A(1,0,1)*.22
            if s.att:m=m*.72+s.att['chi'].p*.28
            if nome=='fallo' and fatto(s,'FALLO'):m=s.A[0].p*.6+s.A[6].p*.4
            m=A(np.clip(m[0],-46,45.8),0,m[2]*.72);vc=vc+((m-c)*7.-vc*5.0)*DT;c=c+vc*DT
            if gol is None and s.pal.p[0]>52.6 and abs(s.pal.p[2])<3.66 and s.pal.p[1]<2.44:gol=s.t
        if fine is None and not s.att:fine=s.t+getattr(s,'lungo',2.6)
        F.append(fo(s,(c[0]-2.2,7.2,c[2]+15.5),(c[0]+.3,.55,c[2]-.2),25.5,(),(c[0],0,c[2]),13,festa=float(su(gol,gol+.4,s.t)) if gol else 0.))
    return F,s
def lento(nome,t0,t1,chi,cam_,fisso=None,ogni=2,**k):
    s=SC6[nome]();F=[]
    while s.t<t0:
        for _ in range(PASSI):s.avanza()
        s.gente()
    a=s.A[chi]
    def pos():return (s.tuffo_()[1]*A(1,0,1) if a is s.por and s.tf is not None else a.p)
    c=pos().copy()
    while s.t<t1:
        for _ in range(ogni):s.avanza()
        c=c+(pos()-c)*.12;cam=c+A(*cam_);F.append(fo(s,cam,c+A(0,.55,0),k.get('fov',36),(a,),(c[0]+1,0,c[2]),7,fili=8.,apre=1.2,fuoco=float(np.linalg.norm(cam-c)),dof=.5))
    return F
def fila(n=96):
    F=[]
    for i in range(n):
        g=[]
        for j,(x,f,tag,num) in enumerate(reazioni()):P=f((i/30*.55+j*.13)%1);y=P.pop('_y');g.append(gioc(j*5+2,KB,P,A(30+x,y,0),8-x*2.5,0,num=num,tag=tag))
        P=DF.SEDUTO_GOL((i/90)%1);y=P.pop('_y');g.append(gioc(4,KP,P,A(39.2,y,.1),-20,0,num='1',tag='corto'))
        k=i/n;F.append(quadro((33.2+1.2*k,1.35,6.6-.5*k),(34.5+.4*k,.82,0),46,g,(36,.11,-9),(34,0,0),8,fili=8.,apre=1.4,fuoco=6.6,dof=.35))
    return F
if __name__=='__main__':
    if sys.argv[1]=='fai':
        F=[];cap=[];info={}
        def met(x,t):cap.append((len(F),len(F)+len(x),t));F.extend(x)
        for n in SC6:f,s=tv(n);met(f,n);info[n]=s.fatti;print(n,len(f),[q[:2] for q in s.fatti],'parata',s.parata,'palla',s.pal.p.round(2))
        T=lambda n,e:next(x[0] for x in info[n] if x[1]==e)
        met(lento('fallo',T('fallo','scivolata')-.10,T('fallo','FALLO')+1.9,1,(1.2,.55,5.0)),'RALLENTATORE: SCIVOLATA E FALLO')
        i=next(i for i,a in enumerate(SC6['giravolta']().A) if a.ruolo=='P');met(lento('giravolta',T('giravolta','PARATA')-.55,T('giravolta','PARATA')+2.5,i,(-5.2,.9,2.2),ogni=3),'RALLENTATORE: TUFFO, CADUTA E RIALZATA')
        met(lento('ruba',T('ruba','IL DIFENSORE RINGRAZIA')-.45,T('ruba','IL DIFENSORE RINGRAZIA')+1.3,1,(.6,.5,4.6)),'RALLENTATORE: CONTRASTO')
        met(fila(),'CHI HA SUBITO IL GOL');pickle.dump((F,cap,info),open('film6.pkl','wb'));print(len(F),cap)
    else:
        import cv2;from gira import Motore
        F,cap,_=pickle.load(open('film6.pkl','rb'))
        if sys.argv[1]=='prova':
            m=Motore(640,360);L=[]
            for i in range(int(sys.argv[2]),int(sys.argv[3]),int(sys.argv[4])):m.foto(F[i],'y.jpg');q=cv2.imread('y.jpg');cv2.putText(q,str(i),(8,30),0,.9,(0,255,255),2);L.append(q)
            L+=[L[-1]*0]*(-len(L)%4);cv2.imwrite(sys.argv[5],cv2.vconcat([cv2.hconcat(L[a:a+4]) for a in range(0,len(L),4)]))
        else:
            k,n=int(sys.argv[2]),int(sys.argv[3]);os.makedirs('fot6',exist_ok=True);m=Motore(1280,720)
            for i in range(k,len(F),n):m.foto(F[i],f'fot6/{i:05d}.jpg')
