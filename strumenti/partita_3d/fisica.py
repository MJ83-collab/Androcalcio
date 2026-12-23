"""Movimento con contatto vero: il piede piantato resta fermo sul prato, la palla cambia velocità solo quando viene toccata.
Regole ricavate dal video di riferimento di Marco (23/12). Tempo in secondi, spazio in metri: niente dipende dai fotogrammi."""
import copy
from regia import *
G=9.81;RP=.11
su=lambda a,b,x:liscio((x-a)/(b-a))
mix=lambda a,b,k:a+(b-a)*k
def gradi(q):return ((q+180)%360)-180
def dirz(y):y=np.radians(y);return A(np.sin(y),0,np.cos(y))
def lato(y):y=np.radians(y);return A(np.cos(y),0,-np.sin(y))      # sinistra del giocatore (x locale +)
def herm(a,b,m0,m1,u):u2=u*u;u3=u2*u;return a*(2*u3-3*u2+1)+m0*(u3-2*u2+u)+b*(-2*u3+3*u2)+m1*(u3-u2)
# piede: perno sull'avampiede. ALT = altezza della caviglia col piede piatto (1 cm dentro l'erba)
AVA,ALT=.135,.076
def cav(B,yaw,th):      # avampiede fermo in B, tallone alzato di th gradi -> caviglia
    a=np.radians(th);s,c=np.sin(a),np.cos(a);h=ALT-.012;return B+dirz(yaw)*(-AVA*c+h*s)+A(0,.012+AVA*s+h*c,0)
def ava(C,yaw):q=C+dirz(yaw)*AVA;return A(q[0],0,q[2])
class Piede:
    def __init__(s,l,C,yaw):s.l=l;s.terra=True;s.B=ava(C,yaw);s.yaw=yaw;s.th=0.;s.C=cav(s.B,yaw,0);s.c0=0.;s.rs=s.C*0;s.ths=0.;s.ys=yaw
