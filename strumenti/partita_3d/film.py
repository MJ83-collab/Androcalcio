import sys,json,os;from regia import *
FPS=30;DT=1/120.
src=open('/home/claude/androcalcio/strumenti/intro_hd/filmato.py').read();a=src.index('def tuffo');exec(src[a:src.index('def linee_area')])
sm=lambda a,b,x:liscio((x-a)/(b-a))
class At:
    """giocatore: insegue un punto con accelerazione limitata; il passo dipende dai metri fatti"""
    def __init__(s,i,k,x,z,meta,vmax=7.2,acc=5.5,yaw=90,gesti=(),guarda=True,**lk):s.i,s.k,s.p,s.v,s.meta,s.vm,s.acc,s.yaw,s.gesti,s.lk=i,k,A(x,0,z),A(0,0,0),meta,vmax,acc,yaw,gesti,lk;s.d=i*.7;s.lean=s.pie=0.;s.ty=0.;s.tx=0.;s.g=guarda;s.velp=0
    def passo(s,t,palla):
        m,vd=s.meta(t);m=A(m[0],0,m[1]);e=m-s.p;L=np.linalg.norm(e);des=e/(L+1e-9)*min(vd if vd else s.vm,L*2.6);dv=des-s.v;n=np.linalg.norm(dv);lim=s.acc*(1.5 if des@s.v<s.v@s.v else 1)*DT;s.v=s.v+dv*min(1,lim/(n+1e-9));s.p=s.p+s.v*DT;sp=np.linalg.norm(s.v);s.d+=sp*DT
        b=palla-s.p;yb=np.degrees(np.arctan2(b[0],b[2]));yv=np.degrees(np.arctan2(s.v[0],s.v[2])) if sp>.25 else yb;w=liscio((sp-.5)/1.6);dy=((yv-yb+180)%360)-180;tar=yb+dy*w
        for g in s.gesti:
            if g[0]-.45<t<g[0]+.40:tar=g[2]
        q=((tar-s.yaw+180)%360)-180;r=q*min(1,DT*(5+3*(1-w)));s.yaw+=r;s.lean+=((-r/DT*sp*.012)-s.lean)*min(1,DT*6);ac=(sp-s.velp)/DT;s.velp=sp;s.pie+=(np.clip(ac*1.7,-9,12)-s.pie)*min(1,DT*5)
        h=((yb-s.yaw+180)%360)-180;h=np.clip(h,-68,68) if abs(h)<150 else 0;s.ty+=(h-s.ty)*min(1,DT*6);di=np.linalg.norm(b)+.3;s.tx+=(np.clip(np.degrees(np.arctan2(1.6-palla[1],di)),-25,32)-s.tx)*min(1,DT*6)
    def posa(s,t):
        sp=np.linalg.norm(s.v);c=min(4.6,max(1.,1+.37*sp));k=s.d/c
        if sp<2.0:p=tra(fermo(t*.3+s.i*.31),passo(s.d,max(sp,.7)),liscio(sp/.9))
        else:p=corri(k,max(sp,2.01))
        if s.lk.get('ruolo')=='P' or (s.lk.get('basso') and sp<2.5):p=tra(pronto(t*.8+s.i*.3),p,liscio((sp-.6)/1.6))
        p=dict(p);rb=list(p.get('rbusto',[0,0,0]));rb[0]+=s.pie;p['rbusto']=rb;p['rtesta']=[s.tx-6-rb[0]*.6,s.ty*.80,0]
        rb[1]+=s.ty*.16;p['corpo']=[0,0,s.lean]
        for tc,tipo,_ in s.gesti:
            T0,du=(TIRO,.80) if tipo=='tiro' else (PASSA,.62);u=.6+(t-tc)/du
            if -.05<u<1.12:
                w=liscio((u+.02)/.30)*(1-liscio((u-.86)/.26));q=chiavi(T0,min(1,max(0,u)));q=dict(q);q['corpo']=[0,0,s.lean];p=tra(p,q,w)
        return p
