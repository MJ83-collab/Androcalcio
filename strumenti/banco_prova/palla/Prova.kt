package it.androcalcio.ui
import androidx.compose.ui.geometry.Offset
import it.androcalcio.engine.*
import kotlinx.coroutines.*
import kotlin.math.*
import kotlin.random.Random
val casaF=listOf(.04f to .5f,.2f to .15f,.18f to .38f,.18f to .62f,.2f to .85f,.42f to .15f,.38f to .4f,.38f to .6f,.42f to .85f,.6f to .4f,.6f to .6f)
fun main(){ val r=Random(3)
 var salto=0f;var nS=0;var dove="";val durate=HashMap<String,MutableList<Float>>();var persi=0;var fatti=0
 val hz=listOf(120f,60f)
 for(giro in 0 until 60){ val dt=1f/hz[giro%2]*(if(giro%5==0)4f else 1f); val sim=PallonePista(); sim.terreno=PallaFisica.terreno(Meteo.Tempo.values()[giro%Meteo.Tempo.values().size],Meteo.Campo.values()[giro%Meteo.Campo.values().size]); if(giro%3==0) sim.vento=Vento.Stato(2,.6f,.8f)
  sim.ids=LongArray(22){i->if(i==1+giro%10)7L+giro else 1000L+i}; sim.atleti=Array(22){Duelli.Atleta(qu=30+r.nextInt(65))}; sim.contrasti=giro%2==0; if(giro%2==1) sim.inizioRecita(true)
  val pos=Array(22){i->val q=casaF[i%11];if(i<11)Offset(q.first,q.second) else Offset(1-q.first,q.second)};val v=FloatArray(44)
  var pp=-1;var pr="";var px=sim.x;var py=sim.y;var pz=sim.z;var tot=0f
  fun passo(cosa:String,conta:Boolean){
   for(i in 0..21){ val q=casaF[i%11]; val tr=sim.scenaTiro
     if(tr!=null&&tr.t>=0&&i==(if(tr.casa)11 else 0)){pos[i]=Portieri.posizione(tr).let{a->Offset(a.first,a.second)};continue}
     val b=Offset(((if(i<11)q.first else 1-q.first)+(sim.x-.5f)*.5f).coerceIn(.03f,.97f),q.second); val g=(if(tr!=null&&tr.tiratoreId==sim.ids[i]&&tr.t<.5f)sim.rincorsa(tr) else null)?:sim.forzato(i)?:b
     var vx=(g.x-pos[i].x)*2.4f;var vy=(g.y-pos[i].y)*2.4f;val m=hypot(vx,vy);if(m>.095f){vx*=.095f/m;vy*=.095f/m};val a=min(1f,dt*4.5f);v[2*i]+=(vx-v[2*i])*a;v[2*i+1]+=(vy-v[2*i+1])*a;pos[i]=Offset(pos[i].x+v[2*i]*dt,pos[i].y+v[2*i+1]*dt)}
   sim.avanza(dt,pos.toList()); val X=sim.x+sim.dx;val Y=sim.y+sim.dy
   val d=sqrt(((X-px)*105).pow(2)+((Y-py)*68).pow(2)+((sim.z-pz)*6).pow(2))
   if(conta&&d-42f*dt>salto){salto=d-42f*dt;dove="$cosa giro $giro d=$d dt=$dt poss=${sim.possessore} t=$tot"}; if(conta&&d-42f*dt>.2f&&nS++<14)println("SCATTO $cosa g$giro d=${"%.2f".format(d)} dt=$dt poss $pp->${sim.possessore} rec=${sim.recupero?.first} z ${pz*6}->${sim.z*6} rea=${sim.reazioni.size}");pp=sim.possessore;px=X;py=Y;pz=sim.z; check(!X.isNaN())}
  repeat(3){passo("avvio",false)}
  fun fai(cosa:String,b:suspend()->Unit){ val j=CoroutineScope(Dispatchers.Unconfined).launch{b()}; var t=0f; var primo=true; while(j.isActive&&t<15f){passo(cosa,!primo);primo=false;t+=dt;tot+=t}; if(j.isActive){persi++;println("BLOCCATO $cosa giro $giro");j.cancel()}; durate.getOrPut(cosa){ArrayList()}.add(t);fatti++ }
  fai("palla a squadra"){sim.passa(0..10,Offset(sim.x,sim.y),.2f)}
  for(k in 0..14){ sim.persa=false; val c=sim.possessore in 0..10; val sq=if(c)0..10 else 11..21; val dir=if(c)1 else -1
   fai("porta"){sim.porta(Offset((sim.x+dir*.05f).coerceIn(.1f,.9f),sim.y),.03f,.9f)}
   if(!sim.persa){val m=Offset((sim.x+dir*(r.nextFloat()*.2f-.03f)).coerceIn(.1f,.85f),(sim.y+(r.nextFloat()-.5f)*.45f).coerceIn(.08f,.92f)); val l=k%5==4; fai(if(l)"lancio" else "passaggio"){sim.passa(sq,if(l)Offset((sim.x+dir*.35f).coerceIn(.1f,.9f),1-sim.y) else m,.2f,if(l)1f else 0f)}}}
  sim.contrasti=false
  fai("fischio"){sim.ferma("X",Offset(.72f,.3f),3f,batte=true)}; if(sim.possessore !in 1..10)println("NESSUNO BATTE giro $giro poss ${sim.possessore}"); fai("palla a squadra"){sim.passa(0..10,Offset(sim.x,sim.y),.2f)}
  val es=ScenaTiro.Esito.values()[giro%3]; val aereo=giro%4==0
  if(aereo) {fai("cross al volo"){sim.gestoAlVolo=Animazioni.Gesto.ROVESCIATA;sim.passa(0..10,Offset(.9f,.45f),.2f,.85f,.353f,preferito=1+giro%10)}
   run{ run{val i=sim.possessore;val d=if(i<0)99f else hypot((pos[i].x-sim.x)*105,(pos[i].y-sim.y)*68);println("al volo giro $giro: chi $i (marcatore ${1+giro%10}) distanza ${"%.2f".format(d)} m alto ${"%.2f".format(sim.z*6)}")} }} else fai("porta"){sim.porta(Offset(.86f,.4f),.03f,1.8f)}
  val b=ScenaTiro.bersaglio(es,true,sim.y,true)
  fai("tiro $es"){sim.calcia(true,es,Offset(b.first,b.second),.33f,if(giro%5==0).5f else 0f,7L+giro,if(aereo)TipoGol.Tipo.TESTA else TipoGol.Tipo.RASOTERRA,if(aereo).38f else 0f)}
  val h=sim.z*6; repeat((3f/dt).toInt()){passo("dopo $es",true)}
  if(giro<12) println("$es arrivo alto ${"%.2f".format(h)} m, dopo 3 s: x=${"%.1f".format(sim.x*105)} y=${"%.1f".format(sim.y*68)} z=${"%.2f".format(sim.z*6)}")
 }
 println("fatti $fatti bloccati $persi; scatto peggiore ${"%.2f".format(salto)} m ($dove)"); durate.toSortedMap().forEach{(k,l)->println("$k: n=${l.size} medio ${"%.2f".format(l.average())} max ${"%.2f".format(l.max())}")}
}
