# Disegni pixel (campo, 24x34) dei tagli 15-31, per il passo 3 del lavoro 11.
# Usa TAGLI, O, cap di anteprima.py. Da lanciare dalla radice del progetto.
exec(open('strumenti/volti_hd/anteprima.py',encoding='utf-8').read().split('font=ImageFont')[0])
TAGLI+=[
 ("coda",{0:"........HHHHHHHH........",1:".......HHHHHHHHHH.......",2:"......HHHHHHHHHHHH......",3:"......HHhhhhhhhhHHhh....",4:"..................HHH...",5:"..................HHH...",6:"..................HHH...",7:"...................HH...",8:"...................H...."}),
 ("chignon",O({-3:"..........HH",-2:".........HHH",-1:"..........hh",0:cap[0],1:cap[1],2:"......hhhhhh"})),
 ("doppio taglio",O({-2:".........HHH",-1:"........HHHH",0:".......HHHHH",1:".......HHHHH",2:"......hhhhhh",3:"......h....."})),
 ("rasta",O({-1:".......HhHhH",0:"......hHhHhH",1:".....HhHhHhH",2:".....HhHhHhH",3:"....H.hh....",4:"....H.H.....",5:"....h.H.....",6:"....H.h.....",7:"....H.H.....",8:"....h.H.....",9:"....H.h.....",10:"....H......."})),
 ("mullet",O({0:cap[0],1:cap[1],2:cap[2],3:"......HHhhhh",4:"......H.....",7:".....H......",8:".....HH.....",9:".....HHH....",10:".....HHHH...",11:"......hh...."})),
 ("afro corto",O({-1:"........HHHH",0:"......HHHHHH",1:".....HHHHHHH",2:".....HHHHHHH",3:".....HHhhhhh",4:".....H......"})),
 ("sfumato",O({-1:"........HHHH",0:".......HHHHH",1:".......HHHHH",2:"......hhhhhh",3:"......h....."})),
 ("indietro",{-1:"........HHHHHHHH........",0:"......HHhHHhHHhHHH......",1:"......HhHHhHHhHHhH......",2:"......hH........Hh......",3:"......H..........H......",4:"......H..........H......"}),
]
def H(*r,start=0): return O({start+i:x for i,x in enumerate(r) if x})
TAGLI+=[
 ("chierica",H("","",".......h....","......HH....","......HHh...","......HH....","......h.....")),
 ("mezzaluna",H(".........HHH","........HHHH","........hHHH",start=1)),
 ("mossi lunghi",H(".......HHHHH","......HHhHHH",".....HHHHhHH",".....HHhhhhh",".....HH.....","....HHh.....",".....HH.....","....hHH.....","....HH......",".....HH.....","....HHh.....","....HH......",".....h......",start=-1)),
 ("dread corti",H("......H..H.H",".....HHhHHhH",".....hHhHHhH","....HHHHHHHH","....H.h.h.h.","....h.H.....","....H.h.....","....h.......",start=-2)),
 ("codino",{-1:".......HH.HHH.HH........",0:"......HHHHHHHHHHHH......",1:".....HHhHHhHHhHHHHH.....",2:".....HHHHHHHHHHHHHH.....",3:"......HHhhhhhhhhHH......",4:"......H..........H......",5:"..................H.....",6:"..................Hh....",7:"...................H....",8:"...................HH...",9:"...................hH...",10:"...................H....",11:"...................h...."}),
 ("criniera",H(".....H.HHHHH","...HHHHHHHHH","..HHHhHHHhHH","..HHHHHHHHHH",".HHhHHHHHHHH",".HHHHHhhhhhh",".HhHHH......",".HHHH.......","..HHH.......",".HHhH.......","..HH........","...H........",start=-3)),
 ("riccioloni",H("......HH.HHH",".....HHHHHHH","....HHhHHHhH","....HHHHHHHH","....HhHhhhhh","....HHH.....","....HHH.....",".....HH.....","....HH......",start=-2)),
 ("treccione",H(".......H.H.H","......HhHhHh",".....HhHhHhH",".....hH.....","....HH......","....hh......","....HH......","....hh......","....HH......","....hh......","....HH......","....hh......","....HH......",start=-1)),
 ("cresta bionda",H("...........H","..........HH",".........HHH",".........HHH","........hHHH",".......hhhHH","......h...hh",start=-3)),
]

assert len(TAGLI)==31
# Barbe 7-10
BARBE+=[("mosca",O({9:"...........H"})),("baffoni",O({7:".......H.hHH",8:".......HH...",9:".......H...."})),
 ("sottomento",O({4:"......H.....",5:"......H.....",6:"......H.....",7:"......HH....",8:"......HH....",9:".......HHHHH"})),
 ("incolta",O({7:"......zz.zzz",8:"......zzz...",9:".......zzzzz"}))]
