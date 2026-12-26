package dump
import it.androcalcio.engine.*
import kotlin.math.*
object DumpPre { @JvmStatic fun main(a:Array<String>){ val out=StringBuilder("[")
 for(dr in listOf(true,false)) for(fase in 0..2){ if(out.length>1)out.append(',')
  val st=(0 until 90).map{f->val t=f/30f; val u=ArrayList<Scena83K.Uomo>()
   for(c in listOf(true,false)){val p=PrimaDelFischio.posto(c,dr);u+=Scena83K.Uomo(if(fase==0)px(p[0]) else -.9f,py(p[1]),0f,Intro83K.angolo(p[2],p[3]),PrimaDelFischio.gesto(c,t),(t*.22f+(if(c)0f else .4f))%1f)}
   for(c in listOf(true,false)){val q=fase==(if(c)1 else 2);val al=PrimaDelFischio.allenatore(c);val ce=Panchina.centro(c);val fr=Intro83K.angolo(0f,1f)
    u+=Scena83K.Uomo(if(q)px(al[0]) else -.9f,py(al[1]),0f,fr,PrimaDelFischio.gestoAllenatore(c,t),(t*.7f)%1f)
    for(i in 0 until 5)u+=Scena83K.Uomo(if(q)px(ce-2.6f+i*1.3f) else -.9f,py(-36.35f),0f,fr,"panchina",(i*.14f)%1f)}
   Scena83K.stato(.5f,py(-9f),0f,8,false,.5f to .5f,true,-1,u,null,cine=if(fase==0)PrimaDelFischio.cineStelle(t,dr) else PrimaDelFischio.cineAllenatore(fase==1,t,dr),occhi=false)}
  val form=listOf(asp(0,true,false,10,"Vieri"),asp(1,false,false,9,"Pellegrino"))+listOf(true,false).flatMap{c->listOf(asp(0,c,false,0,"",if(c)1 else 2,if(c)0x2448B8 else 0x2B2B33))+(0 until 5).map{asp(it,c,false,0,"",0,if(c)0xB01828 else 0x14603A)}}
  out.append("{\"n\":\"pre$fase${if(dr)"v" else "o"}\",\"f\":").append(Scena83K.formazione(form,listOf("Osso Duro","Sport TV","Banca del Borgo"),0xB01828 to 0xE06020,true)).append(",\"s\":[").append(st.joinToString(","){"[$it]"}).append("]}")}
 java.io.File(a[0]).writeText(out.append("]").toString()) } }
