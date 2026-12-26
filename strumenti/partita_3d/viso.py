"""26/12: volto e capigliature. Parte sempre dal corpo1 di prima (non e' ripetibile su se stesso):
python3 viso.py <corpo1.bin vecchio> <corpo1.json vecchio> <cartella di uscita>
Naso meno a punta e piu' largo, labbra meno sporgenti, mascella e mento piu' forti; capelli rifatti con l'attaccatura al suo posto, tempie e basette."""
import sys,json,numpy as np
from corpo import Forma,H,A,onde,estrai,pesi
from liscia import FMT,normali,vicini,taubin
ss=lambda a,b,x:(lambda k:k*k*(3-2*k))(np.clip((x-a)/(b-a),0,1));ga=lambda x,s:np.exp(-(x/s)**2)
def volto(P):
    q=P-H;x,y,z=q.T.copy();X=np.abs(x);v=ss(.035,.062,z)
    n=ga(y+.025,.017)*ss(.088,.104,z)*ga(x,.024);q[:,2]-=.0085*n;q[:,1]+=.0015*n                 # punta del naso
    a=ga(y+.028,.013)*v*ss(.004,.012,X)*ga(X-.012,.010)*ss(.080,.092,z);q[:,0]+=np.sign(x)*.0030*a        # narici
    b=ga(y+.004,.018)*ss(.080,.092,z)*ga(x,.012);q[:,0]+=np.sign(x)*.0014*b*ss(.001,.004,X)                # dorso
    l=ga(y+.0605,.011)*v*ga(x,.026);q[:,2]-=.0030*l                                                      # labbra
    m=ss(-.030,-.062,y)*ss(-.125,-.100,y);q[:,0]*=1+.075*m*ss(-.03,.02,z);                                # mascella
    w=ga(y+.060,.012)*v*ss(.050,.030,X);q[:,0]*=1-.15*w                                                  # bocca meno larga
    k=np.clip(X/.024,0,1.15)**2*ga(y+.054,.010)*v*ss(.040,.027,X);q[:,1]-=.0056*k                         # angoli della bocca: linea diritta, non una V
    c=ga(y+.094,.016)*v*ga(x,.030);q[:,2]+=.0045*c;q[:,0]*=1+.10*c                                        # mento
    s=ga(y-.020,.008)*v*ga(X-.030,.016);q[:,2]+=.0016*s                                                  # arcata
    g=ga(y+.022,.013)*v*ga(X-.046,.014);q[:,2]+=.0016*g;q[:,0]+=np.sign(x)*.0010*g                         # zigomi
    return q+H
def capelli(t):
    f=Forma();h=lambda x,y,z:H+A(x,y,z);g={'corto':.0075,'medio':.015,'afro':.030,'rasato':.0026,'lungo':.016}[t]
    f.e(h(0,.032,-.021),(.0765+g*.7,.0875+g,.0975+g*.8),0)
    if t=='corto':f.e(h(0,.104,.022),(.050,.017,.052),.025).e(h(0,.082,.062),(.046,.014,.020),.018)          # volume sopra, ciuffetto corto
    if t=='medio':f.e(h(.012,.098,.048),(.054,.024,.040),.022).e(h(-.030,.080,.066),(.030,.016,.020),.015)
    if t=='lungo':f.l(h(0,.02,-.06),h(0,-.155,-.075),[(0,.078,.060),(.5,.074,.045),(1,.050,.026)],.03).c(h(.066,.045,.030),h(.080,-.08,-.03),.018,.012,.02)
    al={'corto':.058,'rasato':.056,'medio':.050,'afro':.052,'lungo':.050}[t]                                    # altezza dell'attaccatura al centro
    f.e(h(0,al-.110,.118),(.070,.110,.092),.007,-1)                                                         # fronte: curva dolce, tempie appena rientrate
    if t!='lungo':
        f.e(h(.074,-.052,.050),(.034,.074,.044),.007,-1).e(h(0,-.118,-.02),(.12,.080,.11),.010,-1).e(h(.082,-.012,-.010),(.020,.034,.021),.006,-1)
    else:f.e(h(.066,-.035,.066),(.036,.070,.050),.008,-1)
    F=f;am,fr={'corto':(.0011,230),'medio':(.0026,170),'afro':(.0034,230),'rasato':(0,170),'lungo':(.0024,170)}[t]
    def d(P):return F(P)+onde((P-H)*(A(1,1,1) if t=='afro' else A(1,1,.35)),am,fr,3)
    return d
def lavora(b,j,out):
    J=json.load(open(j));B=open(b,'rb').read();o=b''
    for m in J:
        V=np.frombuffer(B,FMT,m['v'],m['ov']).copy();T=np.frombuffer(B,'<u4',m['t']*3,m['oi']).reshape(-1,3).astype(np.int64)
        if m['nome']=='testa':
            P=volto(V['p'].astype(float));N=normali(P,T,V['n'][:,:3]/127.);V['p']=P;V['n'][:,:3]=np.round(N*127)
        elif m['nome']=='colletto':                      # davanti il colletto e' la V disegnata sulla maglia: l'anello che pendeva si toglie
            T=T[(V['p'][T][:,:,2]<.030).all(1)];m['t']=len(T)
        elif m['nome'].startswith('capelli_'):
            t=m['nome'][8:];P,N,T=estrai(capelli(t),(-.16,1.40,-.24),(.16,1.92,.18),{'rasato':.0085,'corto':.0078,'afro':.0088}.get(t,.0085),'capelli');P=taubin(P,vicini(len(P),T),3);N=normali(P,T,N)
            w=pesi(P,'capelli');i=np.argsort(-w,1)[:,:4];q=np.take_along_axis(w,i,1);q/=q.sum(1,keepdims=True);w8=np.round(q*255).astype(int);w8[:,0]+=255-w8.sum(1)
            V=np.zeros(len(P),FMT);V['p']=P;V['n'][:,:3]=np.round(N*127);V['n'][:,3]=np.round(127*np.clip(.62+.38*ss(1.60,1.74,P[:,1]),0,1));V['b']=i;V['w']=w8.astype(np.uint8);m['v'],m['t']=len(V),len(T);print(m['nome'],len(V),len(T))
        m['ov']=len(o);o+=V.tobytes();m['oi']=len(o);o+=T.astype('<u4').tobytes()
    open(out+'/corpo1.bin','wb').write(o);json.dump(J,open(out+'/corpo1.json','w'))
if __name__=='__main__':lavora(*sys.argv[1:4])
