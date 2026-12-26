"""pose del gioco con spalle, collo e testa alle altezze vere di un uomo (misure MakeHuman)"""
import sys,json,numpy as np;sys.path.insert(0,'/home/claude/androcalcio/strumenti/partita_3d')
import corpo
from mhbase import O as N
for k in('collo','testa','spalla','gomito','polso'):corpo.O[k][:]=N[k]
if __name__=='__main__':
    import pose_app as PA
    O,J=PA.tutte();D='/home/claude/at/k83/';open(D+'pose.bin','wb').write(O.tobytes());json.dump(J,open(D+'pose.json','w'),separators=(',',':'));print(len(O))
