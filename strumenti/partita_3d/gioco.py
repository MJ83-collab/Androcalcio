"""Azioni guidate dalla palla libera. Il copione dice CHI tocca e CHE tocco fa; dove e quando lo decide la fisica."""
import sys,os
from fisica import *
DT=1/120.
src=open('/home/claude/androcalcio/strumenti/intro_hd/filmato.py').read();_a=src.index('def tuffo');exec(src[_a:src.index('def linee_area')])
ang=lambda d:float(np.degrees(np.arctan2(d[0],d[2])))
va=lambda x,z,v:(lambda t,a:((x,z),v))
def guardia(chi,dx,dz,v,rit=.25,da=0.,prima=None):      # marcatura con un attimo di ritardo
    def f(t,a):
        if t<da:return (prima or (a.p[0],a.p[2])),2.4
        q=chi.storia[max(0,len(chi.storia)-1-int(rit/DT))] if chi.storia else chi.p;return (q[0]+dx,q[2]+dz),v
    return f
def verso_palla(p,B,i):
    """da che parte arrivo sulla palla: di fronte se mi viene incontro, da dietro se scappa"""
    i=min(i+10,len(B)-2);e=(B[i]-p)*A(1,0,1);e=e/(np.linalg.norm(e)+1e-6);v=(B[i+1]-B[i])*A(1,0,1)*120;n=np.linalg.norm(v);vh=v/(n+1e-6);d=e+vh*max(0,vh@e)*1.2*min(1,n/4);return d/(np.linalg.norm(d)+1e-6)
