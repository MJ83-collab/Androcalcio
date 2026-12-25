"""Corsa in 83Kfake: per ogni velocita' quanto striscia il punto della suola che tocca (m/s), quanta parte del ciclo sta in aria, quanto in alto,
anche con il corpo girato di lato rispetto alla corsa. python3 prova_corsa.py"""
import math,prova_app as P
JS="""([st,dt])=>{const s=K83.s;let t=window._t||1000;performance.now=()=>window._t;window._t=t;s.stato(st);s.dts=1;window._t=t+dt*1000;s.passo(dt);
 return s.g.slice(0,22).map(e=>[0,1].map(l=>{const o=e.o,r=(15+l)*12,p=(x,z)=>[0,4,8].map(k=>o[r+k]*x+o[r+k+2]*z+o[r+k+3]);return[[-.05],[.05],[.16]].map(q=>p(l?-.105:.105,q[0]))}))}"""
def prova(A,casi,n=300,dt=1/60):
    pr=None;S=[[] for _ in casi];H=[[] for _ in casi]
    for f in range(n):
        t=f*dt;a=[5250,3400,0,0,0,5250,3400,1,-1,23]
        for i in range(23):
            v,off=casi[i] if i<len(casi) else (0,0);x=1000+v*t*100;y=1000+i*300;an=off
            m='fermo' if v<.35 else 'cammina' if v<2.4 else 'corsetta' if v<4.6 else 'corre'
            a+=[round(x),round(y),0,round(an*1000),P.IDX[m],0]
        a+=[0,0,0,0,'',0,0,0];r=A.p.evaluate(JS,[a,dt])
        if pr and f>90:
            for i in range(len(casi)):
                H[i].append(min(q[1] for l in(0,1) for q in r[i][l]))
                for l in(0,1):
                    j=min(range(3),key=lambda j:r[i][l][j][1]);b,c=pr[i][l][j],r[i][l][j]
                    if c[1]<.02 and b[1]<.02:S[i].append(math.hypot(c[0]-b[0],c[2]-b[2])/dt)
        pr=r
    for i,(v,o) in enumerate(casi):
        q=sorted(S[i]) or [0];h=H[i];print(f'{v:4.1f} m/s, corpo girato {math.degrees(o):4.0f} gradi: striscia {sum(q)/len(q):.2f} (95% {q[int(len(q)*.95)]:.2f}) m/s | in aria {100*sum(x>.025 for x in h)/len(h):.0f}% fino a {max(h)*100:.0f} cm')
if __name__=='__main__':
    A=P.App(500,300);A.prepara(P.squadre())
    prova(A,[(v,0) for v in(1.4,2.2,3,4,5,6.5,8,10)]+[(v,math.radians(g)) for v in(3,5,7) for g in(45,90,150)])
