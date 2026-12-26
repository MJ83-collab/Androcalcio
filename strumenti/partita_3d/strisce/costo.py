"""millisecondi di processore per un passo (senza disegno): python3 costo.py"""
from strisce import *
A=App(500,300);D={q['n']:q for q in json.load(open('giocata.json'))};q=D['giocata0']
A.p.evaluate('d=>K83.prepara(d)',q['f'])
print(A.p.evaluate("""L=>{const s=K83.s;const f=()=>{const t=performance.now();let n=0;for(let r=0;r<6;r++)for(const a of L){s.stato(a);s.passo(1/60);s.passo(1/60);n+=2}return (performance.now()-t)/n};f();return f()}""",q['s']),'ms, persone',len(q['s'][0]))
