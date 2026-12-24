@file:Suppress("UNUSED_PARAMETER","unused")
package android.graphics
import java.awt.*
import java.awt.geom.*
class Typeface(val f:String){companion object{val MONOSPACE=Typeface("DejaVu Sans Mono");val DEFAULT_BOLD=Typeface("DejaVu Sans");val DEFAULT=DEFAULT_BOLD}}
class Paint{ enum class Align{LEFT,CENTER,RIGHT}; var isAntiAlias=false;var textAlign=Align.LEFT;var isFakeBoldText=false;var typeface=Typeface.DEFAULT;var textSize=12f;var color=0;var alpha:Int get()=(color ushr 24);set(v){color=(color and 0xFFFFFF) or (v shl 24)}
 fun font()=Font(typeface.f,Font.BOLD,10).deriveFont(textSize.coerceAtLeast(.5f)); fun measureText(s:String)=font().getStringBounds(s,java.awt.font.FontRenderContext(null,true,true)).width.toFloat()
 fun setShadowLayer(a:Float,b:Float,c:Float,d:Int){}; fun clearShadowLayer(){} }
object Color{ fun parseColor(s:String)=(0xFF000000L or s.removePrefix("#").toLong(16)).toInt(); const val BLACK=-0x1000000;const val WHITE=-1; fun rgb(r:Int,g:Int,b:Int)=argb(255,r,g,b); fun argb(a:Int,r:Int,g:Int,b:Int)=(a shl 24) or (r shl 16) or (g shl 8) or b
 fun colorToHSV(c:Int,h:FloatArray){java.awt.Color.RGBtoHSB((c shr 16) and 255,(c shr 8) and 255,c and 255,h);h[0]*=360f}
 fun HSVToColor(a:Int,h:FloatArray)=(java.awt.Color.HSBtoRGB(h[0]/360f,h[1],h[2]) and 0xFFFFFF) or (a shl 24) }
class Matrix{ var h=DoubleArray(9)
 fun setPolyToPoly(s:FloatArray,si:Int,d:FloatArray,di:Int,n:Int):Boolean{ val a=Array(8){DoubleArray(9)}
  for(i in 0..3){val x=s[2*i].toDouble();val y=s[2*i+1].toDouble();val u=d[2*i].toDouble();val v=d[2*i+1].toDouble()
   a[2*i]=doubleArrayOf(x,y,1.0,0.0,0.0,0.0,-u*x,-u*y,u);a[2*i+1]=doubleArrayOf(0.0,0.0,0.0,x,y,1.0,-v*x,-v*y,v)}
  for(c in 0..7){val p=(c..7).maxByOrNull{Math.abs(a[it][c])}!!;if(Math.abs(a[p][c])<1e-9)return false;val t=a[c];a[c]=a[p];a[p]=t;for(r in 0..7)if(r!=c){val k=a[r][c]/a[c][c];for(j in c..8)a[r][j]-=k*a[c][j]}}
  for(i in 0..7)h[i]=a[i][8]/a[i][i];h[8]=1.0;return true } }
class Canvas(val g:Graphics2D){ private val st=ArrayDeque<AffineTransform>()
 fun save(){st.addLast(g.transform)}; fun restore(){g.transform=st.removeLast()}
 // prospettiva approssimata con una trasformazione affine: basta per l'anteprima
 fun concat(m:Matrix){val h=m.h;g.transform(AffineTransform(h[0],h[3],h[1],h[4],h[2],h[5]))}
 fun drawText(s:String,x:Float,y:Float,p:Paint){g.font=p.font();g.color=java.awt.Color(p.color,true);val w=p.measureText(s);val o=when(p.textAlign){Paint.Align.CENTER->x-w/2;Paint.Align.RIGHT->x-w;else->x};g.drawString(s,o,y)} }
