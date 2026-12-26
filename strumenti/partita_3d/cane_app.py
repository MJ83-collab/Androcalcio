"""Biagio per l'app: maglia con meno punti -> assets/k83/cane.bin e cane.json. Il cappellino si riprende da quello gia' nell'app (cane.bin vecchio), solo riscalato.
python3 cane_app.py <cane.bin da cui prendere il cappellino> <cane.json> <scala della sua testa>"""
import sys,json,os,shutil;from cane import *
def berretto(b,j,sc):
    q=[q for q in json.load(open(j)) if q['nome']=='cappello'][0];B=open(b,'rb').read();z=np.frombuffer(B,np.dtype([('p','<f4',3),('n','i1',4),('b','u1',4),('w','u1',4)]),q['v'],q['ov']);t=G['tes']
    return t+(z['p'].astype(float)-t)/sc,z['n'][:,:3]/127.,np.frombuffer(B,'<u4',q['t']*3,q['oi']).reshape(-1,3).astype(int),z['n'][:,3]/127.
if __name__=='__main__':
    maglia_cane(.0135,berretto(sys.argv[1],sys.argv[2],float(sys.argv[3])));D='/home/claude/androcalcio/app/src/main/assets/k83/'
    for e in('bin','json'):shutil.move('cane0.'+e,D+'cane.'+e)