class Atleta:
    """insegue una meta con accelerazione limitata; i passi nascono dalla velocità, i piedi si piantano nel mondo"""
    def __init__(s,i,k,x,z,meta,vmax=7.2,acc=6.,yaw=90.,v=(0,0),ruolo='',basso=0,fase=None,**lk):
        s.i,s.k,s.meta,s.vm,s.acc,s.yaw,s.ruolo,s.basso,s.lk=i,k,meta,vmax,acc,yaw,ruolo,basso,lk
        s.p=A(x,0,z);s.v=A(v[0],0,v[1]);s.a=A(0,0,0);s.fase=(i*.37)%1 if fase is None else fase;s.freq=1.;s.t=0.
        s.pi=[Piede(l,s.p+lato(yaw)*l*.12,yaw+l*7) for l in(1,-1)];s.h=.93;s.ty=s.tx=0.;s.ev=[];s.dato=[];s.sposta=A(0,0,0);s.yv=0.;s.imb=A(0,0,0);s.massa=lk.pop('massa',74+(i*5)%15);s.inc=np.zeros(3);s.vinc=np.zeros(3);s.cac=None;s.kf=1.
    # --- misure del passo
    def duty(s,sp):return mix(.62,.27,liscio((sp-.9)/3.6))
    def ciclo(s,sp):
        c=min(4.2,.72+.52*sp)
        if sp>.4:
            d=abs(gradi(np.degrees(np.arctan2(s.v[0],s.v[2]))-s.yaw));c*=mix(1,.62,su(35,100,d))
        return c
    def caccia(s):
        """corro dove la palla SARÀ: il primo punto della sua strada che riesco a raggiungere in tempo"""
        c=s.cac;B,t0,vm,off=c;i0=max(0,int((s.t-t0)*120));Q=B[i0:]+off;D=Q-s.p;D[:,1]=0;L=np.sqrt((D**2).sum(1));T=np.arange(len(Q))/120.+1/120.
        X=D-s.v*T[:,None];X[:,1]=0;ok=np.nonzero((L<=vm*T*.97+.02)&(np.sqrt((X**2).sum(1))<=.5*s.acc*.62*T*T+.05)&(B[i0:,1]<.8))[0];i=ok[0] if len(ok) else len(Q)-1
        w=s.v+(D[i]/max(T[i],.05)-s.v)*1.7;w[1]=0;n=np.linalg.norm(w);u=w/(n+1e-6);return (s.p[0]+u[0]*10,s.p[2]+u[2]*10),min(vm,n)      # tiene conto dello slancio che ho già
    def prossimo(s):return next((e for e in s.ev if e[0]>s.t-1e-9),None)
    def passo(s,dt,palla,guarda=None):
        s.t+=dt;t=s.t
        m,vd=s.meta(t,s) if s.cac is None else s.caccia();m=A(m[0],0,m[1]);e=m-s.p;L=np.linalg.norm(e);des=e/(L+1e-9)*min(vd if vd else s.vm,L*2.4);dv=des-s.v;n=np.linalg.norm(dv);sp=np.linalg.norm(s.v)
        lim=s.acc*(1.35 if des@s.v<s.v@s.v else 1)*(1 if any(q.terra for q in s.pi) else .25)       # senza piede a terra non si spinge
        acc=dv*min(1,lim*dt/(n+1e-9))/dt;s.v=s.v+acc*dt;s.p=s.p+s.v*dt+s.sposta;s.a=s.a+(acc-s.a)*min(1,dt*9);s.sposta=A(0,0,0);s.imb=s.imb*(1-min(1,dt*5))
        sp=np.linalg.norm(s.v)
        g=palla if guarda is None else guarda;b=g-s.p;yb=np.degrees(np.arctan2(b[0],b[2]));yv=np.degrees(np.arctan2(s.v[0],s.v[2])) if sp>.3 else s.yaw
        w=su(1.6,3.6,sp) if s.ruolo!='P' else 0.
        tar=yb+gradi(yv-yb)*w if (s.basso or s.ruolo) else yv if sp>1. else yb
        k=[e for e in s.ev if e[1] in('tiro','passa') and -.38<t-e[0]<.30]
        if k:tar=k[0][2]
        r=gradi(tar-s.yaw);vy=np.clip(r*6,-420,420);s.yv+=(vy-s.yv)*min(1,dt*12);s.yaw+=s.yv*dt
        s._piedi(dt,sp,t);s._bacino(dt,sp)
        al=ry(np.radians(-s.yaw))@s.a;im=ry(np.radians(-s.yaw))@s.imb;om=10.5*np.sqrt(78/s.massa)      # avanti, di lato, torsione
        tg=np.array([np.clip(al[2]*3.0,-11,20)+im[2]*45,np.clip(al[0]*3.2,-24,24)+im[0]*60,np.clip(s.yv*.05,-12,12)]);s.vinc=s.vinc+(om*om*(tg-s.inc)-2*.50*om*s.vinc)*dt;s.inc=s.inc+s.vinc*dt
        h=gradi(yb-s.yaw);h=np.clip(h,-72,72) if abs(h)<155 else 0;s.ty+=(h-s.ty)*min(1,dt*7);s.tx+=(np.clip(np.degrees(np.arctan2(1.6-g[1],np.linalg.norm(A(b[0],0,b[2]))+.15)),-25,42)-s.tx)*min(1,dt*7)
    def _piedi(s,dt,sp,t):
        D=s.duty(sp);cy=s.ciclo(sp);f=sp/cy;fermo=False
        casa=[s.p+lato(s.yaw)*q.l*(.21 if s.basso else .125)+dirz(s.yaw)*(.03 if q.l>0 else -.03) for q in s.pi]
        if sp<.55:
            err=max(max(np.linalg.norm((q.C-c)*A(1,0,1)),abs(gradi(q.yaw-q.l*8-s.yaw))/170.) for q,c in zip(s.pi,casa));f=max(f,1.35 if err>.15 else 0.)
            if err<=.15 and sp<.25 and not all(q.terra for q in s.pi):f=1.35
            if err<=.15 and all(q.terra for q in s.pi):f=0.
        # il passo si accorda col calcio: al tocco il piede d'appoggio è piantato accanto alla palla
        e=s.prossimo()
        if e and e[5] is not None and e[0]>t:f=np.clip((e[5]-s.fase)/max(dt,e[0]-t),.5*f,1.8*f)/s.kf
        elif e and e[1] in('tiro','passa') and e[0]-t<1.3 and sp>.8:
            if len(e)<6 or e[5] is None:
                fa=.085 if e[3]<0 else .585;x=s.fase+f*(e[0]-t);e[5]=round(x-fa)+fa
            f=np.clip((e[5]-s.fase)/max(dt,e[0]-t),.45*f,1.9*f)
        for q in s.ev:
            if q[1]=='tiro' and 0<=t-q[0]<.30:f*=.55
            if q[1]=='passa' and 0<=t-q[0]<.20:f*=.75
        f*=s.kf
        s.freq+=(f-s.freq)*min(1,dt*20) if not e else (f-s.freq);f=max(s.freq,1e-3) if s.freq>.02 else 0.
        s.fase+=f*dt;s.D=D
        vh=s.v/(sp+1e-9)
        for q in s.pi:
            c=(s.fase+(0 if q.l>0 else .5))%1
            if q.terra:
                if f==0.:q.th+=(0-q.th)*min(1,dt*10)
                k=c/D
                if c>=D and f>0:s._stacca(q,c);continue
                base=mix(28,62,su(1.,4.5,sp))*liscio((k-.55)/.45)*su(.3,1.,sp) if f>0 else 0.
                q.th+=(max(base,0)-q.th)*min(1,dt*(40 if q.th<0 else 30));q.C=cav(q.B,q.yaw,q.th)
            else:
                u=(c-q.c0)/(1-q.c0) if c>=q.c0 else 1.
                if c<q.c0 or u>=1:s._pianta(q);continue
                Tv=(1-q.c0)/max(f,.5);ah=min(.40,sp*D/max(f,.5)*.44)
                re=vh*ah+lato(s.yaw)*q.l*(mix(.125,.065,su(1,5,sp)) if not s.basso else mix(.21,.075,su(1.,5,sp)))+dirz(s.yaw)*(.03*q.l if sp<.5 else 0.)-s.a*.022
                re=re+lato(s.yaw)*q.l*(.075 if e and e[1] in('tiro','passa') and e[3]==-q.l and e[0]-t<.45 else 0.);r=herm(q.rs,re,-s.v*Tv*.20,-s.v*Tv*.16,u);H=mix(.05,.40,su(.8,5.6,sp));bell=u*(1-u)**1.6/.177
                y=mix(q.ys_,ALT+.012,liscio(u))+H*bell;q.C=s.p+A(r[0],y,r[2])
                pk=mix(12,72,su(.8,5,sp));q.th=mix(q.ths,pk,liscio(u/.35)) if u<.35 else mix(pk,-9 if sp>1 else 0,liscio((u-.35)/.60))
                q.yaw=q.ys+gradi(s.yaw+q.l*7-q.ys)*liscio(u)
    def _stacca(s,q,c):q.terra=False;q.c0=c;q.rs=(q.C-s.p)*A(1,0,1);q.ys_=q.C[1];q.ths=q.th;q.ys=q.yaw
    def _pianta(s,q):q.terra=True;q.B=ava(q.C,q.yaw);q.th=min(0.,q.th)*.6;q.C=cav(q.B,q.yaw,max(q.th,0));q.dt=0
    def anca(s,q,h):return s.p+lato(s.yaw)*q.l*abs(O['anca'][0])+A(0,h+O['anca'][1]-O['bacino'][1],0)+s.bx
    def _bacino(s,dt,sp):
        D=s.D;c=s.fase%.5;r=su(1.6,4.5,sp);on=su(.2,1.,sp)
        s.bx=dirz(s.yaw)*(-.05*bool(s.basso)*(1-r))+s.a*(.006)+s.imb*.4
        ht=mix(.950 if not s.basso else .79,.872 if not s.basso else .855,r)+on*(mix(.012,-.034,r)*np.cos(4*np.pi*(c-D/2)))-min(.07,np.linalg.norm(s.a)*.007)
        for e in s.ev:
            if e[1]=='tiro':ht-=.045*su(-.22,-.04,s.t-e[0])*(1-su(.06,.24,s.t-e[0]))
        s.h+=(ht-s.h)*min(1,dt*22)
        for q in s.pi:      # la gamba ha una lunghezza: prima si alza il tallone, poi scende il bacino, alla fine si stacca il piede
            if not q.terra:continue
            for _ in range(30):
                an=s.anca(q,s.h);d=np.linalg.norm(q.C-an)
                if d<.866:break
                if q.th<66:q.th=max(q.th,0)+2.5;q.C=cav(q.B,q.yaw,q.th)
                else:break
            d=q.C-an;o=np.hypot(d[0],d[2])
            if np.linalg.norm(d)>.868:
                y=np.sqrt(max(.868**2-o*o,.30))+q.C[1]-(O['anca'][1]-O['bacino'][1])
                if s.h-y<.055 or sp<1:s.h=max(y,.70)
                elif sp>1 and (s.fase+(0 if q.l>0 else .5))%1>s.D*.4:s._stacca(q,(s.fase+(0 if q.l>0 else .5))%1)
                else:s.h=max(y,.76)
    # --- eventi sulla palla
    def contatto(s,e,palla):
        """dove sta la caviglia nell'istante del tocco: la scarpa è appoggiata alla palla"""
        t,tipo,dr,l=e[:4];d=dirz(dr)
        if tipo=='tiro':return palla-d*.155+A(0,.085,0)-lato(dr)*l*.02,d*.55+A(0,-.80,0)
        if tipo=='passa':return palla-d*(RP+.052)-dirz(s.yaw)*.05+A(0,-.012,0),dirz(s.yaw-l*-62)*1.+A(0,-.03,0)
        return palla-d*(RP+.155)+A(0,.006,0),d*.96+A(0,-.24,0)
    def posa(s,palla=None):
        t=s.t;sp=np.linalg.norm(s.v);r=su(1.6,4.5,sp);on=su(.2,1.2,sp);c=s.fase%1;o=np.cos(2*np.pi*(c-.86))*on;inv=ry(np.radians(-s.yaw));R=lambda w:inv@w
        acf,acl,tw=s.inc;mo=np.clip(s.vinc*.0011,-.11,.11);av=R(s.v);par=su(35,95,abs(gradi(np.degrees(np.arctan2(s.v[0],s.v[2]))-s.yaw))) if sp>.5 else 0
        br=sin(t*.28+s.i*.31);r_=r*(1-par);bas=float(bool(s.basso))*(1-r)
        am=mix(.17,.40,r_);f=lambda q:.5+.5*q
        P=dict(bacino=R(s.bx)+A(0,s.h,0),rbacino=[4+11*r_+14*bas+.45*acf,9*o*mix(.7,1,r_),2.2*o-.35*acl],rbusto=[7+19*r_+9*bas+.85*acf+1.1*br,-16*o*mix(.6,1,r_)-tw,-1.5*o-.95*acl],ciglia=.3)
        for n,l,oo in(('S',1,-o),('D',-1,o)):      # braccio opposto alla gamba, gomito piegato in corsa
            k=f(oo);P['mano'+n]=[l*(mix(.31,.32,r_)-.12*r_*k+.13*bas+.10*abs(acl)/22),mix(.955,1.03,r_)+.30*r_*k+.08*bas+.012*br+.10*abs(acl)/22,mix(.10,-.15,r_)+(am*1.18*(k if r_>.5 else k-.35))+.16*bas]
            P['mano'+n]=[P['mano'+n][0]-mo[1]*1.2+l*.04*abs(acl)/20,P['mano'+n][1]+.05*r_*0-mo[0]*l*.0,P['mano'+n][2]-mo[0]*1.6]
            P['gomito'+n]=[l*mix(.55,.5,r_),-.3,-1];P['m'+n]='pugno'
        rb=P['rbusto'];P['rtesta']=[s.tx-8-rb[0]*.45,s.ty*.80,rb[2]*-.35];rb[1]+=s.ty*.18
        W=[[q.C,dirz(q.yaw)*np.cos(np.radians(q.th))+A(0,-np.sin(np.radians(q.th)),0)] for q in s.pi]
        for e in s.ev:
            tc,tipo,dr,l=e[:4];x=t-tc;j=0 if l>0 else 1;pb=e[4]
            if pb is None or abs(x)>.7:continue
            C0,d0=s.contatto(e,pb)
            if tipo=='tocco':
                w=su(-.15,-.015,x)*(1-su(.02,.16,x));tg=C0+dirz(dr)*max(0,x)*3.2+dirz(dr)*min(0,x)*1.6;W[j][0]=mix(W[j][0],tg,w);W[j][1]=mix(W[j][1],d0,w)
            else:
                ti=tipo=='tiro';F,Sx=dirz(dr),lato(dr)*l;hip=s.p
                V=[(-.30,W[j][0],W[j][1]),(-.17 if ti else -.15,hip-F*(.55 if ti else .34)+Sx*.17+A(0,.56 if ti else .27,0),F*.1+A(0,-1,0) if ti else d0+A(0,-.4,0)),(-.055,C0-F*(.50 if ti else .24)+Sx*.05+A(0,.14 if ti else .06,0),F*.2+A(0,-1,0) if ti else d0),
                   (0.,C0,d0),(.035,C0+F*(.36 if ti else .20)+A(0,.10 if ti else .03,0),F*.75+A(0,-.66,0) if ti else d0),(.13 if ti else .11,hip+F*(.68 if ti else .50)-Sx*(.02 if ti else .0)+A(0,.62 if ti else .30,0),F*.95+A(0,-.1,0) if ti else d0+F*.3),(.24 if ti else .20,hip+F*(.52 if ti else .40)-Sx*(-.02 if ti else .02)+A(0,.74 if ti else .28,0),F*.8+A(0,-.4,0)),(.44 if ti else .34,W[j][0],W[j][1])]
                if V[0][0]<x<V[-1][0]:
                    T=[q[0] for q in V];a=max(i for i in range(len(V)-1) if T[i]<=x);u=(x-T[a])/(T[a+1]-T[a])      # curva continua anche in velocità
                    for m_ in(1,2):
                        pt=[q[m_] for q in V];tn=lambda i:(pt[min(i+1,7)]-pt[max(i-1,0)])/(T[min(i+1,7)]-T[max(i-1,0)])*(T[a+1]-T[a])*(.0 if i in(0,7) else 1);W[j][m_-1]=herm(pt[a],pt[a+1],tn(a),tn(a+1),u)
                K=chiavi(TIRO if ti else PASSA,min(1,max(0,.6+x/(.80 if ti else .62))));w=su(-.34,-.18,x)*(1-su(.26,.52,x))
                if l>0:K=specchio(K)
                for n in('rbacino','rbusto','manoS','manoD','gomitoS','gomitoD'):P[n]=[mix(a_,b_,w) for a_,b_ in zip(P[n],K[n])]
                P['rtesta']=[mix(P['rtesta'][0],s.tx-4,w),P['rtesta'][1],0]
        if palla is not None:      # la scarpa non entra mai nella palla: si ferma sulla sua superficie
            for w,q in zip(W,s.pi):
                h=A(w[1][0],0,w[1][2]);h=h/(np.linalg.norm(h)+1e-6) if np.linalg.norm(h)>.15 else dirz(q.yaw);T=w[0]+A(0,-.03,0)-h*.03;B=w[0]+w[1]/np.linalg.norm(w[1])*.13+A(0,-.03,0);k=np.clip((palla-T)@(B-T)/((B-T)@(B-T)),0,1);e=T+(B-T)*k-palla;L=np.linalg.norm(e);m=RP+.043
                if L<m:
                    e=e*A(1,.15,1);w[0]=w[0]+e/(np.linalg.norm(e)+1e-6)*(m-L)
        for n,(C,d) in zip('SD',W):
            C=C.copy();C[1]=max(C[1],ALT*.93);P['piede'+n]=R(C-s.p);P['punta'+n]=R(d);P['ginocchio'+n]=[(.10+.16*bas)*(1 if n=='S' else -1),0,1]
        s.W=W;return P
