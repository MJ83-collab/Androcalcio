"""Movimento con contatto vero: il piede piantato resta fermo sul prato, la palla cambia velocità solo quando viene toccata.
Regole ricavate dal video di riferimento di Marco (23/12). Tempo in secondi, spazio in metri: niente dipende dai fotogrammi."""
import copy
from regia import *
from articola import *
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
        s.pi=[Piede(l,s.p+lato(yaw)*l*.12,yaw+l*7) for l in(1,-1)];s.h=.93;s.ty=s.tx=0.;s.ev=[];s.dato=[];s.sposta=A(0,0,0);s.yv=0.;s.imb=A(0,0,0);s.massa=lk.pop('massa',74+(i*5)%15);s.inc=np.zeros(3);s.vinc=np.zeros(3);s.cac=None;s.kf=1.;s.salto=None;s.finta=None;s.giro=None;s.assorbe=-9.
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
        s.t+=dt;t=s.t;s.palla=palla
        if s.salto and s.in_volo(dt):return
        m,vd=s.meta(t,s) if s.cac is None else s.caccia();m=A(m[0],0,m[1]);e=m-s.p;L=np.linalg.norm(e);des=e/(L+1e-9)*min(vd if vd else s.vm,L*2.4);dv=des-s.v;n=np.linalg.norm(dv);sp=np.linalg.norm(s.v)
        lim=s.acc*(1.35 if des@s.v<s.v@s.v else 1)*(1 if any(q.terra for q in s.pi) else .25)       # senza piede a terra non si spinge
        acc=dv*min(1,lim*dt/(n+1e-9))/dt;s.v=s.v+acc*dt;s.p=s.p+s.v*dt+s.sposta;s.a=s.a+(acc-s.a)*min(1,dt*9);s.sposta=A(0,0,0);s.imb=s.imb*(1-min(1,dt*5))
        sp=np.linalg.norm(s.v)
        g=palla if guarda is None else guarda;b=g-s.p;yb=np.degrees(np.arctan2(b[0],b[2]));yv=np.degrees(np.arctan2(s.v[0],s.v[2])) if sp>.3 else s.yaw
        w=su(1.6,3.6,sp) if s.ruolo!='P' else 0.
        tar=yb+gradi(yv-yb)*w if (s.basso or s.ruolo) else yv if sp>1. else yb
        k=[e for e in s.ev if e[1] in('tiro','passa') and -.38<t-e[0]<.30 and not s.salto]
        if k:tar=k[0][2]
        if s.giro:      # veronica: il corpo gira su se stesso attorno alla palla
            u=(t-s.giro[0])/s.giro[1]
            if u<1:tar=s.giro[3]+s.giro[2]*liscio(max(0,u));s.yaw=tar;s.yv=0.
            else:s.giro=None
        r=gradi(tar-s.yaw);vy=np.clip(r*6,-420,420);s.yv+=(vy-s.yv)*min(1,dt*12);s.yaw+=s.yv*dt
        s._piedi(dt,sp,t);s._bacino(dt,sp)
        al=ry(np.radians(-s.yaw))@s.a;im=ry(np.radians(-s.yaw))@s.imb;om=10.5*np.sqrt(78/s.massa)      # avanti, di lato, torsione
        tg=np.array([np.clip(al[2]*3.0,-11,20)+im[2]*45,np.clip(al[0]*3.2,-24,24)+im[0]*60,np.clip(s.yv*.05,-12,12)]);s.vinc=s.vinc+(om*om*(tg-s.inc)-2*.50*om*s.vinc)*dt;s.inc=s.inc+s.vinc*dt
        h=gradi(yb-s.yaw);h=np.clip(h,-72,72) if abs(h)<155 else 0;s.ty+=(h-s.ty)*min(1,dt*7);s.tx+=(np.clip(np.degrees(np.arctan2(1.6-g[1],np.linalg.norm(A(b[0],0,b[2]))+.15)),-25,42)-s.tx)*min(1,dt*7)
    def in_volo(s,dt):
        """caricamento a terra, stacco, volo, caduta. salto=[stacco, velocità in su, tabella, tocco, piede, rovesciata, atterraggio]"""
        t0,vy,T,tc,l,rov,ta=s.salto[:7];x=s.t-t0
        if x<-.30 or (x>ta+.02 and not rov):
            if x>ta:
                s.salto=None;s.assorbe=s.t
                for q in s.pi:C=s.p+lato(s.yaw)*q.l*.15+dirz(s.yaw)*(.06 if q.l>0 else -.06);s_=Piede(q.l,A(C[0],0,C[2]),s.yaw);q.terra=True;q.B=s_.B;q.yaw=s_.yaw;q.th=20.;q.C=cav(q.B,q.yaw,q.th)
                s.fase=round(s.fase)+.05
            return False
        fr=(9. if x<0 else 0.) if not rov or x<ta else 5.;n=np.linalg.norm(s.v);s.v=s.v*max(0,1-fr*dt/(n+1e-9));s.p=s.p+s.v*dt;s.a=s.a*0.;r=gradi(s.salto[7]-s.yaw);s.yaw+=np.clip(r*8,-500,500)*dt if x<0 else 0.;return True
    def posa_volo(s):
        t0,vy,T,tc,l,rov,ta=s.salto[:7];x=s.t-t0;h0=.90;P=T(x,1 if l<0 else -1);R=lambda w:ry(np.radians(-s.yaw))@w
        if x<0:y=h0-.20*su(-.26,-.10,x)*(1-su(-.10,0,x))
        elif x<ta:y=h0+vy*x-.5*G*x*x
        else:y=.165+.02*np.exp(-(x-ta)*9)*np.cos((x-ta)*24) if rov else h0
        y=max(y,.16);pos=s.p+A(0,y,0);k=su(-.30,-.20,x);Gm=rot(nan(P['corpo']));W0=getattr(s,'W',None)
        if k<1 and getattr(s,'P0',None) is not None:
            q=dict(s.P0);h=nan(q['bacino'])
            for n in('piedeS','piedeD','manoS','manoD','bacino'):q[n]=nan(q[n])-h
            P=tra(q,P,k)
        if x<.06 and W0 is not None:      # i piedi spingono finché toccano terra
            for j,n in enumerate('SD'):
                te=(-.06 if (n=='S')==(l<0) else .0) if rov else 0.;w=1-su(te-.02,te+.06,x)
                if w>0:C=s.pi[j].C+A(0,.09*su(te-.10,te,x),0);d=dirz(s.pi[j].yaw)+A(0,-1.1*su(te-.10,te,x),0);P['piede'+n]=mix(nan(P['piede'+n]),Gm.T@R(C-pos),w);P['punta'+n]=mix(nan(P['punta'+n]),Gm.T@R(d),w);P['ginocchio'+n]=nan(P['ginocchio'+n])
        e=next((e for e in s.ev if abs(e[0]-(t0+tc))<.02),None)
        if e is not None and e[4] is not None and rov:      # la scarpa arriva sulla palla vera
            w=float(np.exp(-((x-tc)/.05)**2));n='D' if l<0 else 'S';F=dirz(e[2]);tg=Gm.T@R(e[4]-F*.10-A(0,.13,0)-pos);d=tg-P['piede'+n];L=np.linalg.norm(d);s.corr=L if abs(x-tc)<.006 else getattr(s,'corr',0);P['piede'+n]=P['piede'+n]+d*min(1,.30/(L+1e-6))*w
        if not rov or x<ta-.12:
            for n in'SD':
                f_=Gm@nan(P['piede'+n])+A(0,y,0)
                if f_[1]<ALT:f_[1]=ALT;P['piede'+n]=Gm.T@(f_-A(0,y,0));P['punta'+n]=nan(P['punta'+n])*A(1,.2,1)
        if rov and x>ta-.12:
            for n in'SD':
                w_=Gm@nan(P['mano'+n])+A(0,y,0)
                if w_[1]<.05:w_[1]=.05;P['mano'+n]=Gm.T@(w_-A(0,y,0))
                f_=Gm@nan(P['piede'+n])+A(0,y,0)
                if f_[1]<.08:f_[1]=.08;P['piede'+n]=Gm.T@(f_-A(0,y,0))
        return P,pos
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
            if q[1]=='tiro' and 0<=t-q[0]<.30:f*=.85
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
                re=re+lato(s.yaw)*q.l*(.075 if e and e[1] in('tiro','passa') and e[3]==-q.l and e[0]-t<.45 else 0.);r=herm(q.rs,re,-s.v*Tv*.20,-s.v*Tv*.16,u);H=mix(.05,.40,su(.8,5.6,sp))
                if s.finta and s.finta[0]<t<s.finta[1]:F_=dirz(s.yaw);S_=lato(s.yaw)*q.l;pb=s.palla-s.p;w_=su(.02,.30,u)*(1-su(.72,.97,u))*(1-su(.85,1.15,np.hypot(pb[0],pb[2])));al=np.radians(mix(-75,100,liscio((u-.10)/.70)));r=mix(r,pb+(F_*np.cos(al)+S_*np.sin(al))*.30-F_*.10,w_);H=.17
                bell=u*(1-u)**1.6/.177
                y=mix(q.ys_,ALT+.012,liscio(u))+H*bell;q.C=s.p+A(r[0],y,r[2])
                pk=mix(12,72,su(.8,5,sp));q.th=mix(q.ths,pk,liscio(u/.35)) if u<.35 else mix(pk,-9 if sp>1 else 0,liscio((u-.35)/.60))
                q.yaw=q.ys+gradi(s.yaw+q.l*7-q.ys)*liscio(u);q.yaw=s.yaw+q.l*7+np.clip(gradi(q.yaw-s.yaw-q.l*7),-28,28)
    def _stacca(s,q,c):q.terra=False;q.c0=c;q.rs=(q.C-s.p)*A(1,0,1);q.ys_=q.C[1];q.ths=q.th;q.ys=q.yaw
    def _pianta(s,q):q.terra=True;q.B=ava(q.C,q.yaw);q.th=min(0.,q.th)*.6;q.C=cav(q.B,q.yaw,max(q.th,0));q.dt=0
    def anca(s,q,h):return s.p+lato(s.yaw)*q.l*abs(O['anca'][0])+A(0,h+O['anca'][1]-O['bacino'][1],0)+s.bx
    def _bacino(s,dt,sp):
        D=s.D;c=s.fase%.5;r=su(1.6,4.5,sp);on=su(.2,1.,sp)
        s.bx=dirz(s.yaw)*(-.05*bool(s.basso)*(1-r))+s.a*(.006)+s.imb*.4
        ht=mix(.950 if not s.basso else .79,.872 if not s.basso else .855,r)+on*(mix(.012,-.034,r)*np.cos(4*np.pi*(c-D/2)))-min(.07,np.linalg.norm(s.a)*.007)
        if s.finta and s.finta[0]<s.t<s.finta[1]:ht-=.085
        ht-=.15*np.exp(-((s.t-s.assorbe-.09)/.10)**2)
        for e in s.ev:
            if e[1]=='tiro':ht-=.030*su(-.24,-.05,s.t-e[0])*(1-su(.06,.24,s.t-e[0]))
        s.h+=(ht-s.h)*min(1,dt*22)
        for q in s.pi:      # la gamba ha una lunghezza: prima si alza il tallone, poi scende il bacino, alla fine si stacca il piede
            if not q.terra:continue
            ec=gradi(q.yaw-s.yaw-q.l*6);
            if abs(ec)>30:q.yaw-=np.sign(ec)*(abs(ec)-30);q.C=cav(q.B,q.yaw,q.th)
            for _ in range(24):
                an=s.anca(q,s.h);po=dirz(s.yaw+gradi(q.yaw-s.yaw)*.7);k_,_,_=ik(an,q.C,L1,L2,po);t_=k_-q.C;do=np.degrees(np.arctan2(t_@dirz(q.yaw),t_[1]))+q.th*0.
                if do-max(q.th,0)<24 or q.th>60:break
                q.th=max(q.th,0)+2.;q.C=cav(q.B,q.yaw,q.th)
            for _ in range(30):
                an=s.anca(q,s.h);d=np.linalg.norm(q.C-an);ind=(an-q.C)@(s.v/(sp+1e-9)) if sp>1.5 else 0.
                if sp>1. and (q.C-an)@lato(s.yaw)*q.l<-.30:s._stacca(q,(s.fase+(0 if q.l>0 else .5))%1);break
                if ind>.50 and q.th>25:s._stacca(q,(s.fase+(0 if q.l>0 else .5))%1);break
                if d<.866:break
                if q.th<66:q.th=max(q.th,0)+2.5;q.C=cav(q.B,q.yaw,q.th)
                else:break
            d=q.C-an;o=np.hypot(d[0],d[2])
            if q.terra and np.linalg.norm(d)>.868:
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
        BR={}
        for n,l in(('S',1),('D',-1)):      # braccia ad angoli: oscillano dalla spalla e tengono il gomito piegato
            a=corsa_braccia(c,r_,on,bas,l);a[0]+=-mo[0]*170;a[1]+=np.clip(-acl*l,0,24)*1.5+abs(acl)*.5+np.clip(s.imb@s.imb*900,0,30);BR[n]=a;P['m'+n]='pugno'
        if s.finta and s.finta[0]-.1<t<s.finta[1]+.1:      # il busto finge di andare dalla parte del piede che gira
            w=su(s.finta[0]-.1,s.finta[0]+.1,t)*(1-su(s.finta[1]-.05,s.finta[1]+.1,t));z=np.sin(2*np.pi*(c-.55))*w;P['rbusto'][2]+=15*z;P['rbusto'][1]+=-14*z;P['rbacino'][2]+=6*z;P['rbusto'][0]+=7*w
            for n,l in(('S',1),('D',-1)):BR[n]=[mix(a_,b_,w) for a_,b_ in zip(BR[n],[8-22*z*l,46,10,48])]
        rb=P['rbusto'];P['rtesta']=[s.tx-8-rb[0]*.45,s.ty*.80,rb[2]*-.35];rb[1]+=s.ty*.18
        cal=None;W=[[q.C,dirz(q.yaw)*np.cos(np.radians(q.th))+A(0,-np.sin(np.radians(q.th)),0)] for q in s.pi]
        for e in s.ev:
            tc,tipo,dr,l=e[:4];x=t-tc;j=0 if l>0 else 1;pb=e[4]
            if pb is None or abs(x)>.7:continue
            C0,d0=s.contatto(e,pb)
            if tipo=='tocco':
                w=su(-.15,-.015,x)*(1-su(.02,.16,x));tg=C0+dirz(dr)*max(0,x)*3.2+dirz(dr)*min(0,x)*1.6;W[j][0]=mix(W[j][0],tg,w);W[j][1]=mix(W[j][1],d0,w)
            else:
                w=su(-.36,-.20,x)*(1-su(.26,.46,x))
                if w<=0:continue
                v=misto(COLLO if tipo=='tiro' else PIATTO,x,alto=np.clip((pb[1]-.16)/.62,0,1),indietro=e[6] if len(e)>6 and isinstance(e[6],float) else 0.);sp_=1 if l<0 else -1      # tabella scritta per il destro
                bb=[v['bac'][0],v['bac'][1]*sp_,v['bac'][2]*sp_];bu=[v['bus'][0],v['bus'][1]*sp_,v['bus'][2]*sp_];P['rbacino']=[mix(a_,b_,w) for a_,b_ in zip(P['rbacino'],bb)];P['rbusto']=[mix(a_,b_,w) for a_,b_ in zip(P['rbusto'],bu)];P['rtesta']=[mix(P['rtesta'][0],s.tx-6,w),P['rtesta'][1]*(1-w),0]
                nk,no=('D','S') if l<0 else ('S','D')
                BR[no]=[mix(a_,b_,w) for a_,b_ in zip(BR[no],v['bo'])];BR[nk]=[mix(a_,b_,w) for a_,b_ in zip(BR[nk],v['bs'])];v0=misto(COLLO if tipo=='tiro' else PIATTO,0.,alto=np.clip((pb[1]-.16)/.62,0,1),indietro=e[6] if len(e)>6 and isinstance(e[6],float) else 0.);cal=(j,nk,v['gam'],w,C0,d0,x,v0,sp_)
        if palla is not None:      # la scarpa non entra mai nella palla: si ferma sulla sua superficie
            for w,q in zip(W,s.pi):
                h=A(w[1][0],0,w[1][2]);h=h/(np.linalg.norm(h)+1e-6) if np.linalg.norm(h)>.15 else dirz(q.yaw);T=w[0]+A(0,-.03,0)-h*.03;B=w[0]+w[1]/np.linalg.norm(w[1])*.13+A(0,-.03,0);k=np.clip((palla-T)@(B-T)/((B-T)@(B-T)),0,1);e=T+(B-T)*k-palla;L=np.linalg.norm(e);m=RP+.043
                if L<m:
                    e=e*A(1,.15,1);w[0]=w[0]+e/(np.linalg.norm(e)+1e-6)*(m-L)
        for n,(C,d) in zip('SD',W):
            C=C.copy();C[1]=max(C[1],ALT*.93);P['piede'+n]=R(C-s.p);P['punta'+n]=R(d);v_=R(d);v_=nz(A(v_[0],0,v_[2]))*.75 if np.hypot(v_[0],v_[2])>.2 else A(0,0,.75);P['ginocchio'+n]=v_+A((.07+.10*bas)*(1 if n=='S' else -1),0,.6)
        if cal:      # la gamba passa dalla corsa al calcio girando le articolazioni, mai trascinando il piede
            j,nk,ga,w,C0,d0,x,v0,sp_=cal;Q=dict(bacino=P['bacino'],rbacino=[v0['bac'][0],v0['bac'][1]*sp_,v0['bac'][2]*sp_]);gamba(Q,nk,v0['gam'])      # quanto manca al piede, calcolato sull'istante del tocco: correzione larga e dolce
            Ra,ga_,ca_,_=leggi_gamba(P,nk);Rb,gb,cb=gamba_R(P,nk,ga);metti_gamba(P,nk,slerp(Ra,Rb,w),mix(ga_,gb,w),mix(ca_,cb,w));k=float(np.exp(-(x/(.13 if x<0 else .09))**2));e_=R(C0-s.p+s.v*x)-Q['piede'+nk];s.manca=e_;n_=np.linalg.norm(e_);s.corr=n_ if abs(x)<.006 else getattr(s,'corr',0)
            P['piede'+nk]=P['piede'+nk]+e_*min(1,.45/(n_+1e-6))*k;P['punta'+nk]=nz(mix(nan(P['punta'+nk]),nz(R(d0)),k*.6));W[j][0]=s.p+inv.T@P['piede'+nk];W[j][1]=inv.T@P['punta'+nk]
        for n in'SD':braccio(P,n,BR[n])
        for n in'SD':      # ultimo passaggio: nessuna caviglia oltre i limiti umani
            Rt,gi,ca,la=leggi_gamba(P,n);l=1 if n=='S' else -1;c2=np.clip(ca,-26,54);l2=np.clip(gradi(la)*l,-16,30)*l if abs(gradi(la))<120 else 0.
            if c2!=ca or l2!=la:Rs=Rt@rx(np.radians(gi));P['punta'+n]=Rs@rx(np.radians(c2))@ry(np.radians(l2))@AV
        s.W=W;s.P0=P;return P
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
