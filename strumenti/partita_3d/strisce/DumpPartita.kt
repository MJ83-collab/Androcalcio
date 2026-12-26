package dump
import it.androcalcio.engine.*
import kotlin.math.*
class O(val x:Float,val y:Float,val id:Long,val casa:Boolean,val ruolo:String,val attesa:Boolean=false,val marca:Boolean=false){val forza:Animazioni.Gesto?=null;val forzaT=0f;val forzaLato=1f;val mossa:String?=null;val mossaK=0f;val mossaLati=false;val seduto=false;val braccia=false;val diSpalle=false;val pose=Esultanza.Pose.FERMA}
class Q(val bx:Float,val by:Float){val fermo=false;val tiene=0L}
    fun posa(o: O, s: Animazioni.Stato?, dt: Float, difende: Boolean, q: Q): Scena83K.Uomo {
        val ang = s?.ang ?: 0f; val vel = s?.vel ?: 0f
        val gesto = o.forza ?: s?.gesto ?: Animazioni.Gesto.NESSUNO
        // braccia larghe solo quando servono: portiere, o difensore a due passi da chi ha la palla (24/12)
        val distante = hypot((o.x - q.bx) * Falso3D.LUNGHEZZA, (o.y - q.by) * Falso3D.LARGHEZZA) > 36f
        val pronto = !q.fermo && ((o.ruolo == "P" && !distante) || s?.marca == true)
        val vigile = !q.fermo && (o.attesa || difende || o.ruolo == "P")
        val aTerra = abs(o.pose.rot) in 80f..100f && o.pose.gesto == Esultanza.Gesto.NESSUNO   // ferito: disteso sul prato o sulla barella
        val libera = gesto == Animazioni.Gesto.NESSUNO && o.mossa == null
        val m = if (o.seduto) FigureHD.Companion.Mossa("panchina", ((s?.tempo ?: 0f) * 0.15f + (abs(o.id) % 7) * 0.14f) % 1f, viso = true)
            else if (o.mossa != null) FigureHD.Companion.Mossa(if (o.mossaLati && o.mossa != "seduto_gol" && o.mossa != "pronto") Scena83K.conLato(o.mossa, o.forzaLato, ang) else o.mossa, o.mossaK.coerceIn(0f, 1f), if (o.id <= -1000L) o.pose.dy * 1.83f else 0f)
            else if (o.pose.reazione != null && vel < 0.8f) FigureHD.Companion.Mossa(o.pose.reazione!!.mossa, (o.pose.t * 0.5f + (abs(o.id) % 7) * 0.13f) % 1f)
            // marca: passi di lato e all'indietro guardando la palla; a contatto gli mette la mano sul fianco
            else if (libera && o.marca && vel in 0.7f..4.2f) FigureHD.Companion.Mossa("guardia", ((s?.fase ?: 0f) / (2f * kotlin.math.PI.toFloat()) * 1.5f) % 1f)
            else if (libera && !q.fermo && s?.marca == true && vel < 0.9f && !aTerra) FigureHD.Companion.Mossa("addosso", ((s.tempo) * 0.8f) % 1f)
            else if (aTerra) FigureHD.Companion.Mossa("disteso", 0f, o.pose.dy * 1.83f)
            else Scena83K.gesto(gesto, if (o.forza != null) o.forzaT else s?.t ?: 0f, o.forza != null, if (o.forza != null) o.forzaLato else s?.lato ?: 1f, ang)
                ?: FigureHD.mossa(o.pose, vel, (s?.fase ?: 0f) / (2f * kotlin.math.PI.toFloat()), s?.tempo ?: 0f, abs(o.id), pronto, o.braccia)
                ?: FigureHD.Companion.Mossa("pronto", 0f)
        val nome0 = if (m.nome == "corre" && vel < 4.6f) "corsetta" else m.nome
        val nome = when {
            o.id > 0L && o.id == q.tiene && nome0 in setOf("fermo","pronto","vigile") -> "tiene"
            nome0 == "fermo" && vigile -> "vigile"
            // gioco fermo: qualcuno aspetta con le mani sui fianchi
            nome0 == "fermo" && q.fermo && o.id > 0L && abs(o.id) % 5 == 2L -> "fianchi"
            else -> nome0
        }      // falcata giusta: i piedi non pattinano
        // in festa ci si gira verso la telecamera, che sta sul lato vicino (y = 0)
        val mira = if (o.diSpalle && (gesto == Animazioni.Gesto.ROVESCIATA || gesto == Animazioni.Gesto.SFORBICIATA)) ang + kotlin.math.PI.toFloat() else if (m.viso) -(PI / 2).toFloat() + ((abs(o.id) % 5) - 2) * 0.28f else ang
        val giro2 = 2f * kotlin.math.PI.toFloat()
        fun corto(a: Float): Float { var d = a % giro2; if (d > PI) d -= giro2; if (d < -PI) d += giro2; return d }
        var a = mira
        if (s != null) {
            if (!s.angFigura.isNaN()) { val d = corto(mira - s.angFigura); val p = 11f * dt.coerceIn(0f, 0.1f); a = s.angFigura + d.coerceIn(-p, p) }
            s.angFigura = a
        }
        return Scena83K.Uomo(o.x, o.y, m.salto, corto(a + m.giro), nome, m.k)
    }