def specchio(P):
    o={}
    for k,v in P.items():
        k2=k[:-1]+('D' if k[-1]=='S' else 'S') if k[-1] in'SD' and k[:-1] in('mano','gomito','piede','punta','ginocchio','palmo','dir','m') else k
        o[k2]=v if isinstance(v,(str,float,int)) else [v[0],-v[1],-v[2]] if k in('rbacino','rbusto','rtesta','corpo') else [-v[0],v[1],v[2]]
    return o
class Palla:
    """0,43 kg. Appena calciata striscia (attrito forte) finché il giro raggiunge la velocità; poi rotola e rallenta piano.
    In volo: peso, aria, effetto. Al rimbalzo perde energia e scambia giro con velocità. In porta la ferma la rete."""
    ROT,STR=1.9,4.8
    def __init__(s,x,z):s.p=A(x,RP,z);s.v=A(0,0,0);s.w=A(0,0,0);s.rot=np.eye(3);s.rete=[0.,0.,0.,0.]
    def passo(s,dt):
        up=A(0,1.,0)
        if s.p[1]<=RP+1e-4 and abs(s.v[1])<.30:
            s.p[1]=RP;s.v[1]=0;sl=s.v+np.cross(s.w,-up*RP);n=np.linalg.norm(sl)      # velocità del punto che tocca l'erba
            if n>.12:f=-sl/n*min(s.STR,n/dt/3.5);s.v=s.v+f*dt;s.w=s.w+np.cross(-up*RP,f)*(1.5/(RP*RP))*dt
            else:h=np.linalg.norm(s.v);s.v=s.v*max(0,1-s.ROT*dt/(h+1e-9));s.w=np.cross(up,s.v)/RP
        else:
            sp=np.linalg.norm(s.v);cd=mix(.0145,.0065,su(9,17,sp));s.v=s.v+(A(0,-G,0)-s.v*sp*cd+np.cross(s.w,s.v)*.0055)*dt;s.w=s.w*(1-.12*dt)
        s.p=s.p+s.v*dt
        if s.p[1]<RP:
            s.p[1]=RP
            if s.v[1]<-.30:
                J=1.62*-s.v[1];sl=(s.v+np.cross(s.w,-up*RP))*A(1,0,1);n=np.linalg.norm(sl);f=-sl/(n+1e-9)*min(.55*J,n/3.5);s.v=A(s.v[0]+f[0],-s.v[1]*.62,s.v[2]+f[2]);s.w=s.w+np.cross(-up*RP,f)*(1.5/(RP*RP))
            else:s.v[1]=0.
        fondo=lambda y:53.42+.95*min(1,max(0,(2.3-y)/2.0))
        if s.p[0]>52.5 and abs(s.p[2])<3.8:
            x=s.p[0]+RP-fondo(s.p[1])
            if x>0:s.v=s.v+A(-x*380-s.v[0]*11,-s.v[1]*4,-s.v[2]*8)*dt;s.v[0]=max(s.v[0],-2.0);s.w=s.w*(1-4*dt)
            s.rete=[s.p[0]+RP,s.p[1],s.p[2],max(0.,x)]
            for sg in(-1,1):
                if sg*s.p[2]>3.66-RP:s.v[2]*=-.2;s.p[2]=sg*(3.66-RP)
        n=np.linalg.norm(s.w)
        if n>1e-3:
            k=s.w/n;an=n*dt;K=np.array([[0,-k[2],k[1]],[k[2],0,-k[0]],[-k[1],k[0],0]]);s.rot=(np.eye(3)+np.sin(an)*K+(1-np.cos(an))*K@K)@s.rot
    def _dove(s,v,w,tau):
        b=copy.copy(s);b.p=s.p.copy();b.v=v.copy();b.w=w.copy();b.rete=[0.]*4
        for _ in range(int(round(tau*120))):b.passo(1/120.)
        return b.p
    def verso(s,q,tau,vy=0.,giro=.55):
        """rasoterra: cerco la spinta giusta provando la palla vera, attrito compreso"""
        d=(q-s.p)*A(1,0,1);v=d/tau*1.15
        for _ in range(9):
            w=np.cross(A(0,1.,0),v)/RP*giro;e=(q-s._dove(v+A(0,vy,0),w,tau))*A(1,0,1);v=v+e/tau
            if np.linalg.norm(e)<.002:break
        s.v=v+A(0,vy,0);s.w=np.cross(A(0,1.,0),v)/RP*giro
    def tira(s,q,tau,giro):
        v=(q-s.p)/tau+A(0,.5*G*tau,0)
        for _ in range(14):v=v+(q-s._dove(v,giro,tau))/tau*.9
        s.v=v;s.w=giro.copy()