class Partita:
    def __init__(s,G,palla,copione,por=None,dopo=None,rit_por=.17):
        s.t=0.;s.A=G;s.pal=palla;s.cop=list(copione);s.por=por;s.dopo=dopo or {};s.att=None;s.fatti=[];s.tf=None;s.rit_por=rit_por;s.parata=None;s.scelte=[]
        for a in G:a.storia=[]
        s.passa_a(0.)
    def passa_a(s,t):
        if s.att:
            a=s.att['chi'];a.cac=None;a.kf=1.
            if a in s.dopo:a.meta=s.dopo[a]
        s.att=s.cop.pop(0) if s.cop else None
        if s.att:s.att['da']=t+s.att.get('rit',0.);s.att['pronto']=False
    def strada(s,n):
        b=copy.copy(s.pal);b.p=b.p.copy();b.v=b.v.copy();b.w=b.w.copy();b.rot=b.rot.copy();b.rete=[0.]*4;R=[]
        for _ in range(n):b.passo(DT);R.append(b.p.copy())
        return np.array(R)
    def prepara(s):
        """provo più falcate e tutti e due i piedi; tengo l'incontro migliore fra piede e palla"""
        o=s.att;a=o['chi'];N=int(o.get('max',2.6)/DT);B=s.strada(N+60);tipo=o['tipo'];calcio=tipo!='tocco';best=None
        D=lambda p,q:o['q'](p) if callable(o.get('q')) else o['q']
        for l in o.get('piedi',(-1,1)):
            for kf,fv in((1.,1.),(.90,1.),(1.10,1.),(.80,1.),(1.22,1.),(1.,.85),(1.12,.85),(.9,.85)):
                b=copy.copy(a);b.pi=copy.deepcopy(a.pi);b.ev=[];b.kf=kf;b.storia=[]
                mir=o['dir'] if 'dir' in o else ang(np.array(o['q'])*A(1,0,1)-s.pal.p*A(1,0,1)-s.pal.v*A(1,0,1)*.8)
                fr=(dirz(mir),lato(mir)) if calcio else None;vm=o.get('vm',6.4)*fv
                if calcio:b.cac=(B,b.t,vm,-fr[0]*.36-fr[1]*l*.19)
                for i in range(N):
                    if not calcio:
                        d=verso_palla(b.p,B,i);b.cac=(B,a.t,vm,-d*.60-lato(ang(d))*l*.09)
                    b.passo(DT,B[i]);g=B[i];ph=b.fase%1
                    if i<(14 if not calcio else 24):continue
                    e=g-b.p
                    if calcio:
                        fo=((ph-(.085 if l<0 else .585)+.5)%1)-.5;x,y=e@fr[0],e@fr[1]*l;hy=abs(g[1]-o.get('alta',RP));c=((x-.36)/.12)**2+((y-.19)/.07)**2+(fo/.06)**2+(hy/.16)**2
                    else:
                        c0=(ph+(0 if l>0 else .5))%1;u=(c0-b.D)/(1-b.D);yv=ang(b.v) if np.linalg.norm(b.v)>1 else b.yaw;x,y=e@dirz(yv),e@lato(yv)*l;c=((x-.60)/.13)**2+((y-.09)/.11)**2+((u-.82)/.12)**2+(max(0,g[1]-.35)/.12)**2
                    c+=(0 if l<0 else .5)+i*DT*(1.2 if not calcio else o.get('fretta',1.6))
                    if best is None or c<best[0]:best=(c,l,kf,i+1,g.copy(),b.fase,fv)
        c,l,kf,n,g,fa,fv=best;o['vm']=o.get('vm',6.4)*fv;a.kf=kf;t=a.t+n*DT;dr=o['dir'] if 'dir' in o else ang(np.array(o['q'])-g)
        s.scelte.append((round(float(c),2),l,kf,round(n*DT,2)))
        if calcio:mir=o['dir'] if 'dir' in o else ang(np.array(o['q'])*A(1,0,1)-s.pal.p*A(1,0,1)-s.pal.v*A(1,0,1)*.8);a.cac=(B,a.t,o.get('vm',6.4),-dirz(mir)*.36-lato(mir)*l*.19)
        s.B=B;s.i0=0;s.cl=l;s.fine=t;ti={'tocco':'tocco','colpo':'tiro','piatto':'passa'}[tipo];a.ev=[e for e in a.ev if e[0]>a.t-.6]+[[t,ti,dr,l,g,fa]];o['ev']=a.ev[-1];o['pronto']=True;s.i0=0
    def avanza(s):
        t=s.t=s.t+DT;o=s.att
        if o and not o['pronto'] and t>=o['da']+DT*.5:s.t0c=None;s.prepara()
        if o and o['pronto'] and o['tipo']=='tocco':
            a=o['chi'];i=s.i0;d=verso_palla(a.p,s.B,i)
            if i==0:s.tc=a.t
            a.cac=(s.B,s.tc,o.get('vm',6.4),-d*.60-lato(ang(d))*s.cl*.09)
        s.pal.passo(DT);s.i0+=1;g=s.pal.p
        for a in s.A:
            a.storia.append(a.p.copy())
            if a is s.por and s.tf is not None:a.t+=DT;continue
            a.passo(DT,g)
        if o and o['pronto'] and s.t>=o['ev'][0]-DT*.5:
            a=o['chi'];e=o['ev'];err=float(np.linalg.norm(s.pal.p-e[4]));hip=np.linalg.norm((s.pal.p-a.p)*A(1,0,1));e[4]=s.pal.p.copy();s.fatti.append((round(t,2),o.get('nome',o['tipo']),round(err,3),round(float(hip),2),round(float(s.pal.p[1]),2)))
            v0=s.pal.v.copy()
            if o['tipo']=='tocco':
                F=dirz(o['dir'] if 'dir' in o else ang(np.array(o['q'])-s.pal.p));v=F*o['v'];s.pal.v=v+A(0,o.get('su',.25),0);s.pal.w=np.cross(A(0,1.,0),v)/RP*.35
            elif 'tau' in o:
                q=np.array(o['q'],float);
                if o.get('terra'):s.pal.verso(q,o['tau'],o.get('su',.7),.1)
                else:s.pal.tira(q,o['tau'],np.array(o.get('giro',(0,0,0)),float))
            if o.get('tiro') and s.por:s.dopo_tiro(t)
            s.passa_a(t)
        if s.por and s.tf is None and getattr(s,'tt',None) and t>=s.tt:s.lancia()
        for i,a in enumerate(s.A):          # urto fra corpi: scambio di slancio secondo le masse
            for b in s.A[i+1:]:
                e=b.p-a.p;L=np.linalg.norm(e)
                if L<.60:
                    n=e/(L+1e-6);ca=o is not None and a is o['chi'];cb=o is not None and b is o['chi'];ma,mb=a.massa,b.massa;vr=(a.v-b.v)@n;x=(.60-L)*min(1,DT*12);J=max(0,vr)*1.12/(1/ma+1/mb)*min(1,DT*26);h=min(.02,J/70)
                    if not ca:a.v=a.v-n*J/ma;a.sposta=a.sposta-n*x*(1 if cb else .5)
                    if not cb:b.v=b.v+n*J/mb;b.sposta=b.sposta+n*x*(1 if ca else .5)
                    a.imb=a.imb-n*h;b.imb=b.imb+n*h
    # --- portiere: legge il tiro, spinge, vola, cade
    def dopo_tiro(s,t):s.tt=t+s.rit_por
    def lancia(s):
        p=s.por;B=s.strada(200);X=p.p[0]+.25;i=next((i for i in range(len(B)) if B[i][0]>=X),len(B)-1);s.tq=(i+1)*DT;q=B[i];s.sg=-1 if q[2]<p.p[2] else 1;dz=abs(q[2]-p.p[2]);s.qp=q
        s.tf=s.t;s.tb=p.p.copy();s.th=p.h;s.tP=p.posa();s.tW=[(w[0].copy(),w[1].copy()) for w in p.W];T=max(.2,s.tq);TA=.17;need=max(.3,dz-1.05);s.vz=min(4.3,need/max(.12,T-TA*.5));s.vy=float(np.clip((q[1]*.75-.70+.5*G*(T-TA)**2)/max(.12,T-TA) if T>TA+.1 else 1.8,.7,2.7))
    def tuffo_(s):
        """spinta col piede a terra, volo balistico, caduta sul fianco e scivolata"""
        u=s.t-s.tf;sg=s.sg;TA=.17;y0=.70;vz,vy=s.vz,s.vy;az=vz/TA;tl=(vy+np.sqrt(vy*vy+2*G*(y0-.20)))/G
        if u<TA:z=.5*az*u*u;y=mix(s.th,y0-.05,liscio(u/.10)) if u<.10 else y0-.05+.05*((u-.10)/.07)**2;R_=-30*liscio(u/TA)
        else:
            w=u-TA;z=.5*az*TA*TA
            if w<tl:z+=vz*w;y=y0+vy*w-.5*G*w*w;R_=-30-54*liscio(w/max(.2,min(.34,tl)))
            else:f=w-tl;v1=vz*.72;z+=vz*tl+(v1*f-3.6*f*f if f<v1/7.2 else v1*v1/14.4);y=.20+.030*np.exp(-f*9)*np.sin(f*26);R_=-84
        q,_=tuffo(min(1,.35+u/.42),1,1.);q=dict(q);f=u-TA-tl
        if f>-.05:k=liscio((f+.05)/.30);q=dict(tra(q,dict(piedeS=[.14,-.78,-.22],piedeD=[-.10,-.70,-.40],manoS=[.02,.82,.32],manoD=[-.13,.92,.16],rtesta=[-20,-10,34],rbusto=[8,0,6]),k))
        if sg>0:q=specchio(q)      # sinistra o destra
        yaw=s.por.yaw+gradi(-90-s.por.yaw)*liscio(u/.2);lz=lato(-90)[2];R_=R_*(-sg*lz)
        pos=A(s.tb[0]+.25*min(u,.7),max(.19,y),s.tb[2]+sg*z);i=dict(s.tP);h0=A(*i['bacino'])
        for n in('piedeS','piedeD','manoS','manoD','bacino'):i[n]=[a-b for a,b in zip(i[n],h0)]
        q=tra(i,q,liscio(u/.15));q['corpo']=[0,0,R_];Gm=ry(np.radians(yaw))@rot(A(0,0,R_))
        for j,n in enumerate('SD'):
            vic=(1 if n=='S' else -1)*lz*sg>0;te=TA+.02 if vic else .07;w=1-su(te,te+.09,u)      # il piede dalla parte del tuffo spinge per ultimo
            if w>0:C,d=s.tW[j];C=C+A(0,.10*su(te-.08,te,u),0);q['piede'+n]=mix(A(*q['piede'+n]),Gm.T@(C-pos),w);q['punta'+n]=mix(A(*q.get('punta'+n,[0,-1,.2])),Gm.T@(d+A(0,-.9*su(te-.09,te,u),0)),w)
        x=u-s.tq;w=su(-.20,-.02,x)*(1-su(.03,.22,x))      # le mani vanno sulla palla, non in un punto a caso
        if w>0:
            tg=s.pal.p if s.parata is None else s.pp;sp_=pos+Gm@A(0,.50,0);d=tg-sp_;L=np.linalg.norm(d);d=d/L*min(L,.66)
            for n,l in(('S',1),('D',-1)):q['mano'+n]=mix(A(*q['mano'+n]),Gm.T@(sp_+d-pos)+A(l*.085,-.05,-.03),w)
            if s.parata is None and L<.80 and np.linalg.norm(s.pal.p-(sp_+d))<.26 and s.pal.v[0]>6:
                s.parata=s.t;s.pp=s.pal.p.copy();s.pal.v=A(-s.pal.v[0]*.10+1.2,2.6+abs(s.pal.v[1])*.2,sg*(5.5+abs(s.pal.v[2])*.5));s.pal.w=A(8,0,20);s.fatti.append((round(s.t,2),'PARATA',0,0,round(float(s.pp[1]),2)))
        for n in 'SD':
            for m in('piede','mano'):
                w=Gm@A(*q[m+n])+pos
                if w[1]<.07:w[1]=.07;q[m+n]=Gm.T@(w-pos)
        return q,pos,yaw
    def gente(s,vic=()):
        g=[]
        for a in s.A:
            lod=0 if a in vic or np.linalg.norm(a.p-s.pal.p)<7 else 1
            if a is s.por and s.tf is not None:P,pos,y=s.tuffo_()
            else:P,pos,y=a.posa(s.pal.p if any(abs(e[0]-a.t)<1.2 for e in a.ev) or (s.att and s.att['chi'] is a) else None),a.p,a.yaw
            g.append(gioc(a.i,a.k,P,pos,y,lod,**a.lk))
        return g
