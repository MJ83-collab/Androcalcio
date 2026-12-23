@file:Suppress("UNUSED_PARAMETER","unused")
package androidx.compose.ui.graphics
import androidx.compose.ui.geometry.*
import java.awt.*
import java.awt.geom.*
data class Color(val red:Float,val green:Float,val blue:Float,val alpha:Float=1f){
  constructor(l:Long):this(((l shr 16) and 255)/255f,((l shr 8) and 255)/255f,(l and 255)/255f,((l shr 24) and 255)/255f)
  constructor(i:Int):this(i.toLong() and 0xFFFFFFFFL)
  fun awt()=java.awt.Color(red.coerceIn(0f,1f),green.coerceIn(0f,1f),blue.coerceIn(0f,1f),alpha.coerceIn(0f,1f))
  companion object{val White=Color(1f,1f,1f);val Black=Color(0f,0f,0f);val Transparent=Color(0f,0f,0f,0f);val Red=Color(1f,0f,0f);val Yellow=Color(1f,1f,0f);val Unspecified=Transparent}}
fun lerp(a:Color,b:Color,k:Float)=Color(a.red+(b.red-a.red)*k,a.green+(b.green-a.green)*k,a.blue+(b.blue-a.blue)*k,a.alpha+(b.alpha-a.alpha)*k)
class Path{ val p=Path2D.Float(); private var ini=false
 fun moveTo(x:Float,y:Float){p.moveTo(x,y);ini=true}; fun lineTo(x:Float,y:Float){if(!ini)moveTo(0f,0f);p.lineTo(x,y)}; fun quadraticBezierTo(a:Float,b:Float,c:Float,d:Float){p.quadTo(a,b,c,d)}; fun close(){if(ini)p.closePath()}; fun reset(){p.reset();ini=false}
 fun addOval(r:Any){} }
enum class StrokeCap{Butt,Round,Square}
enum class StrokeJoin{Miter,Round,Bevel}
enum class PointMode{Points,Lines}
class Brush(val f:(Float,Float)->Paint){ companion object{
 private fun cs(c:List<Color>)=c.map{it.awt()}.toTypedArray(); private fun fr(n:Int)=FloatArray(n){it/(n-1f)}
 fun linearGradient(c:List<Color>,a:Offset=Offset(0f,0f),b:Offset=Offset(1e4f,1e4f))=Brush{_,_->if((b-a).getDistance()<.01f)c[0].awt() else LinearGradientPaint(a.x,a.y,b.x,b.y,fr(c.size),cs(c))}
 fun verticalGradient(c:List<Color>,startY:Float=0f,endY:Float=-1f)=Brush{_,h->val e=if(endY<0)h else endY;if(kotlin.math.abs(e-startY)<.01f)c[0].awt() else LinearGradientPaint(0f,startY,0f,e,fr(c.size),cs(c))}
 fun horizontalGradient(c:List<Color>,a:Float,b:Float)=Brush{_,_->if(b-a<.01f)c[0].awt() else LinearGradientPaint(a,0f,b,0f,fr(c.size),cs(c))}
 fun radialGradient(c:List<Color>,o:Offset,r:Float)=Brush{_,_->RadialGradientPaint(o.x,o.y,r.coerceAtLeast(.01f),fr(c.size),cs(c))} } }
class Canvas(val n:android.graphics.Canvas)
val Canvas.nativeCanvas get()=n
