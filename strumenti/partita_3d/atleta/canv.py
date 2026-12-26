import sys;from can import *
A=App(960,800,q=2);A.prepara(uno())
cane(A,[('fermo',.1,1.57,2.4),('fermo',.1,.75,2.4),('fermo',.1,0,2.4),('seduto',.2,1.57,2.4),('seduto',.2,.6,2.4),('gioca',0,1.57,2.4),('gioca',.12,.7,2.4),('annusa',.1,1.4,2.4),('pipi',.2,1.57,2.4),('pipi',.2,.6,2.4)],sys.argv[1],384,360,5)