def piedi_mondo(gg):
    o=np.array(gg['o']).reshape(17,3,4);r=[]
    for f,sx in((15,1),(16,-1)):r.append(o[f,:,:3]@A(sx*.108,.0,.085)+o[f,:,3]);r.append(o[f,:,:3]@A(sx*.10,.0,-.05)+o[f,:,3])
    return r
# --- persone
VIT=dict(num='8',nome='VITALI',tag='medio',pelle='e6b594',cap='3a2415');FER=dict(num='10',nome='FERRANDI',tag='rasato',pelle='8a5a3c',cap='0d0a09',barba=.2);SER=dict(num='11',nome='SERRA',tag='lungo',pelle='d9a37e')
def portiere(z=0.,meta=None,x=50.6):return Atleta(4,KP,x,z,meta or (lambda t,a:((50.6,z),1.5)),yaw=-90,basso=1,num='1',ruolo='P',tag='corto',pelle='e6b594')
B_=lambda i,x,z,m,**k:Atleta(i,KB,x,z,m,yaw=k.pop('yaw',-90),basso=k.pop('basso',1),**k)
R_=lambda x,z,mx,mz:Atleta(11,KR,x,z,va(mx,mz,4.),yaw=90,v=(2.5,0),num='',tag='corto')
def filtrante():
    otto=Atleta(5,KA,17.6,7.6,va(27,6,4.),yaw=95,v=(4.8,-.3),**VIT);p=portiere(-.2,lambda t,a:((50.6-(2.6*su(2.6,4.,t)),-.2),3.))
    dieci=Atleta(0,KA,29.4,-1.6,lambda t,a:((31.0,-2.4),1.6) if t<.75 else ((60,-3.2),7.0),acc=7.5,yaw=60,**FER)
    d1=B_(2,34.6,1.6,lambda t,a:((34.2,1.2),1.5) if t<2.15 else guardia(dieci,-.3,1.0,6.2)(t,a),acc=5.5,tag='corto',num='5');d2=B_(3,34.8,-5.2,lambda t,a:((34.6,-4.9),1.5) if t<2.2 else guardia(dieci,-.5,-1.1,6.1)(t,a),acc=5.5,tag='medio',num='6')
    d3=B_(1,24.6,5.,lambda t,a:((otto.p[0]+1.9,otto.p[2]-.7),3.6) if t<2.1 else ((36,2),5.),num='4')
    G=[otto,dieci,d1,d2,d3,p,Atleta(7,KA,28,-13,va(46,-9,5.8),yaw=85,v=(3,0),num='7'),B_(6,33.5,-11.5,va(44,-7.5,5.6),yaw=80,basso=0),R_(17,-1,34,1),Atleta(9,KA,20,13,va(36,12,5.),yaw=90,v=(3,0),num='2')]
    C=[dict(chi=otto,tipo='tocco',dir=96,v=7.6,vm=5.6,nome='conduzione'),dict(chi=otto,tipo='piatto',q=(39.6,RP,-2.5),tau=2.15,terra=1,vm=5.8,nome='FILTRANTE'),
       dict(chi=dieci,tipo='tocco',rit=.12,q=(50.,0,-1.6),v=6.6,vm=7.6,nome='controllo in corsa'),dict(chi=dieci,tipo='colpo',q=(52.7,.30,3.1),tau=.42,giro=(0,0,-25),vm=6.6,tiro=1,piedi=(-1,),nome='DIAGONALE RASOTERRA')]
    return Partita(G,Palla(18.7,7.5),C,p,{otto:va(38,4,5.),dieci:va(49,-3,3.)})