fun main(a:Array<String>){val nuovo=a[1]=="n";val an=Animazioni.Memoria();val r=java.util.Random(7);val f=Formation.values().first{it.lines==listOf(4,4,2)}
 val c=f.coords();val rep=IntArray(22);Cervello.reparti(f.lines).forEachIndexed{i,v->rep[i]=v;rep[11+i]=v}
 val px=FloatArray(22);val py=FloatArray(22);val v=FloatArray(44);val st=Array(22){Passo.Stato()};var bx=.5f;var by=.5f;var pbx=.5f;var pby=.5f;var sp=0f
 var poss=9;var ric=-1;var tP=1.5f;var mx=.55f;var my=.5f;var minuto=1;val dt=1f/60;val out=StringBuilder("[");var init=true;val nf=60*a[2].toInt()
 for(n in 0 until nf){val t=n*dt;val casa=(if(ric>=0)ric else poss)<11;sp+=((if(casa).8f else -.8f)-sp)*min(1f,dt*1.2f);pbx+=(bx-pbx)*min(1f,dt*2f);pby+=(by-pby)*min(1f,dt*2f)
  fun dove(prof:Float,ny:Float,cs:Boolean,por:Boolean):Pair<Float,Float>{val seg=if(cs)1f else -1f;val at=max(seg*sp,0f);val di=max(-seg*sp,0f);val rel=if(por)prof+.02f*at else prof+(.04f+.35f*prof)*at-.10f*prof*di;val x0=((if(cs)rel else 1f-rel)+(pbx-.5f)*.3f*(if(por).15f else 1f)).coerceIn(.04f,.96f);val y0=ny+(pby-ny)*(if(por).25f else .12f+.2f*di);return x0 to y0}
  val xs=FloatArray(22);val ys=FloatArray(22);for(i in 0..10){val q=dove(c[i].first,c[i].second,true,i==0);xs[i]=q.first;ys[i]=q.second;val w=dove(c[i].first,c[i].second,false,i==0);xs[11+i]=w.first;ys[11+i]=w.second}
  val p0=xs.copyOf();val p1=ys.copyOf();Cervello.applica(xs,ys,rep,bx,by,sp);Comportamenti.applica(xs,ys,p0,p1,rep,bx,by,sp,Comportamenti.Azione(if(ric>=0)-1 else poss,ric,if(ric>=0)mx else -1f,minuto=minuto,ciclo=(t/2.2f).toInt()),FloatArray(22){.6f})
  val avv=if(poss<11)11..21 else 0..10;val pressa=avv.filter{it%11!=0}.minByOrNull{hypot((px[it]-bx)*105,(py[it]-by)*68)}!!
  for(i in 0..21){var gx=xs[i];var gy=ys[i];var imp=false
   if(i==ric||(ric<0&&i==poss)){gx=mx;gy=my;imp=true}else if(i==pressa){val q=Difesa.postoPressa(px[poss],py[poss],i<11,1.5f);gx=q.first;gy=q.second;imp=true}
   if(!imp&&i%11!=0&&hypot(gx-bx,gy-by)>.06f){val o=Vivacita.scarto(i,t);gx+=o.first;gy+=o.second}
   if(init){px[i]=gx;py[i]=gy;continue}
   val vm=.095f*(.85f+(i%7)*.05f)
   if(nuovo){val q=Passo.muovi(st[i],px[i],py[i],gx,gy,vm*105*(if(i==poss&&ric<0).65f else .9f),dt,imp);px[i]=q.first;py[i]=q.second}
   else{var vx=(gx-px[i])*2.4f;var vy=(gy-py[i])*2.4f;val m=hypot(vx,vy);if(m>vm){vx*=vm/m;vy*=vm/m};val k=min(1f,dt*4.5f);v[2*i]+=(vx-v[2*i])*k;v[2*i+1]+=(vy-v[2*i+1])*k;px[i]+=v[2*i]*dt;py[i]+=v[2*i+1]*dt}}
  init=false;tP-=dt
  if(ric>=0){val d=hypot((px[ric]-bx)*105,(py[ric]-by)*68);val s=16f*dt;if(d<.8f){poss=ric;ric=-1;tP=1.2f+r.nextFloat()*1.6f;val dir=if(poss<11)1 else -1;mx=(px[poss]+dir*(.05f+r.nextFloat()*.1f)).coerceIn(.08f,.92f);my=(py[poss]+(r.nextFloat()-.5f)*.25f).coerceIn(.06f,.94f)}else{bx+=(px[ric]-bx)*min(1f,s/d);by+=(py[ric]-by)*min(1f,s/d)}}
  else{val s=an.st[poss+1L];val g=s?.ang?:0f;val qx=px[poss]+cos(g)*.5f/105;val qy=py[poss]+sin(g)*.5f/68;bx+=(qx-bx)*min(1f,dt*12);by+=(qy-by)*min(1f,dt*12)
   if(tP<0){val cambia=r.nextFloat()<.25f;val sq=(if((poss<11)!=cambia)1..10 else 12..21).filter{it!=poss};ric=sq.sortedBy{hypot((px[it]-bx)*105,(py[it]-by)*68)}.drop(1)[r.nextInt(4)];mx=px[ric];my=py[ric]}}
  val om=(0..21).map{O(px[it],py[it],it+1L,it<11,if(it%11==0)"P" else "C",marca=it==pressa&&hypot((px[it]-bx)*105,(py[it]-by)*68)<6f)}
  Animazioni.aggiorna(an,om.map{Animazioni.Giocatore(it.id,it.x*105,it.y*68,it.casa,it.ruolo=="P",guarda=it.marca)},bx*105,by*68,if(n==0)0f else dt)
  val q=Q(bx,by);val u=om.map{o->posa(o,an.st[o.id],dt,hypot((o.x-bx)*105,(o.y-by)*68)<14f&&o.casa!=(poss<11),q)}+Scena83K.Uomo(.5f,.6f,0f,0f,"fermo",0f)
  if(n>0)out.append(',');out.append('[').append(Scena83K.stato(bx,by,0f,0,false,bx to by,casa,if(ric<0)poss else -1,u,null)).append(']')}
 java.io.File(a[0]).writeText(out.append("]").toString())}
