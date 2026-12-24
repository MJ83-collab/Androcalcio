import it.androcalcio.engine.EffettiSpeciali as E
import androidx.compose.ui.geometry.*
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import it.androcalcio.engine.*
import it.androcalcio.ui.components.*
import java.awt.*
import java.awt.image.BufferedImage
import javax.imageio.ImageIO
val casa=Color(0xFFC81E32) to Color(0xFFF6F2E8); val osp=Color(0xFF1FA0B4) to Color(0xFF14285A)
fun lg(c:Color):Long=0xFF000000L or ((c.red*255).toLong() shl 16) or ((c.green*255).toLong() shl 8) or (c.blue*255).toLong()
fun kit(c:Pair<Color,Color>,st:Maglie.Stile)=Maglie.Kit(st,lg(c.first),lg(c.second),lg(c.second),Maglie.Colletto.V,true)
fun sp(co:Pubblico.Coreo?,gol:Float?,ora:Long)=SpettacoloVista(co,7L,"IL MISTER HA UN PIANO. NOI UN PANINO","Varese","VARES","LECCO",if(gol!=null)2 else 1,1,63,listOf("Osso Duro","Officina Saetta","Can Bagnato"),if(gol!=null)ora-(gol*1e9).toLong() else 0L,true)
class Scena(val cam:Prospettiva,val co:Pubblico.Coreo?,val gol:Float?=null,val w:Int=800,val h:Int=360,val sera:Boolean=false,val meteo:Meteo.Tempo?=null){
 val mem=Animazioni.Memoria(); var bx=.5f;var by=.8f;var omini:List<Omino3D> = emptyList(); val ns0=System.nanoTime()
 fun omino(i:Int,x:Float,y:Float,c:Boolean,f:Animazioni.Gesto?=null,ft:Float=0f,ang:Float?=null)=Omino3D(x,y,(if(c)casa else osp).first,if(c)Color(0xFF14285A) else Color.White,if(c)casa.second else osp.second,listOf(Color(0xFFF1C9A0),Color(0xFFC68B5E),Color(0xFF8D5A3B),Color(0xFFE8B98F))[i%4],listOf(Color(0xFF3A2A1A),Color(0xFF111111),Color(0xFFC9A04A),Color(0xFF5A3A1A))[(i*3)%4],c,id=100L+i,ruolo=if(i==0)"P" else "",num=i+2,kit=kit(if(c)casa else osp,if(c)Maglie.Stile.BANDA else Maglie.Stile.CERCHI),forza=f,forzaT=ft)
 fun passo(dt:Float){ Animazioni.aggiorna(mem,omini.map{Animazioni.Giocatore(it.id,(it.x-.5f)*105,(it.y-.5f)*68,it.casa,false)},(bx-.5f)*105,(by-.5f)*68,dt);cam.segui(bx,by,dt) }
 fun fotogramma(sec:Float,scala:Int=2):BufferedImage{ val im=BufferedImage(w,h,1);val g=im.createGraphics();g.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON)
  val d=DrawScope(g,Size(w.toFloat(),h.toFloat()));val ora=ns0+(sec*1e9).toLong();it.androcalcio.ui.CartelliCampo.nomi=listOf("Osso Duro","Officina Saetta","Can Bagnato","Banca del Borgo")
  val s=sp(co,gol?.plus(sec),ora);val tf=TifoVista(if(gol!=null)Tifo.Gesto.SALTANO else Tifo.Gesto.NORMALE,Tifo.Gesto.NORMALE,ns0-(1e9).toLong(),12f,1f,casa,osp,s);Orologio.ora=ora
  with(d){ cam.schermo(size.width,size.height,true); fun p(x:Float,y:Float,q:Float=0f):Offset{val v=cam.proietta(x,y,q);return Offset(v.x,v.y)};val sc=cam.proietta(.5f+cam.tx/105,.5f+cam.ty/68).pxMetro
   if(cam.yaw==0f){tribuna(cam,ora,tf);drawRect(Color(0xFF2B6E22),Offset(0f,p(.5f,1.04f).y),size)} else drawRect(Color(0xFF2B6E22))
   strisce(::p,false);grana(cam,sc,1.8f);linee(::p,sc);if(cam.yaw!=0f)stadio3D(cam,ora,tf)
   porta(::p,0f,sc);porta(::p,1f,sc);bandierine(::p,sc);if(sera)luciSera3D()
   dopo?.invoke(this)
   var pd=false;val pt=p(bx,by)
   if(sp2!=null){panchine(cam);val g=genteInPanchina(s,tf,ora,2);Animazioni.aggiorna(mem2,g.map{Animazioni.Giocatore(it.id,(it.x-.5f)*105,(it.y-.5f)*68,it.casa,false,false)},(bx-.5f)*105,(by-.5f)*68,.03f)}
   for(o in (omini+(if(sp2!=null)genteInPanchina(s,tf,ora,2) else emptyList())).sortedByDescending{cam.prof((it.x-.5f)*105,(it.y-.5f)*68,0f)}){ if(!pd&&pt.y<p(o.x,o.y).y){palla(::p,bx,by,quota,cam.proietta(bx,by).pxMetro);pd=true};atletaHD(o,(o.x-.5f)*105,(o.y-.5f)*68,cam,mem.st[o.id]?:mem2.st[o.id],sera) }
   if(!pd)palla(::p,bx,by,quota,cam.proietta(bx,by).pxMetro)
   if(cam.yaw==0f)fumoInCampo(cam,s,tf,ora,2)
   sopra?.invoke(this,::p){a,b->cam.proietta(a,b).pxMetro};cielo3D(meteo,ora,sc) }
  val o=BufferedImage(w*scala,h*scala,1);o.createGraphics().drawImage(im,0,0,w*scala,h*scala,null);return o }
 var dopo:((DrawScope)->Unit)?=null; var sopra:(DrawScope.((Float,Float,Float)->Offset,(Float,Float)->Float)->Unit)?=null; var quota=0f; var sp2:Int?=null; val mem2=Animazioni.Memoria() }