def pallonetto():
    sei=Atleta(9,KA,19.,-6.8,va(28,-5,3.6),yaw=80,v=(4.2,.4),num='6',nome='LODI',tag='afro',pelle='5a3726',cap='0c0908');p=portiere(.3,lambda t,a:((50.6,.3),1.) if t<2.6 else ((46.9,1.2),4.4))
    nove=Atleta(7,KA,32.4,5.4,lambda t,a:((33.4,4.6),1.6) if t<1.15 else ((60,3.),7.),acc=7.5,yaw=80,**SER)
    d1=B_(2,35.4,3.4,lambda t,a:((35.2,3.2),1.4) if t<1.5 else guardia(nove,-1.0,-.9,6.4)(t,a),acc=5.2,tag='corto',num='5');d2=B_(3,35.8,-2.4,lambda t,a:((35.6,-2.2),1.4) if t<1.6 else ((46,1.),6.),acc=5.4,tag='medio',num='6')
    d3=B_(1,25.4,-5.,lambda t,a:((sei.p[0]+2.4,sei.p[2]+.5),3.) if t<1.6 else ((36,0),4.6),num='4')
    G=[sei,nove,d1,d2,d3,p,Atleta(0,KA,30,-3.4,va(44,-3.,5.6),yaw=85,v=(2,0),**FER),B_(8,31.8,9.6,va(43,6.5,5.4),yaw=70,basso=0),R_(16,2,32,2)]
    C=[dict(chi=sei,tipo='tocco',dir=84,v=6.6,vm=5.2,nome='conduzione'),dict(chi=sei,tipo='colpo',q=(41.0,.11,4.0),tau=1.42,giro=(0,0,26),vm=5.0,nome='PALLONETTO'),
       dict(chi=nove,tipo='tocco',rit=.10,q=(50,0,2.0),v=7.4,su=.5,vm=7.4,nome='controllo dopo il rimbalzo'),dict(chi=nove,tipo='colpo',q=(52.75,1.35,-.9),tau=1.02,giro=(0,0,18),vm=6.2,tiro=1,nome='SCAVETTO')]
    return Partita(G,Palla(20.1,-6.7),C,p,{sei:va(34,-3,4.6),nove:va(47,2.4,3.)},rit_por=.30)
