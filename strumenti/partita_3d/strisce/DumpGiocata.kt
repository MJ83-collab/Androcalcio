package dump
import it.androcalcio.data.Player
import it.androcalcio.engine.*
import kotlin.math.*
/** Azione giocata (engine/Giocata) con un giocatore finto: fotogrammi per strisce.py (vedi giocata.sh). */
fun main(a:Array<String>){
 fun rosa(id:Long)=Formation.F433.repartiPosti().mapIndexed{i,r->Player(id=id*100+i,teamId=id,name="G$id$i",role=r,age=25,overall=70,morale=70,salary=1,nationality="Italia",ve=65,en=65,dr=65)}
 val out=StringBuilder("[");var n=0
 for(es in listOf(0,1)){ var s=0
  while(true){ s++; val l=rosa(1);val g=Giocata(true,true,l[9],l,rosa(2),.5,.5f,kotlin.random.Random(s));val st=ArrayList<String>();val fase=FloatArray(22);var t=0f;var f=0
   while(!g.chiusa){ g.levaX=.9f;g.levaY=.6f*sin(t*1.5f+s);g.scatta=s%2==0;if(g.tasto=='P')g.lascia('P') else if(f==50)g.premi('P');if(g.porta-g.px<18f&&g.tasto==' ')g.premi('T');if(g.tasto=='T'&&g.carica>.5f)g.lascia('T')
    g.passo(1/60f);t+=1/60f;f++;if(f%2==0){ val ti=g.tiro
     val u=g.uomini.map{u->val v=u.v;var m=if(v<.35f)"fermo" else if(v<2.4f)"cammina" else if(v<4.6f)"corsetta" else "corre";var k=(t*.3f+u.posto*.1f)%1f;var an=u.guarda
      if(u.posto==11){m="pronto";if(ti!=null){an=Portieri.direzione(ti);val se=Portieri.secondi(ti);val mo=Portieri.mossa(ti);if(!Portieri.guarda(ti)&&!Portieri.attende(ti)&&se!=null){m=if(mo.lati)Scena83K.conLato(mo.nome,Portieri.lato(ti),an) else mo.nome;k=(se/mo.durata).coerceIn(0f,.999f)}}}
      else if(u.gesto==Animazioni.Gesto.CALCIO){m="tiro";k=FigureHD.puntoCalcio((u.gestoT/.7f).coerceIn(0f,1f),true)} else if(u.gesto==Animazioni.Gesto.PASSAGGIO){m="passa";k=(u.gestoT/.35f).coerceIn(0f,.99f)}
      Scena83K.Uomo(u.x/105f,u.y/68f,0f,an,m,k)}
     val pr=ti!=null&&ti.esito==ScenaTiro.Esito.PARATA&&ti.t>=ti.volo&&Portieri.trattiene(ti)
     st+=Scena83K.stato(g.px/105f,g.py/68f,g.pz,4,false,.5f to .5f,true,if(ti==null&&g.fine==null)g.scelto else -1,u,null,tiene=if(pr)11 else -1,come=if(pr)1 else 0)} }
   if(g.esito==es&&t>4f){ if(n++>0)out.append(',');val fo=(0..21).map{asp(it,it<11,it%11==0,it%11+1,"Rossi")}
    out.append("{\"n\":\"giocata$es\",\"f\":").append(Scena83K.formazione(fo,listOf("Osso Duro","Sport TV"),0xB01828 to 0xE06020,true)).append(",\"s\":[").append(st.joinToString(","){"[$it]"}).append("]}");println("giocata$es: ${st.size/30f} s, seme $s, ${g.fine}");break } } }
 java.io.File(a[0]).writeText(out.append(']').toString()) }