object Orologio{var ora=0L}
fun salva(i:BufferedImage,n:String){ImageIO.write(i,"png",java.io.File(n))}
fun folla(s:Scena,cx:Float,cy:Float,n:Int=9){val r=java.util.Random(4);s.omini=(0 until n).map{i->s.omino(i+1,cx+(r.nextFloat()-.5f)*.3f,cy+(r.nextFloat()-.5f)*.36f,i%2==0)}}
fun squadre(s:Scena,cx:Float,cy:Float,n:Int,sp:Float=.3f){val r=java.util.Random(9);s.omini=(0 until n).map{i->s.omino(i+1,cx+(r.nextFloat()-.5f)*sp,cy+(r.nextFloat()-.5f)*sp*1.2f,i%2==0)}}
fun nitido(i:BufferedImage,k:Int):BufferedImage{val o=BufferedImage(i.width*k,i.height*k,1);val g=o.createGraphics();g.drawImage(i,0,0,o.width,o.height,null);return o}
fun main(a:Array<String>){ if(a.getOrNull(1)!="vecchi")FigureVista.carica(android.content.Context());when(a[0]){
 // giocatori nuovi alla grandezza vera del gioco: 980x448 punti, come sul telefono di Marco in orizzontale
 "partita"->{ val s=Scena(Prospettiva().also{it.mostraTribuna=true},Pubblico.Coreo.FUMOGENI,w=980,h=448);s.bx=.62f;s.by=.55f;squadre(s,.62f,.55f,16,.24f);s.cam.salta(.62f,.55f)
   val dir=s.omini.mapIndexed{i,_->i*2.399};val v=s.omini.mapIndexed{i,_->listOf(6.5f,5f,1.4f,7.5f,0f,6f,3.5f)[i%7]};repeat(70){s.omini=s.omini.mapIndexed{i,o->o.copy(x=o.x+(v[i]/60/105*Math.cos(dir[i])).toFloat(),y=o.y+(v[i]/60/68*Math.sin(dir[i])).toFloat())};s.passo(1/60f)}
   salva(s.fotogramma(1f,1),"partita.png") }
 "festa"->{ val L=listOf(Esultanza.Tipo.ISS_PUGNO,Esultanza.Tipo.ISS_GINOCCHIA,Esultanza.Tipo.AEROPLANO,Esultanza.Tipo.SALTI_CERCHIO,Esultanza.Tipo.CULLA_GRUPPO,Esultanza.Tipo.GALLINA)
  L.forEachIndexed{n,tipo->val s=Scena(Prospettiva(vistaMetri=14f,distanza=4f,altezza=7f,taglio=0f),Pubblico.Coreo.FUMOGENI,1f,w=980,h=448);s.bx=.8f;s.by=.6f;squadre(s,.76f,.6f,12,.2f);var t=0f
   val pos=s.omini.withIndex().filter{it.value.casa}.associate{it.index to Esultanza.Pt(it.value.x,it.value.y)};val mc=pos.keys.first();val pi=Esultanza.piano(tipo,true,mc,pos);val fine=if(n%2==0)1.9f else 6.3f
   s.cam.zoomForzato=1f;while(t<fine){t+=1/60f;s.omini=s.omini.mapIndexed{i,o->if(!o.casa)o.copy(pose=Esultanza.DELUSO) else {val p=pi.getValue(i);val dx=(p.dove.x-o.x)*105;val dy=(p.dove.y-o.y)*68;val d=Math.hypot(dx.toDouble(),dy.toDouble()).toFloat();val q=if(t<p.parte||d<.1f)0f else minOf(1f,6.5f/60/d);o.copy(x=o.x+dx*q/105,y=o.y+dy*q/68,pose=if(i==mc)Esultanza.poseMarcatoreFasi(tipo,t) else Esultanza.poseCompagnoFasi(tipo,t,i,p.partecipa))}}
    val m=s.omini[mc];s.bx=m.x;s.by=m.y;s.cam.zoomForzato=Esultanza.zoom(t);s.passo(1/60f);s.cam.segui(m.x,m.y+.07f,1/60f)}
   s.by-=.02f;salva(s.fotogramma(t,1),"festa$n.png")} }
 // filmato: 4 s di gioco e un'esultanza intera, fotogrammi in film/
 "film"->{ java.io.File("film").mkdirs();var n=0;val fps=30;fun out(s:Scena,t:Float)=ImageIO.write(s.fotogramma(t,1),"jpg",java.io.File("film/%04d.jpg".format(n++)))
  run{val s=Scena(Prospettiva().also{it.mostraTribuna=true},Pubblico.Coreo.FUMOGENI,w=980,h=448);s.bx=.42f;s.by=.55f;squadre(s,.46f,.56f,16,.26f);s.cam.salta(.42f,.55f)
   val r=java.util.Random(3);val v=s.omini.map{4.5f+3.5f*r.nextFloat()};val a=s.omini.map{(r.nextFloat()-.5f)*.9f};var t=0f;var da=0;var a2=1;var tp=0f;s.bx=s.omini[0].x;s.by=s.omini[0].y;while(t<7f){repeat(2){t+=1/60f;tp+=1/60f;if(tp>1.1f){tp=0f;da=a2;a2=(a2+5)%16};val z0=s.omini[da];val z1=s.omini[a2];val q0=((tp-.45f)/.6f).coerceIn(0f,1f);s.bx=z0.x+.005f+(z1.x-z0.x)*q0;s.by=z0.y+(z1.y-z0.y)*q0
     s.omini=s.omini.mapIndexed{i,o->val g=a[i]+.8*Math.sin(t*.9+i);val q=if(i%6==5)1.5f else v[i];val w=if(t<.6f)q*t/.6f else q;o.copy(x=o.x+(w/60/105*Math.cos(g)).toFloat(),y=o.y+(w/60/68*Math.sin(g)).toFloat())};s.passo(1/60f)};out(s,t)}}
  for(tipo in listOf(Esultanza.Tipo.ISS_PUGNO,Esultanza.Tipo.GINOCCHIA,Esultanza.Tipo.CAPRIOLA)){val s=Scena(Prospettiva(vistaMetri=14f,distanza=4f,altezza=7f,taglio=0f,inseguimento=.1f),Pubblico.Coreo.FUMOGENI,1f,w=980,h=448);squadre(s,.8f,.68f,14,.2f);var t=0f
   val pos=s.omini.withIndex().filter{it.value.casa}.associate{it.index to Esultanza.Pt(it.value.x,it.value.y)};val mc=pos.keys.first();val pi=Esultanza.piano(tipo,true,mc,pos);s.bx=.99f;s.by=.5f;s.cam.salta(s.omini[mc].x,s.omini[mc].y+.07f)
   while(t<7f){repeat(2){t+=1/60f;s.omini=s.omini.mapIndexed{i,o->if(!o.casa)o.copy(pose=Esultanza.DELUSO) else {val p=pi.getValue(i);val dx=(p.dove.x-o.x)*105;val dy=(p.dove.y-o.y)*68;val d=Math.hypot(dx.toDouble(),dy.toDouble()).toFloat();val q=if(t<p.parte||d<.1f)0f else minOf(1f,6.5f/60/d);o.copy(x=o.x+dx*q/105,y=o.y+dy*q/68,pose=if(i==mc)Esultanza.poseMarcatoreFasi(tipo,t) else Esultanza.poseCompagnoFasi(tipo,t,i,p.partecipa))}}
     val m=s.omini[mc];s.cam.zoomForzato=Esultanza.zoom(t);s.bx=m.x;s.by=m.y+.07f;s.passo(1/60f)};s.bx=.99f;s.by=.5f;out(s,t)}} }
 // tiro (sopra) e passaggio (sotto) nella scena ISS e da vicino
 "calci"->{ val o=BufferedImage(8*200,4*200,1);val g=o.createGraphics();for(r in 0..3)for(k in 0 until 8){val c=if(r%2==0)Prospettiva() else Prospettiva(vistaMetri=14f,distanza=4f,altezza=7f,taglio=0f);c.zoomForzato=2f;val s=Scena(c,null,w=200,h=200);val ge=if(r<2)Animazioni.Gesto.CALCIO else Animazioni.Gesto.PASSAGGIO;val t=k/7f;s.omini=listOf(s.omino(3,.5f,.5f,true,ge,t));val dopo=maxOf(0f,t-.43f);s.bx=.503f;s.by=.5f;c.salta(.5f,.5f);repeat(90){s.passo(1/60f)};s.bx=.503f+dopo*.02f;g.drawImage(s.fotogramma(0f,1),k*200,r*200,null)};salva(o,"calci.png") }
 // Biagio: le tre scene a bordo campo, 5 fotogrammi l'una, e il titolo dell'intro
 "biagio"->{ BiagioFigure.carica(android.content.Context());for((n,sc) in it.androcalcio.engine.Biagio.Scena.values().withIndex()){val o=BufferedImage(490*3,300*2,1);val g=o.createGraphics();val r=BiagioRegia(5);val bx=if(sc==it.androcalcio.engine.Biagio.Scena.PIPI).93f else .5f;r.forza(sc,bx,.95f);val s=Scena(Prospettiva().also{it.mostraTribuna=true},Pubblico.Coreo.FUMOGENI,w=980,h=600);s.bx=bx;s.by=.93f;s.cam.salta(bx,.93f);val base=(1..5).map{s.omino(it,bx+(it-3)*.05f,.80f+.02f*(it%3),it%2==0)};var t=0f;var k=0;val tt=listOf(1.2f,3.2f,4.9f,5.6f,6.7f,8.0f);var ns=1L
   while(k<6){t+=1/60f;ns+=16_666_667L;val b=r.aggiorna(ns,bx,.93f);s.omini=base+listOfNotNull(b?.quarto?.let{q->Omino3D(q.x,q.y,Color(0xFF1A1D26),Color(0xFFE8E8E8),Color(0xFF14161C),Color(0xFFE8B98F),Color(0xFF6B6B72),casa=false,id=-890L,forza=q.gesto,forzaT=q.t)})+(b?.addetti()?:emptyList());s.passo(1/60f)
    if(t>=tt[k]){s.dopo={d->if(b!=null){d.biagioInCampo(b,s.cam);d.biagioSopra(b,s.cam)}};g.drawImage(s.fotogramma(t,1),k%3*490,k/3*300,490,300,null);k++}};salva(o,"biagio$n.png")} }
  // le scenette (DA=quante saltarne) in un filmato: 20 fotogrammi al secondo, telecamera ferma
 "biagiofilm"->{ BiagioFigure.carica(android.content.Context());java.io.File("bf").mkdirs();var n=0;for(sc in BiagioScenette.TUTTE.drop(System.getenv("DA")?.toInt()?:0)){val r=BiagioRegia(5);r.forza(sc,.5f,.95f);val s=Scena(Prospettiva().also{it.mostraTribuna=true},Pubblico.Coreo.FUMOGENI,w=980,h=600);s.bx=.5f;s.by=.93f;s.cam.salta(.5f,.93f);val base=(1..5).map{s.omino(it,.5f+(it-3)*.05f,.80f+.02f*(it%3),it%2==0)};var ns=1L;var q=0
   while(true){ns+=16_666_667L;val b=r.aggiorna(ns,.5f,.93f)?:break;s.omini=base+b.addetti();s.passo(1/60f);if(q++%3==0){s.dopo={d->d.biagioInCampo(b,s.cam);d.biagioSopra(b,s.cam)};val im=s.fotogramma(q/60f,1);val o=BufferedImage(980,330,1);o.createGraphics().drawImage(im,0,0,980,330,0,120,980,450,null);ImageIO.write(o,"jpg",java.io.File("bf/%05d.jpg".format(n++)))}}}}
 "titolo"->{ BiagioFigure.carica(android.content.Context());val o=BufferedImage(1080,560,1);val g=o.createGraphics();listOf(1.2f,3.2f,5f).forEachIndexed{i,t->val im=BufferedImage(1080,2400,1);val gg=im.createGraphics();gg.color=java.awt.Color(110,150,80);gg.fillRect(0,0,1080,2400);val d=DrawScope(gg,Size(1080f,2400f));with(BiagioTitolo){d.biagioNelTitolo(t,32.4f,1680f+32.4f*6.2f)};g.drawImage(im,i*360,0,i*360+360,560,0,1300,1080,2400-0+0-0,null)};salva(o,"titolo.png") }
 "spesa"->{ val f=FigureVista.figure!!;var t=System.nanoTime();var n=0;val ve=FigureHD.Vestito(FigureHD.Tinta(0xE0A078,0x222222,-1,0xC02020,0xFFFFFF,0xFFFFFF,Maglie.Stile.STRISCE,0xC02020,0xFFFFFF,0,0,false,10,0xFFFFFF));for(e in listOf(48f,28f,10f)){repeat(3){r->t=System.nanoTime();n=0;for(q in 0 until 16)for(d in 0 until 16){FigureHD.colora(f.apri(f.voce("corre",e)!!,q,d,2),ve);n++};if(r==2)println("elev $e: ${(System.nanoTime()-t)/1e6/n} ms a figura")}} }

 "stadio"->{ val L=listOf(Triple(Prospettiva().also{it.mostraTribuna=true},Pubblico.Coreo.FUMOGENI,null),Triple(Prospettiva().also{it.mostraTribuna=true},Pubblico.Coreo.SCRITTA_FORZA,1.5f),Triple(Prospettiva(vistaMetri=30f,distanza=26f,altezza=30f,taglio=0f),Pubblico.Coreo.FUMOGENI,null),Triple(Prospettiva(vistaMetri=34f,distanza=4f,altezza=15f,taglio=0f),Pubblico.Coreo.SCRITTA_FORZA,5f),
   Triple(Prospettiva(vistaMetri=34f,distanza=4f,altezza=15f,taglio=0f),Pubblico.Coreo.BANDIERA_GIGANTE,null),Triple(Prospettiva(vistaMetri=24f,arretra=15f,altezza=7f,taglio=0f,yaw=-(Math.PI/2).toFloat()),Pubblico.Coreo.MOSAICO_CUORE,3f))
  L.forEachIndexed{i,(c,co,g)->val s=Scena(c,co,g);s.bx=when(i){0->.3f;1->.7f;5->.2f;else->.45f};s.by=if(i==5).5f else .9f;folla(s,s.bx,s.by-.12f,14);c.salta(s.bx,s.by);repeat(90){k->s.omini=s.omini.mapIndexed{j,o->o.copy(x=o.x+.0009f*(if(j%2==0)1 else -1)*(j%3))};s.passo(1/60f)};salva(s.fotogramma(1.2f+i*5,1),"st$i.png")} }
 // effetti speciali e Modalita' Testoni in retroHD: tiro di fuoco, arcobaleno, gol, festa, contrasto, testoni
 "effetti"->{ val o=BufferedImage(1440,1080,1);val gr=o.createGraphics()
  for(n in 0 until 6){ val ass=n>=4;val s=Scena(Prospettiva().also{it.mostraTribuna=true},null,w=720,h=360,sera=n%2==0);val m=E.Memoria(4+n);val x0=if(n<3).72f else .5f;squadre(s,x0+.06f,.55f,9);s.cam.salta(x0,.55f)
   val tipo=if(n==1)TipoGol.Tipo.A_GIRO else TipoGol.Tipo.RASOTERRA;val t0=ScenaTiro.Tiro(true,ScenaTiro.Esito.GOL,.70f,.52f,1.01f,.51f,0f,.9f,3L,false,tipo);var f=0;val fine=when(n){0,1->35;2->64;3->150;4->400;else->1500}
   while(f<fine){f++;val t=f/60f;val k=(t/.9f).coerceIn(0f,1f);if(n<3){s.bx=.70f+.31f*k;s.by=.52f-.01f*k;s.quota=.22f*k} else {s.bx=.5f;s.by=.5f}
    val g=if(n==4&&f%120>60)Animazioni.Gesto.INCIAMPO else if(n==5&&f%200>120)Animazioni.Gesto.PROTESTA else null
    if(ass)s.omini=s.omini.mapIndexed{i,q->q.copy(testa=E.TESTONE*(m.teste[q.id]?:1f),corpo=m.corpi[q.id]?:1f,forza=if(i<3)g else null,forzaT=.4f)}
    s.passo(1/60f);val u=s.omini.mapIndexed{i,q->E.Uomo(q.id,q.x*105,q.y*68,q.casa,false,(if(i<3)g else null)?:Animazioni.Gesto.NESSUNO)}
    val sc=E.Scena(1/60f,s.bx*105,s.by*68,s.quota*6,u,if(n<3)t0.copy(t=t) else null,festa=if(n==3)E.Festa(52.5f,34f,t,true,true,3,true) else null,assurda=ass,fermo=if(ass&&f>fine-200)"FALLO" else null,casa=0xC62828 to 0xFFFFFF)
    E.passo(m,sc);if(f==fine){s.sopra={q,me->effettiVista(m,sc,q,me)};gr.drawImage(s.fotogramma(t,1),n%2*720,n/2*360,null)}} }
  salva(o,"effetti.png") }
 "vicino"->{ val g=Animazioni.Gesto.values().filter{it.durata>0};val o=BufferedImage(1520,900,1);val gr=o.createGraphics();g.take(16).forEachIndexed{i,ge->val c=Prospettiva(vistaMetri=3.1f,distanza=-24f,altezza=6f,taglio=0f);val s=Scena(c,null,w=190,h=225);s.omini=listOf(s.omino(3+i%4,.5f,.5f,i%2==0,ge,if(ge==Animazioni.Gesto.TUFFO).35f else .5f));s.bx=.6f;s.by=.45f;repeat(40){s.passo(1/60f)};c.salta(.5f,.5f);gr.drawImage(s.fotogramma(0f,1),i%8*190,i/8*225,null)}
   listOf(1.2f,3.5f,6f,9f).forEachIndexed{r,v->for(k in 0..1){val c=Prospettiva(vistaMetri=3.1f,distanza=-24f,altezza=6f,taglio=0f);val s=Scena(c,null,w=190,h=225);val a=if(k==0)0.6 else 2.6;var x=.5f;var y=.5f;s.omini=listOf(s.omino(r+k,x,y,k==0));repeat(75+r*7){x+=(v/60/105*Math.cos(a)).toFloat();y+=(v/60/68*Math.sin(a)*(if(k==0)1 else -1)).toFloat();s.omini=listOf(s.omini[0].copy(x=x,y=y));s.passo(1/60f)};c.salta(x,y);gr.drawImage(s.fotogramma(0f,1),(r*2+k)*190,450,null)}}
   salva(o.getSubimage(0,0,1520,675),"vicino.png") }
 "nuove"->{ val o=BufferedImage(1520,450*2+360,1);val gr=o.createGraphics();val G=Animazioni.Gesto.TUFFO
   for(st in 0..3)for(k in 0..1){val c=Prospettiva(vistaMetri=3.6f,distanza=-24f,altezza=6f,taglio=0f,yaw=0f);val s=Scena(c,null,w=190,h=225,sera=k==1);s.omini=listOf(s.omino(4,.5f,.5f,true,G,.3f+k*.12f).copy(forzaStile=st,forzaEsito=1,ruolo="P",guanti=Color(0xFFFF7A28)));s.bx=.5f;s.by=.3f;repeat(40){s.passo(1/60f)};c.salta(.5f,.5f);s.by=.45f;gr.drawImage(s.fotogramma(0f,1),(st*2+k)*190,0,null)}
   for(st in 0..3)for(k in 0..1){val c=Prospettiva(vistaMetri=3.6f,distanza=-24f,altezza=6f,taglio=0f);val s=Scena(c,null,w=190,h=225);s.omini=listOf(s.omino(5+st,.5f,.5f,st%2==0,Animazioni.Gesto.INCIAMPO,.3f+k*.3f).copy(forzaStile=st,sporco=.3f+.2f*st));s.bx=.6f;s.by=.45f;repeat(40){s.passo(1/60f)};c.salta(.5f,.5f);gr.drawImage(s.fotogramma(0f,1),(st*2+k)*190,225,null)}
   var x0=0;for(g in listOf(null,3f)){val c=Prospettiva(vistaMetri=16f,distanza=4f,altezza=15f,taglio=0f);val s=Scena(c,if(g==null)Pubblico.Coreo.SCRITTA_DERBY else Pubblico.Coreo.SCRITTA_FINALE,g,w=760,h=450,sera=g!=null);s.sp2=1;s.bx=.45f;s.by=.86f;folla(s,.42f,.8f,8);c.salta(.45f,.86f);for(k in 0 until 80){RegistroAzione.passo(k*50_000_000L,s.omini,.7f+k*.0038f,.6f-k*.0014f,0f,null)};if(g!=null)RegistroAzione.passo(99L,s.omini,.5f,.5f,0f,4.4f);repeat(60){s.passo(1/60f)};s.fotogramma(0f,1);gr.drawImage(s.fotogramma(2.2f,1),x0,450,null);x0+=760}
   var k=0;for(st in SpotMarketing.Stile.values())for(u in listOf(.25f,.7f)){val b=BufferedImage(280,144,1);val d=DrawScope(b.createGraphics(),Size(280f,144f));d.spotSchermo(listOf("Osso Duro","Officina Saetta","Can Bagnato")[st.ordinal],SpotMarketing.Scelta(2+st.ordinal,st),u,false);gr.drawImage(b,k*250,905,240,124,null);k++}
   salva(o,"nuove.png") }
 "difesa"->{ val o=BufferedImage(1520,6*200,1);val gr=o.createGraphics();fun riga(r:Int,f:(Scena,Int)->Omino3D){for(k in 0 until 8){val c=Prospettiva(vistaMetri=3.6f,distanza=-24f,altezza=6f,taglio=0f,yaw=0f);val s=Scena(c,null,w=190,h=200);s.omini=listOf(f(s,k));s.bx=.5f;s.by=.3f;repeat(40){s.passo(1/60f)};c.salta(.5f,.5f);s.by=.45f;gr.drawImage(s.fotogramma(0f,1),k*190,r*200,null)}}
   for((r,e)in listOf(0 to 1,1 to 0))riga(r){s,k->s.omino(4,.5f,.5f,true,Animazioni.Gesto.TUFFO,k*.32f+.1f).copy(forzaEsito=e,ruolo="P",guanti=Color(0xFFFF7A28))}
   for((r,g)in listOf(2 to Animazioni.Gesto.SCIVOLATA,3 to Animazioni.Gesto.AFFONDO,4 to Animazioni.Gesto.MURO))riga(r){s,k->s.omino(5,.5f,.5f,false,g,k/7.5f)}
   for(k in 0 until 8){val c=Prospettiva(vistaMetri=6f,distanza=-24f,altezza=6f,taglio=0f,yaw=0f);val s=Scena(c,null,w=190,h=200);val m=Animazioni.Stato();val u=BiagioRegia(3L);u.forza(listOf(Biagio.Scena.TI_VEDO_MISTER,Biagio.Scena.RIPORTARLA_MAI,Biagio.Scena.RACCATTAPALLE_DELL_ANNO,Biagio.Scena.TU_SEI_LIBERO)[k/2],.5f,.3f);var b:BiagioOra?=null;val mm=Animazioni.Memoria();var ns=1L;repeat(if(k%2==0)30 else 78){ns+=16_666_667L;b=u.aggiorna(ns,.5f,.3f);Animazioni.aggiorna(mm,b!!.addetti().map{Animazioni.Giocatore(it.id,(it.x-.5f)*105,(it.y-.5f)*68,false,false,false)},0f,0f,1/60f)}
    val a=b!!.addetti()[0];c.salta(a.x,a.y);s.dopo={d->d.atletaHD(a,(a.x-.5f)*105,(a.y-.5f)*68,c,mm.st[a.id],false);d.biagioInCampo(b!!,c);d.biagioSopra(b!!,c){i->mm.st[-891L-i]?.mano}};s.bx=a.x;s.by=.9f;gr.drawImage(s.fotogramma(0f,1),k*190,1000,null)}
   salva(o,"difesa.png") }
 "corsa"->{ val o=BufferedImage(1440,3*250,1);val g=o.createGraphics();listOf(1.4f,4f,8.5f).forEachIndexed{r,v->val c=Prospettiva(vistaMetri=6f,distanza=-20f,altezza=6f,taglio=0f);val s=Scena(c,null,w=180,h=250);var x=.4f;s.omini=listOf(s.omino(3,x,.5f,true));repeat(90){x+=v/60/105;s.omini=listOf(s.omini[0].copy(x=x));s.passo(1/60f)}
   val per=Andatura.ciclo(v)/v;for(k in 0 until 8){val n=(per/8*240).toInt();repeat(n){x+=v/240/105;s.omini=listOf(s.omini[0].copy(x=x));s.passo(1/240f)};s.bx=x;s.by=.5f;c.salta(x,.5f);s.bx=.9f;g.drawImage(s.fotogramma(0f,1),k*180,r*250,null)}};salva(o,"corsa.png") }
 "tempo"->{ val s=Scena(Prospettiva(),Pubblico.Coreo.FUMO_E_TORCE,1f);s.bx=.5f;s.by=.85f;folla(s,.5f,.8f,22);s.cam.salta(.5f,.85f);s.passo(1/60f);repeat(60){s.fotogramma(it/60f,1)};val t=System.nanoTime();repeat(120){s.fotogramma(it/60f,1)};println("ms per fotogramma ${(System.nanoTime()-t)/120e6}") }
 }}