def arretrato():
    due=Atleta(12,KA,22,9.,va(27,8.,3.2),yaw=100,v=(3.6,-.2),num='2',nome='RIVA',tag='corto');otto=Atleta(5,KA,30.4,2.6,lambda t,a:((44,1.2),5.8),yaw=88,v=(4.6,-.1),**VIT);p=portiere(.2)
    dieci=Atleta(0,KA,32.6,-9.6,lambda t,a:((37.0,-8.4),2.6) if t<4.6 else ((40.5,-6.6),3.4),acc=7.5,yaw=80,v=(2,0),**FER)
    d1=B_(2,39.4,1.4,lambda t,a:((40.,1.2),2.) if t<1.7 else (guardia(otto,1.7,-.2,5.2)(t,a) if t<3.5 else guardia(dieci,1.9,1.6,5.4)(t,a)),tag='corto',num='5');d2=B_(3,42.2,-4.6,lambda t,a:((42.6,-4.2),1.8) if t<3.7 else guardia(dieci,2.0,-.3,4.6,.3)(t,a),tag='medio',num='6')
    G=[due,otto,dieci,d1,d2,p,B_(1,26.4,7.,lambda t,a:((due.p[0]+2.6,due.p[2]-1.4),3.2),num='4'),Atleta(7,KA,38,-14,va(46,-10,4.),yaw=85,num='7'),B_(6,41.5,-10.5,va(45,-8,3.6),yaw=-60),R_(24,-3,33,-2),Atleta(9,KA,40.6,7.6,va(45.5,5.5,3.),yaw=80,num='9'),B_(8,42.6,6.4,va(46.4,4.6,3.),yaw=-80)]
    C=[dict(chi=due,tipo='piatto',q=(31.6,RP,2.6),tau=1.05,terra=1,vm=4.6,nome='PASSAGGIO ARRETRATO'),dict(chi=otto,tipo='tocco',rit=.25,dir=140,v=4.4,vm=6.2,nome='torna indietro e recupera'),
       dict(chi=otto,tipo='piatto',q=(38.2,RP,-7.3),tau=.80,terra=1,vm=5.2,nome='RASOTERRA SUI PIEDI'),dict(chi=dieci,tipo='tocco',rit=.10,dir=74,v=5.6,vm=5.6,nome='controllo'),
       dict(chi=dieci,tipo='colpo',q=(52.7,1.75,2.75),tau=.66,giro=(0,38,0),vm=4.8,tiro=1,piedi=(-1,),nome='TIRO A GIRO')]
    return Partita(G,Palla(23.1,8.9),C,p,{due:va(38,9,4.),otto:va(43,1.,4.),dieci:va(43,-4,2.5)},rit_por=.20)