def curva(P):
    P=[(t,A(x,h,z)) for t,x,z,h in P]
    def f(t):
        if t<=P[0][0]:return P[0][1]
        for (a,p),(b,q) in zip(P,P[1:]):
            if t<b:k=(t-a)/(b-a);return p+(q-p)*k
        return P[-1][1]
    return f
# --- regia dell'azione: passaggio, controllo in corsa, tiro, gol
T1,T2,T3=1.35,3.55,4.12
class Azione:
    def __init__(s):
        s.pal=A(24.6,.11,9.2);s.rot=np.eye(3);s.t=0;st=lambda x,z,v=None:(lambda t:((x,z),v));A_=s.A=[]
        s.uno=At(5,KA,24.0,9.6,lambda t:((36,6.5),6.2) if t<T1+.1 else ((41,12),5.2),yaw=98,gesti=[(T1,'passa',70)],num='8',nome='VITALI',tag='medio',pelle='e6b594',cap='3a2415');s.uno.v=A(5.6,0,-.8)
        s.due=At(0,KA,30.0,.6,lambda t:((38.6,.8),6.4) if t<1.9 else ((44.5,2.1),6.8 if t<T2-.35 else 4.4) if t<T2+.15 else ((48,6.5),4.0),yaw=85,gesti=[(T2,'tiro',99)],num='10',nome='FERRANDI',tag='rasato',pelle='8a5a3c',cap='0d0a09',barba=.2);s.due.v=A(4,0,0)
        s.A+=[s.uno,s.due,
         At(1,KB,27.8,7.4,lambda t:((s.pal[0]+1.1,s.pal[2]-.4),None) if t<T1 else ((38,4),5.),yaw=-90,basso=1,num='4'),
         At(2,KB,33.6,-1.2,lambda t:((s.due.p[0]+1.5,s.due.p[2]-1.0),6.3),yaw=-90,basso=1,num='5',tag='corto'),
         At(3,KB,37.8,4.6,lambda t:((s.due.p[0]-1.7,s.due.p[2]-.7),5.4 if t>1.7 else 2.),yaw=-80,basso=1,num='6',tag='medio',pelle='efc2a4',cap='5a3a20'),
         At(6,KB,39.0,-7.4,lambda t:((44.8-.6*max(0,2-t),-5.6),4.6),yaw=-70,basso=1),At(7,KA,34.4,-9.2,lambda t:((46.8,-6.4),6.6),yaw=80,num='11',tag='lungo'),
         At(8,KB,30.4,14.4,lambda t:((39,9.5),5.6),yaw=90),At(9,KA,27.4,-3.5,lambda t:((38,-2.8),5.6),yaw=90,num='6'),At(10,KB,25.4,-1.6,lambda t:((36.4,-1.0),5.5),yaw=90),At(12,KA,28.6,17.2,lambda t:((43,14.5),6.4),yaw=95,num='2'),
         At(11,KR,21.8,3.0,lambda t:((32.5,4.5),4.6),yaw=90,num='',tag='corto')]
        s.por=At(4,KP,50.6,.5,lambda t:((51.0,s.pal[2]*.30),2.6),yaw=-90,num='1',ruolo='P',tag='corto');s.A.append(s.por);s.pt=None
    def avanza(s):
        t=s.t;o=s.pal.copy()
        f=lambda a,d:a.p+A(np.sin(np.radians(a.yaw)),0,np.cos(np.radians(a.yaw)))*d
        if t<T1:
            q=f(s.uno,.62+.22*abs(np.sin(s.uno.d*np.pi/3.2)));s.pal+= (A(q[0],.11,q[2])-s.pal)*min(1,DT*14)
        elif t<T1+1.0:
            if s.pt is None:s.pt=s.pal.copy()
            k=(t-T1)/1.0;e=f(s.due,.75);q=s.pt+(e-s.pt)*(k*(1.28-.28*k));s.pal=A(q[0],.11+.10*abs(np.sin(k*9))*(1-k),q[2]);s.pq=None
        elif t<T2:
            q=f(s.due,.66+.24*abs(np.sin(s.due.d*np.pi/3.2)));s.pal+=(A(q[0],.11,q[2])-s.pal)*min(1,DT*16);s.pq=s.pal.copy()
        elif t<T3:
            k=(t-T2)/(T3-T2);g=A(52.9,1.62,-2.75);s.pal=s.pq+(g-s.pq)*k+A(0,.55*np.sin(np.pi*k),-.9*np.sin(np.pi*k)*(1-k)*.8)
        else:
            u=t-T3;s.pal=A(52.9+1.35*(1-np.exp(-u*7)),max(.11,1.62+.3*u-4.9*u*u*(1 if u<.55 else 1)),-2.75-.25*(1-np.exp(-u*6)))
        dp=s.pal-o;L=np.linalg.norm(dp)
        if L>1e-6:
            ax=np.cross([0,1,0],dp/L);an=L/.11*(1 if t<T2 else .35);n=np.linalg.norm(ax)
            if n>1e-3:ax/=n;K=np.array([[0,-ax[2],ax[1]],[ax[2],0,-ax[0]],[-ax[1],ax[0],0]]);s.rot=(np.eye(3)+np.sin(an)*K+(1-np.cos(an))*K@K)@s.rot
        for a in s.A:a.passo(t,s.pal)
        for i,a in enumerate(s.A):          # nessuno passa attraverso un altro: spalla contro spalla
            for b in s.A[i+1:]:
                e=b.p-a.p;L=np.linalg.norm(e)
                if L<.80:
                    e=e/(L+1e-6)*(.80-L)*min(1,DT*14);wa=.0 if a in(s.uno,s.due) else .5 if b not in(s.uno,s.due) else 1.;wb=.0 if b in(s.uno,s.due) else 1-wa if a not in(s.uno,s.due) else 1.;a.p=a.p-e*wa;b.p=b.p+e*wb
        s.t+=DT
    def gente(s,vic=()):
        g=[]
        for a in s.A:
            p=a.posa(s.t);pos=a.p.copy();lk={k:v for k,v in a.lk.items() if k not in('ruolo','basso')};y=a.yaw
            if a is s.por and s.t>T2+.10:
                k=(s.t-T2-.10)/.62;q,h=tuffo(min(1,k),1,1.25);u=max(0,s.t-T2-.10-.42);hh=max(.24,h-5.5*u*u);pos=pos+A(.2*min(k,1),hh,-1.9*liscio(k*.95));p=tra(p,q,liscio(k/.22));y=-90
                if k<.25:pos[1]*=liscio(k/.25);p=dict(p);b=np.array(p['bacino'])
            g.append(gioc(a.i,a.k,p,pos,y,0 if a in vic or np.linalg.norm(a.p-s.pal)<9 else 1,**lk))
        return g
