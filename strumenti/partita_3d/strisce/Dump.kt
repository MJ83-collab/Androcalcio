package dump
import it.androcalcio.engine.*
import kotlin.math.*
fun px(x:Float)=(x+52.5f)/105f
fun py(z:Float)=(34f-z)/68f
fun asp(i:Int,casa:Boolean,p:Boolean,num:Int,nome:String,tipo:Int=0,c1:Int=0,sp:String="")=if(tipo>0||num==0)Scena83K.Aspetto(c1,c1,if(tipo==2)0xD8202A else 0x111111,Maglie.Stile.TINTA,0x111111,if(tipo>0)c1 else 0x111111,0,"","",0xE8B98F,0x3A2A1A,1,0f,0x111114,tipo) else
 Scena83K.Aspetto(if(p)0x16B07E else if(casa)0xB01828 else 0x14603A,if(casa)0xE06020 else 0x101418,if(casa)0xE06020 else 0x101418,if(p)Maglie.Stile.TINTA else if(casa)Maglie.Stile.TINTA else Maglie.Stile.MANICHE,0xFFFFFF,if(casa)0xE06020 else 0x101418,num,nome,"Osso Duro",intArrayOf(0xF1C9A0,0xC68B5E,0xE8B98F,0x8D5A3B)[i%4],intArrayOf(0x111111,0x3A2A1A,0xC9A04A,0x5A3A1A)[(i*5)%4],i%5,if(i%3==0).5f else 0f,intArrayOf(0xF01858,0xF4F4F6,0x18B8E8)[i%3],if(p)3 else 0)