def lungo():
    otto=Atleta(5,KA,22.6,-3.,va(32,-2,3.8),yaw=90,v=(4.2,0),**VIT);p=portiere(-.6)
    undici=Atleta(7,KA,32.6,-15.6,lambda t,a:((60,-17.4),5.4),acc=7.5,yaw=88,v=(4.6,0),**SER);dieci=Atleta(0,KA,29.6,4.6,lambda t,a:((41.0,3.),4.9) if t<3.6 else ((44.0,.8),4.4),acc=8.,yaw=88,v=(3,0),**FER)
    d1=B_(2,36.6,-13.2,lambda t,a:((38,-13.4),3.) if t<1.0 else guardia(undici,.4,1.5,6.7,.2)(t,a),yaw=-70,acc=6.,tag='corto',num='3');d2=B_(3,40.6,3.4,lambda t,a:guardia(dieci,1.3,-1.7,4.8,.35)(t,a),tag='medio',num='6')
    G=[otto,undici,dieci,d1,d2,p,B_(1,27.4,-2.4,lambda t,a:((otto.p[0]+2.5,otto.p[2]+.4),3.4),num='4'),B_(6,42.,-3.2,va(47.4,-1.2,3.4)),Atleta(9,KA,30,10.6,va(44.6,7.8,5.),yaw=90,v=(3,0),num='9'),B_(8,37,8.8,va(46.2,5.6,4.4)),R_(22,3,36,-4)]
    C=[dict(chi=otto,tipo='colpo',q=(44.4,.11,-17.0),tau=1.45,giro=(0,0,12),vm=4.6,nome='LANCIO TROPPO LUNGO'),dict(chi=undici,tipo='tocco',rit=.05,q=(50,0,-13.8),v=4.6,vm=7.7,nome='scatto per raggiungerla'),
       dict(chi=undici,tipo='colpo',q=(43.9,.55,1.2),tau=1.12,giro=(0,22,0),vm=5.4,nome='CROSS'),dict(chi=dieci,tipo='colpo',rit=.02,q=(52.7,1.9,-2.7),tau=.40,alta=.50,vm=6.0,tiro=1,nome='TIRO AL VOLO')]
    return Partita(G,Palla(23.7,-2.9),C,p,{otto:va(38,-3,4.6),undici:va(48,-13,2.5),dieci:va(47,.6,2.6)},rit_por=.16)
SCENE=dict(filtrante=filtrante,pallonetto=pallonetto,arretrato=arretrato,lungo=lungo)
if __name__=='__main__':
    for n in sys.argv[1:] or SCENE:
        s=SCENE[n]();S=[];pr={};pen=[];V=[]
        while s.t<10 and (s.att or s.t<s.fatti[-1][0]+1.):
            s.avanza()
            if int(round(s.t/DT))%3:continue
            g=s.gente()
            for x,q in zip(s.A,g):
                if x is s.por and s.tf:continue
                w=piedi_mondo(q)
                for j,f in enumerate(x.pi):
                    if f.terra and pr.get((x.i,j),(0,))[0]:S.append(np.linalg.norm((w[2*j]-pr[(x.i,j)][1])[[0,2]])/(3*DT))
                    pr[(x.i,j)]=(f.terra,w[2*j])
                    d=min(np.linalg.norm(w[2*j]-s.pal.p),np.linalg.norm(w[2*j+1]-s.pal.p))
                    if d<.13:pen.append((round(s.t,2),x.lk.get('num'),x.k['id'],round(float(d),2)))
        S=np.array(S);print('==',n,'fine',round(s.t,2),'scivolamento %.2f p95 %.2f'%(S.mean(),np.percentile(S,95)));print('  scelte',s.scelte)
        for f in s.fatti:print('  ',f)
        print('   vicini',pen[:14],'palla',s.pal.p.round(2),'portiere',getattr(s,'qp',None))
