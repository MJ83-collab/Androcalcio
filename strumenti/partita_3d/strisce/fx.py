from strisce import *
D={q['n']:q for q in json.load(open('fx.json'))};A=App(900,560);A.p.evaluate('L=>K83.simboli(L)',open('fx.json.simb').read().split('\n'));N=sys.argv[1:] or ['fuoco','ghiaccio','arcobaleno','tricolore','fulmine','stelle','razzo']
if N[0]=='testoni':striscia(A,D['testoni'],[1,4,7.5,9.5,11,12.5,14.5,17,20,22,24,27,30,33,36,39],'f_testoni.jpg')
elif N[0]=='altri':
    striscia(A,D['festa'],[.3,.9,1.6,2.3,3,3.7,4.3,4.8],'f_festa.jpg');striscia(A,D['contrasto'],[.15,.3,.45,.6,.8,1.0,1.2,1.5],'f_contrasto.jpg')
else:
    fr=[]
    for n in N:striscia(A,D[n],[.62,.85,1.1,1.45],f'f_{n}.jpg');fr.append(Image.open(f'f_{n}.jpg'))
    o=Image.new('RGB',(fr[0].width,sum(f.height for f in fr)));y=0
    for f in fr:o.paste(f,(0,y));y+=f.height
    o.save('f_tiri.jpg',quality=86)