fun main(a:Array<String>){ val out=StringBuilder("[")
 fun scena(nome:String,form:List<Scena83K.Aspetto>,st:List<String>){ if(out.length>1)out.append(',');out.append("{\"n\":\"$nome\",\"f\":").append(Scena83K.formazione(form,listOf("Osso Duro","Sport TV"),0xB01828 to 0xE06020,true)).append(",\"s\":[").append(st.joinToString(","){"[$it]"}).append("]}") }
 // intro
 for(gol in listOf(true,false)){ val st=(0 until 30*20).map{ f-> val q=Intro83K.quadro(f/30f,gol); val L=q.attori.sortedBy{it.chi}
   val u=L.map{Scena83K.Uomo(px(it.x),py(it.z),it.salto,Intro83K.angolo(it.vx,it.vz),it.mossa,it.k)}+Scena83K.Uomo(px(q.arbitro.first),py(q.arbitro.second),0f,PI.toFloat()/-2,"fermo",0f)
   Scena83K.stato(px(q.palla[0]),py(q.palla[2]),max(0f,q.palla[1]-.13f),8,false,.5f to .5f,true,-1,u,q.biagio?.let{b->Scena83K.Cane(px(b.x),py(b.z),0f,b.mossa,b.k,null)},cine=q.cine,tiene=if(q.portaPalla)u.size-1 else -1,come=if(q.portaPalla)2 else 0,occhi=q.guardano)}
  val f=(0..10).map{asp(it,it<6,it==6,intArrayOf(10,4,7,8,5,11,1,3,6,9,2)[it],"Santoro")}+asp(0,true,false,0,"",1,0x1C3E8C)+asp(0,true,false,0,"",0,0xFFE23D)
  scena(if(gol)"gol" else "fuori",f,st) }
 // infortunio: giocatore a terra a (0.42,0.36)
 run{ val X=.42f;val Y=.30f;val G=Soccorsi.Caso.GRAVE;val q=Soccorsi.tempi(Y);println("tempi ${q.arrivo} ${q.cure} ${q.alzata} ${q.uscita}")
  val altri=listOf(.38f to .33f,.45f to .37f,.40f to .42f,.47f to .30f,.36f to .27f,.44f to .24f)
  val st=(0 until (30*(q.uscita+1.4f)).toInt()).map{f->val t=f/30f;val v=Soccorsi.verso(Y)*PI.toFloat()/2
   val u=ArrayList<Scena83K.Uomo>();altri.forEachIndexed{i,p->u+=Scena83K.Uomo(p.first,p.second,0f,atan2((Y-p.second)*68,(X-p.first)*105),if(i==2)"fianchi" else "fermo",(t*.3f+i*.17f)%1f)}
   val ar=Soccorsi.arbitro(X,Y,min(t,q.cure-.1f))!!;u+=Scena83K.Uomo(ar.first,ar.second,0f,2.4f,if(t<1.6f)"fischio" else "fermo",(t*.5f)%1f)
   val m=Soccorsi.medici(X,Y,G,t);val cu=Soccorsi.curano(Y,t);val n=u.size
   for(i in 0..1){val p=m.getOrNull(i)?:(-.9f to .5f);u+=Scena83K.Uomo(p.first,p.second,0f,if(cu)(if(i==0)0f else PI.toFloat()) else if(t<q.arrivo)-v else v,if(cu)"cura" else "fermo",(t*.9f+i*.4f)%1f)}
   val p=Soccorsi.ferito(X,Y,G,t)?:(-.9f to .5f);val su=Soccorsi.inBarella(Y,G,t);u+=Scena83K.Uomo(p.first,p.second,if(su)(Soccorsi.altezza(Y,t)+.015f)*((t-q.cure)/.3f).coerceIn(0f,1f) else 0f,v,if(su)"barellato" else "ferito",(t*(if(su).22f else .45f))%1f)
   Scena83K.stato(X+.012f,Y+.02f,0f,8,false,.5f to .5f,true,-1,u,null,cine=floatArrayOf(px(0f)*0-6.5f,2.2f,19.5f,-7.9f,.7f,13.0f,46f),barella=Soccorsi.barella(X,Y,G,t)?.let{b->val z=Soccorsi.altezza(Y,t);Scena83K.Barella(b.first,b.second,z,v,n,n+1,z>.45f)})}
  scena("ferito",altri.indices.map{asp(it,it%2==0,false,it+3,"Barbato")}+asp(0,true,false,0,"",0,0xFFE23D)+asp(0,true,false,0,"",2,0xF2F4F8)+asp(1,true,false,0,"",2,0xF2F4F8)+asp(4,true,false,8,"Fumagalli"),st) }
 // tiro da posizione defilata e parata
 run{ for((nn,al,es) in listOf(Triple("parata",false,ScenaTiro.Esito.PARATA),Triple("alta",true,ScenaTiro.Esito.PARATA),Triple("fuori_largo",false,ScenaTiro.Esito.FUORI),Triple("lontano",false,ScenaTiro.Esito.PARATA),Triple("lontano_gol",false,ScenaTiro.Esito.GOL))){ val lon=nn.startsWith("lontano");val t0=ScenaTiro.Tiro(false,es,if(lon).28f else .10f,if(lon).45f else .80f,if(es==ScenaTiro.Esito.PARATA).055f else -.03f,if(es==ScenaTiro.Esito.PARATA).545f else if(lon).465f else .40f,0f,if(lon)1.15f else .55f,8L,al,gkX=.03f,gkY=.50f,portiere=Portieri.Dati(90,80));println("$nn ${Portieri.mossa(t0)} trattiene ${Portieri.trattiene(t0)}")
  val st=(-20 until 140).map{f->val t=f/30f;val x=t0.copy(t=t.coerceAtMost(3.19f));val s=Portieri.secondi(x);val mo=Portieri.mossa(x);val an=Portieri.direzione(x);val pp=Portieri.posizione(x.copy(t=x.t.coerceAtLeast(0f)))
   val tenuta=es==ScenaTiro.Esito.PARATA&&t>=t0.volo; val nome=if(t<0||Portieri.guarda(x)||Portieri.attende(x))"pronto" else if(s==null)"tiene" else if(mo.lati)Scena83K.conLato(mo.nome,Portieri.lato(x),an) else mo.nome
   val k=(t/t0.volo).coerceIn(0f,if(es==ScenaTiro.Esito.PARATA)1f else 1.4f);val z=(if(al)1.9f else .5f)*sin(k*PI.toFloat()*.5f)
   Scena83K.stato(t0.daX+(t0.aX-t0.daX)*k,t0.daY+(t0.aY-t0.daY)*k,if(t<0)0f else z,8,false,.5f to .5f,false,-1,listOf(Scena83K.Uomo(pp.first,pp.second,0f,an,nome,if(s==null||nome=="pronto")(t*.3f+3)%1f else (s/mo.durata).coerceIn(0f,.999f)),Scena83K.Uomo(.103f,.806f,0f,atan2((t0.aY-t0.daY)*68,(t0.aX-t0.daX)*105),if(t<-.3f)"vigile" else if(t<.4f)"tiro" else "fermo",if(t in -.3f.. .4f)FigureHD.puntoCalcio((t+.3f)/.7f,true) else (t*.3f+3)%1f)),null,cine=floatArrayOf(-43.0f,1.7f,-3.5f,-49.2f,.7f,-1.2f,48f),tiene=if(tenuta)0 else -1,come=if(tenuta)1 else 0)}
  scena(nn,listOf(asp(0,true,true,1,"Selva"),asp(1,false,false,10,"Colella")),st)} }
 run{ for(sc in FotoSquadra.Schema.values())for(dr in listOf(true,false)){val seme=(0..999).first{FotoSquadra.schema(it)==sc};val st=(0 until 60).map{f->val t=f/30f;val L=FotoSquadra.posti(seme)
   Scena83K.stato(px(.02f),py(-11.45f),0f,8,false,.5f to .5f,true,-1,L.mapIndexed{i,s->Scena83K.Uomo(px(s.x),py(s.z),0f,-PI.toFloat()/2,s.mossa,(t*.22f+i*.13f)%1f)},null,cine=Intro83K.cineFoto(t,dr,FotoSquadra.centro(L)),occhi=false)}
  scena((if(dr)"foto" else "fotol")+sc.ordinal,(0..10).map{asp(it,false,it==10,intArrayOf(10,4,7,8,5,11,1,3,6,9,2)[it],"Santoro")},st)} }
 java.io.File(a[0]).writeText(out.append(']').toString()) }
