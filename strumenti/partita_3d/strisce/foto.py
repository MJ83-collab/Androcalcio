from strisce import *
D={q['n']:q for q in json.load(open('dump.json'))}
if sys.argv[1]=='v':
    A=App(548,1126);striscia(A,D['foto'],[1.0],'x1.jpg',W=548,col=1);striscia(A,D['gol'],[1.0,3.0],'x2.jpg',W=400,col=2)
else:A=App(1126,548);striscia(A,D['fotol'],[1.0],'x3.jpg',W=1126,col=1)
