package dump
import it.androcalcio.engine.*
import it.androcalcio.engine.EffettiSpeciali as E
import kotlin.math.*
fun main(a:Array<String>){ val out=StringBuilder("[");val T=TipoGol.Tipo.RASOTERRA
 class Att(val x:Float,val y:Float,val ang:Float,val mossa:String,val k:Float,val g:Animazioni.Gesto=Animazioni.Gesto.NESSUNO,val casa:Boolean=true,val terra:Boolean=false)
 fun scena(nome:String,sec:Float,ass:Boolean=false,sera:Boolean=false,cine:(Float)->FloatArray,att:(Float)->List<Att>,palla:(Float)->FloatArray,sc:(Float,E.Scena)->E.Scena){
  val m=E.Memoria(7);val st=ArrayList<String>();val fx=ArrayList<String>();val n=(sec*30).toInt()
  for(f in 0 until n*2){val t=f/60f;val L=att(t);val p=palla(t);val u=L.mapIndexed{i,q->E.Uomo(i+1L,(q.x+52.5f),34-q.y,q.casa,false,q.g,q.terra)}
   val s=sc(t,E.Scena(1/60f,p[0]+52.5f,34-p[2],p[1],u,arbitro=L.last().let{it.x+52.5f to 34-it.y},assurda=ass));E.passo(m,s);if(f%2==1)continue
   fx+=E.messaggio(m,s);val ar=L.size-1
   st+=Scena83K.stato(px(p[0]),py(p[2]),p[1],8,false,.5f to .5f,true,-1,L.map{Scena83K.Uomo(px(it.x),py(it.y),0f,it.ang,it.mossa,it.k)},null,cine=cine(t),pazzie=if(!ass)null else Scena83K.Pazzie(E.TESTONE,m.pallaGrande,m.palla>=0,L.indices.mapNotNull{i->val c=if(i==ar)E.ARBITRO else m.corpi[i+1L]?:1f;val te=m.teste[i+1L]?:1f;if(c==1f&&te==1f)null else Triple(i,c,te)}))}
  if(out.length>1)out.append(',');val F=att(0f);out.append("{\"n\":\"$nome\",\"f\":").append(Scena83K.formazione(F.mapIndexed{i,q->if(i==F.size-1)asp(0,true,false,0,"",0,0xFFE23D) else asp(i,q.casa,false,i+4,"Santoro")},listOf("Osso Duro","Sport TV"),0xB01828 to 0xE06020,sera)).append(",\"s\":[").append(st.joinToString(","){"[$it]"}).append("],\"x\":[").append(fx.joinToString(","){"[$it]"}).append("]}") }
 val pi=PI.toFloat();fun ci(v:Float)=v-floor(v)
 val gente={t:Float->listOf(Att(33f,-3f,.3f,"vigile",ci(t*.4f)),Att(38f,4f,pi-.2f,"vigile",ci(t*.5f),casa=false),Att(41f,-2f,pi,"vigile",ci(t*.4f+.3f),casa=false))}
 fun tiro(nome:String,tipo:TipoGol.Tipo,da:Float,neve:Boolean=false,ass:Boolean=false,es:ScenaTiro.Esito=ScenaTiro.Esito.GOL,volo:Float=.75f){ val z=5f
  val t0=ScenaTiro.Tiro(true,es,px(da),py(z),px(if(es==ScenaTiro.Esito.PARATA)46.7f else 53.6f),py(2.4f),0f,volo,3L,false,tipo,portiere=Portieri.Dati(95,95))
  scena(nome,2.6f,ass,true,{t->val k=((t-.5f)/volo).coerceIn(0f,1f);floatArrayOf(da-6.5f+9f*k,2.2f,z+7.5f-2f*k,da+4f+(46f-da)*k,1.3f,z-3f*k,46f)},
   {t->listOf(Att(da-.4f,z+.05f,.12f,if(t<.2f)"vigile" else if(t<.9f)"tiro" else "fermo",if(t in .2f.. .9f)FigureHD.puntoCalcio((t-.2f)/.7f,true) else ci(t*.3f)))+gente(t)+Att(50.8f,.4f+(if(t<.8f)0f else 1.6f*min(1f,(t-.8f)*2)),pi,if(t<.8f)"pronto" else "tuffoaS",if(t<.8f)ci(t) else min(.5f,(t-.8f)/2.65f),casa=false)+Att(da-9f,-4f,.2f,"fermo",ci(t*.3f))},
   {t->val k=((t-.5f)/volo).coerceIn(0f,1f);floatArrayOf(da+(t0.aX*105-52.5f-da)*k,(if(t<.5f)0f else 1.7f*sin(k*pi*.62f)).let{h->if(t>.5f+volo)max(0f,h-3f*(t-.5f-volo)) else h},z+(2.4f-z)*k)},
   {t,s->E.Scena(s.dt,s.bx,s.by,s.bz,s.uomini,if(t<.5f)null else t0.copy(t=t-.5f),arbitro=s.arbitro,neve=neve,assurda=s.assurda,piazzato=nome=="tricolore")}) }
 tiro("fuoco",T,30f);tiro("ghiaccio",T,30f,neve=true);tiro("arcobaleno",TipoGol.Tipo.A_GIRO,33f);tiro("tricolore",T,33f);tiro("fulmine",T,37f,volo=.5f);tiro("stelle",TipoGol.Tipo.ROVESCIATA,38f);tiro("razzo",T,38f,ass=true)
 // festa
 scena("festa",5f,false,true,{t->floatArrayOf(-3f,1.7f,-6f,0f,3.6f,-18f,62f)},{t->listOf(Att(0f,-16f,-pi/2,"ginocchia",ci(t)),Att(-1.6f,-17f,-pi/2,"su",ci(t*.6f)),Att(1.7f,-17.2f,-pi/2,"pugno",ci(t*.5f)),Att(9f,-20f,-2f,"fermo",0f))},{floatArrayOf(4f,0f,-18f)},
  {t,s->E.Scena(s.dt,s.bx,s.by,s.bz,s.uomini,arbitro=s.arbitro,festa=E.Festa(52.5f,50f,t,true,true,3,true),casa=0xB01828 to 0xE06020)})
 // contrasti
 scena("contrasto",1.6f,false,false,{floatArrayOf(-1f,1.6f,7f,0f,.9f,0f,44f)},{t->listOf(Att(-1.6f+t,0f,0f,"scivolata",min(.9f,t/1.6f),if(t>.1f)Animazioni.Gesto.SCIVOLATA else Animazioni.Gesto.NESSUNO),Att(.9f+.2f*t,-.2f,pi,if(t<.4f)"corsetta" else "caduta",if(t<.4f)ci(t*2) else min(.95f,(t-.4f)/2.1f),if(t>.4f)Animazioni.Gesto.INCIAMPO else Animazioni.Gesto.NESSUNO,false),Att(3.2f,1.4f,pi,"testa",min(1f,t/1.2f),if(t>.3f)Animazioni.Gesto.TESTA else Animazioni.Gesto.NESSUNO),Att(-3.8f,-1.5f,0f,"cartellino",ci(t)))},{floatArrayOf(.3f,0f,.2f)},{t,s->E.Scena(s.dt,s.bx,s.by,s.bz,s.uomini,arbitro=s.arbitro,gesto=if(t>.3f)Arbitri.Gesto.ROSSO else Arbitri.Gesto.NESSUNO)})
 // testoni, 24 secondi
 scena("testoni",40f,true,false,{t->floatArrayOf(1f,3.2f,12f,1f,1.5f,-1f,44f)},{t->(0..6).map{i->val x=-6f+2.1f*i;Att(x,(i%3)*2f-2f,if(i%2==0)0f else pi,if(i==3&&t%8f<2f)"caduta" else if(i==5&&t%8f>5f)"protesta" else "vigile",if(i==3&&t%8f<2f)(t%8f)/2.1f else ci(t*.4f+i*.2f),if(i==3&&t%8f<2f)Animazioni.Gesto.INCIAMPO else if(i==5&&t%8f>5f)Animazioni.Gesto.PROTESTA else if(i==1&&t%5f<1f)Animazioni.Gesto.CONTRASTO else Animazioni.Gesto.NESSUNO,i%2==0)}+Att(-4f,4f,0f,"fermo",ci(t*.3f))},{t->floatArrayOf(1.2f,0f,3f)},{t,s->if(t%13f>8f)E.Scena(s.dt,s.bx,s.by,s.bz,s.uomini,arbitro=s.arbitro,fermo="FALLO",assurda=true) else s})
 java.io.File(a[0]).writeText(out.append(']').toString());java.io.File(a[0]+".simb").writeText(E.SIMBOLI.joinToString("\n")) }