def fotogrammi():
    F=[]
    # 1) telecamera TV
    a=Azione();c=a.pal.copy();z=0.
    while a.t<5.0:
        for _ in range(4):
            a.avanza();m=a.pal+A(1.2,0,0);m=A(min(m[0],46.2),0,m[2]*.55);c+=(m-c)*min(1,DT*2.6)
        fz=25.5-4.0*sm(2.4,4.0,a.t);F.append(quadro((c[0]-3.4,10.6,c[2]+24.5),(c[0]+.2,.35,c[2]-.2),fz,a.gente(),a.pal,(c[0],0,c[2]),19,rot=a.rot.tolist(),T=a.t,festa=float(sm(T3,T3+.5,a.t))))
    # 2) replay basso, al rallentatore
    b=Azione()
    while b.t<T2-.62:b.avanza()
    p0=b.due.p.copy();c=b.due.p.copy();n=0
    while b.t<T3+.25:
        r=1 if b.t<T2+.22 else 2
        for _ in range(r):b.avanza()
        n+=1;c+=(b.due.p-c)*.10;u=n/85;cam=(p0[0]+3.4+.9*u,.62+.25*u,p0[2]+3.9-.4*u);w=float(sm(T2+.10,T2+.42,b.t));mira=c+A(.35,.88,0);mira=mira+(A(51.5,1.2,-1.6)-mira)*w
        cam=np.array(cam)+(A(41.4,1.15,5.6)-np.array(cam))*w
        F.append(quadro(cam,mira,40-6*w,b.gente((b.due,b.por)),b.pal,(c[0]+2+4*w,0,c[2]-1*w),9+4*w,rot=b.rot.tolist(),T=3+n/30,fili=8.,apre=1.15,fuoco=float(np.linalg.norm(np.array(cam)-(c if w<.5 else b.por.p))),dof=.75))
    # 3) esultanza: corsa, scivolata in ginocchio, compagni che arrivano
    N=100
    for i in range(N):
        t=i/30.;ts=1.15;v=6.0;d=v*min(t,ts)+(1.9*(1-np.exp(-max(0,t-ts)*2.6)) if t>ts else 0)*1.;X=A(0,0,-9.6+d)
        P1=dict(corre_su((v*t)/(1+.37*5.5)));K=dict(ginocchia(max(0,t-ts)*.42));p=tra(P1,K,liscio((t-ts+.10)/.30));g=[gioc(0,KA,p,X,4,0,num='10',nome='FERRANDI',tag='rasato',pelle='8a5a3c',cap='0d0a09',barba=.2)]
        for j,(x0,z0,x1,z1,rit,fn,lk) in enumerate(((-4.2,-19,-1.15,-1.75,.15,corre_su,dict(num='8',tag='medio',pelle='e6b594',cap='3a2415')),(4.6,-20.5,1.25,-2.1,.25,corre_pugno,dict(num='11',tag='afro',pelle='5a3726',cap='0c0908')),(1.2,-24,.25,-3.6,.3,aereo,dict(num='6',tag='corto')))):
            D=np.hypot(x1-x0,z1-z0);s_=min(D,6.6*max(0,t+.55-rit*0));u=s_/D;e=D-s_;pp=dict(fn(s_/(1+.37*5.5)));yw=np.degrees(np.arctan2(x1-x0,z1-z0));fe=liscio((s_-D+1.0)/1.0)
            h=abs(np.sin((t+j*.3)*6.2));pp=tra(pp,salto(.15+.7*h),fe);g.append(gioc(5+j*2,KA,pp,(x0+(x1-x0)*u,.32*h*fe,z0+(z1-z0)*u),yw,0,**lk))
        g+=[gioc(1,KB,deluso2(t*.4),(-6.2,0,-12),28,1),gioc(3,KB,deluso1(t*.4),(6.6,0,-14.5),-22,1),gioc(6,KB,deluso1(t*.4+.4),(-2.8,0,-22),10,1)]
        F.append(quadro((.75-.5*t/3.3,.62+.22*t/3.3,5.0-.9*t/3.3),(.12,.98,float(X[2])*.35),37-4*t/3.3,g,(-7.5,.11,-19),(0,0,-3),10,T=6+t,festa=1.,fili=8.,apre=1.15,fuoco=float(np.linalg.norm(X-A(.6,.9,4.8))),dof=.75))
    return F
if __name__=='__main__':
    F=fotogrammi();print(len(F),'fotogrammi',flush=True)
    if sys.argv[1]=='prova':
        from gira import Motore;m=Motore(960,540)
        for i in map(int,sys.argv[2].split(',')):m.foto(F[i],f'p_{i:03d}.jpg')
    else:
        from gira import Motore;m=Motore(1280,720);k,n=map(int,sys.argv[1:3]);os.makedirs('fot',exist_ok=True)
        for i in range(k,len(F),n):m.foto(F[i],f'fot/{i:04d}.jpg')
        print('finito',k)
